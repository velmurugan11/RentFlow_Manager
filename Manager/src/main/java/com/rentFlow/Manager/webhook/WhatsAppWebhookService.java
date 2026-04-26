package com.rentFlow.Manager.webhook;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentFlow.Manager.dto.webhook.InboundMessageContext;
import com.rentFlow.Manager.dto.webhook.TwilioInboundPayload;
import com.rentFlow.Manager.dto.webhook.TwilioStatusPayload;
import com.rentFlow.Manager.entity.Complaint;
import com.rentFlow.Manager.entity.Tenant;
import com.rentFlow.Manager.enums.ComplaintPriority;
import com.rentFlow.Manager.enums.ComplaintSource;
import com.rentFlow.Manager.enums.ComplaintStatus;
import com.rentFlow.Manager.enums.MessageStatus;
import com.rentFlow.Manager.enums.MessageType;
import com.rentFlow.Manager.repository.ComplaintRepository;
import com.rentFlow.Manager.webhook.IntentClassifier.Intent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class WhatsAppWebhookService {

    private final TenantLookupService tenantLookup;
    private final IntentClassifier intentClassifier;
    private final WhatsAppReplyService replyService;
    private final MessageLogService messageLog;
    private final ComplaintRepository complaintRepository;

    /**
     * Main entry point. Always returns without throwing —
     * any exception is caught here so the controller can always return HTTP 200.
     */
    public void processInbound(TwilioInboundPayload payload) {
        try {
            InboundMessageContext ctx = buildContext(payload);
            log.info("Inbound | from={} intent={} tenantFound={}",
                ctx.getFromNumber(), ctx.getIntent(), ctx.isTenantFound());

            if (!ctx.isTenantFound()) {
                handleUnknownSender(ctx);
                return;
            }

            switch (ctx.getIntent()) {
                case GREETING      -> handleGreeting(ctx);
                case COMPLAINT     -> handleComplaint(ctx);
                case BALANCE_QUERY -> handleBalance(ctx);
                case PAYMENT_QUERY -> handlePaymentQuery(ctx);
                default            -> handleComplaint(ctx); // UNKNOWN → treat as complaint
            }

        } catch (Exception e) {
            log.error("Webhook processing error for SID {}: {}",
                payload.getMessageSid(), e.getMessage(), e);
            // Do NOT rethrow — Twilio must receive 200
        }
    }

    public void processStatusCallback(TwilioStatusPayload payload) {
        try {
            MessageStatus status = mapTwilioStatus(payload.getMessageStatus());
            messageLog.updateStatus(payload.getMessageSid(), status);
            log.info("Status update | SID={} status={}", payload.getMessageSid(), status);
        } catch (Exception e) {
            log.error("Status callback error: {}", e.getMessage());
        }
    }

    // ── Context Builder ──────────────────────────────────────────────────────

    private InboundMessageContext buildContext(TwilioInboundPayload payload) {
        String fromNumber = payload.fromNumber();
        Tenant tenant = tenantLookup.findByPhone(fromNumber).orElse(null);
        Intent intent = intentClassifier.classify(payload.getBody());

        return InboundMessageContext.builder()
            .messageSid(payload.getMessageSid())
            .fromNumber(fromNumber)
            .rawBody(payload.getBody())
            .profileName(payload.getProfileName())
            .tenant(tenant)
            .tenantFound(tenant != null)
            .intent(intent)
            .normalizedBody(payload.getBody() != null
                ? payload.getBody().trim()
                : "")
            .build();
    }

    // ── Intent Handlers ─────────────────────────────────────────────────────

    private void handleGreeting(InboundMessageContext ctx) {
        Tenant tenant = ctx.getTenant();
        messageLog.logInbound(tenant, tenant.getOwner(),
            ctx.getMessageSid(), ctx.getRawBody(), MessageType.reply);

        String replyBody = replyService.greetingReply(tenant);
        String replySid = replyService.sendReply(ctx.getFromNumber(), replyBody);
        messageLog.logOutbound(tenant, tenant.getOwner(),
            replySid, replyBody, MessageType.reply, null, null);
    }

    @Transactional
    private void handleComplaint(InboundMessageContext ctx) {
        Tenant tenant = ctx.getTenant();

        // Idempotency: skip if same MessageSid already processed
        if (complaintRepository.existsByWhatsappMessageId(ctx.getMessageSid())) {
            log.info("Duplicate complaint for SID {} — skipped", ctx.getMessageSid());
            return;
        }

        // Log inbound message
        messageLog.logInbound(tenant, tenant.getOwner(),
            ctx.getMessageSid(), ctx.getRawBody(), MessageType.complaint_ack);

        // Derive subject from first 60 chars of message
        String subject = ctx.getNormalizedBody().length() > 60
            ? ctx.getNormalizedBody().substring(0, 60) + "..."
            : ctx.getNormalizedBody();

        // Create complaint ticket
        Complaint complaint = Complaint.builder()
            .tenant(tenant)
            .property(tenant.getProperty())
            .owner(tenant.getOwner())
            .subject(subject)
            .message(ctx.getNormalizedBody())
            .status(ComplaintStatus.open)
            .priority(ComplaintPriority.medium)
            .source(ComplaintSource.whatsapp)
            .whatsappMessageId(ctx.getMessageSid())
            .build();

        Complaint saved = complaintRepository.save(complaint);
        log.info("Complaint created | id={} tenant={}", saved.getId(), tenant.getFullName());

        // Acknowledge to tenant
        String ackBody = replyService.complaintAckReply(tenant, saved.getId().toString());
        String replySid = replyService.sendReply(ctx.getFromNumber(), ackBody);
        messageLog.logOutbound(tenant, tenant.getOwner(),
            replySid, ackBody, MessageType.complaint_ack,
            saved.getId(), "complaint");
    }

    private void handleBalance(InboundMessageContext ctx) {
        Tenant tenant = ctx.getTenant();
        messageLog.logInbound(tenant, tenant.getOwner(),
            ctx.getMessageSid(), ctx.getRawBody(), MessageType.reply);

        String replyBody = replyService.balanceReply(tenant);
        String replySid = replyService.sendReply(ctx.getFromNumber(), replyBody);
        messageLog.logOutbound(tenant, tenant.getOwner(),
            replySid, replyBody, MessageType.reply, null, null);
    }

    private void handlePaymentQuery(InboundMessageContext ctx) {
        Tenant tenant = ctx.getTenant();
        messageLog.logInbound(tenant, tenant.getOwner(),
            ctx.getMessageSid(), ctx.getRawBody(), MessageType.reply);

        String replyBody = replyService.paymentQueryReply(tenant);
        String replySid = replyService.sendReply(ctx.getFromNumber(), replyBody);
        messageLog.logOutbound(tenant, tenant.getOwner(),
            replySid, replyBody, MessageType.reply, null, null);
    }

    private void handleUnknownSender(InboundMessageContext ctx) {
        log.warn("Message from unregistered number: {}", ctx.getFromNumber());
        String replyBody = ctx.getIntent() == Intent.GREETING
            ? replyService.greetingUnknownReply()
            : replyService.unknownTenantReply();
        replyService.sendReply(ctx.getFromNumber(), replyBody);
        // Note: no DB log for unknown senders (no owner_id to attach to)
    }

    // ── Twilio Status Mapper ─────────────────────────────────────────────────

    private MessageStatus mapTwilioStatus(String twilioStatus) {
        if (twilioStatus == null) return MessageStatus.failed;
        return switch (twilioStatus.toLowerCase()) {
            case "queued"      -> MessageStatus.queued;
            case "sent"        -> MessageStatus.sent;
            case "delivered"   -> MessageStatus.delivered;
            case "read"        -> MessageStatus.read;
            case "failed",
                 "undelivered" -> MessageStatus.failed;
            default            -> MessageStatus.sent;
        };
    }
}