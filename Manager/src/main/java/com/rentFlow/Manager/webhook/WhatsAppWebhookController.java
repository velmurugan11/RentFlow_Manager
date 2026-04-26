package com.rentFlow.Manager.webhook;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rentFlow.Manager.dto.webhook.TwilioInboundPayload;
import com.rentFlow.Manager.dto.webhook.TwilioStatusPayload;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * WhatsApp Webhook Controller
 *
 * Two endpoints:
 *  POST /api/webhooks/whatsapp/inbound  — incoming tenant messages
 *  POST /api/webhooks/whatsapp/status   — delivery status callbacks
 *
 * CRITICAL: Both endpoints MUST always return HTTP 200.
 * Twilio retries on any non-2xx response — this would re-deliver
 * messages to tenants and create duplicate complaints.
 *
 * All error handling is done inside WhatsAppWebhookService.
 * TwilioSignatureFilter guards both endpoints before they reach here.
 */
@RestController
@RequestMapping("/api/webhooks/whatsapp")
@RequiredArgsConstructor
@Slf4j
public class WhatsAppWebhookController {

    private final WhatsAppWebhookService webhookService;

    /**
     * Inbound messages from tenants via WhatsApp.
     * Twilio sends application/x-www-form-urlencoded POST.
     */
    @PostMapping(
        value = "/inbound",
        consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE
    )
    public ResponseEntity<Void> handleInbound(
            @ModelAttribute TwilioInboundPayload payload) {

        log.info("▶ Inbound webhook | SID={} From={}",
            payload.getMessageSid(), payload.getFrom());

        // Always async-safe: service swallows all exceptions internally
        webhookService.processInbound(payload);

        // Always 200 — never let Twilio retry
        return ResponseEntity.ok().build();
    }

    /**
     * Delivery status callbacks (sent → delivered → read → failed).
     * Configure this URL in Twilio Console → Messaging → Status Callback URL.
     */
    @PostMapping(
        value = "/status",
        consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE
    )
    public ResponseEntity<Void> handleStatusCallback(
            @ModelAttribute TwilioStatusPayload payload) {

        log.info("▶ Status callback | SID={} Status={}",
            payload.getMessageSid(), payload.getMessageStatus());

        webhookService.processStatusCallback(payload);

        return ResponseEntity.ok().build();
    }
}