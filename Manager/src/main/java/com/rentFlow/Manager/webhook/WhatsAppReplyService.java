package com.rentFlow.Manager.webhook;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.rentFlow.Manager.entity.Tenant;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class WhatsAppReplyService {

    @Value("${twilio.account-sid}")
    private String accountSid;

    @Value("${twilio.auth-token}")
    private String authToken;

    @Value("${twilio.whatsapp-from}")
    private String fromNumber;   // e.g. whatsapp:+14155238886

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
        log.info("Twilio initialized. From: {}", fromNumber);
    }

    public String sendReply(String toE164, String body) {
        try {
            String toWa = "whatsapp:" + toE164;
            Message message = Message.creator(
                new PhoneNumber(toWa),
                new PhoneNumber(fromNumber),
                body
            ).create();

            log.info("Reply sent to {} | SID: {}", toE164, message.getSid());
            return message.getSid();

        } catch (Exception e) {
            log.error("Failed to send reply to {}: {}", toE164, e.getMessage());
            return null;
        }
    }

    // ── Reply Templates ──────────────────────────────────────────────────────

    public String greetingReply(Tenant tenant) {
        return String.format(
            "👋 Hi %s! Welcome to RentFlow.\n\n" +
            "You can:\n" +
            "• Type *complaint* to raise an issue\n" +
            "• Type *balance* to check your dues\n" +
            "• Type *paid* to confirm a payment\n\n" +
            "How can I help you today?",
            tenant.getFullName()
        );
    }

    public String unknownTenantReply() {
        return "⚠️ Your number is not registered in our system. " +
               "Please contact your landlord for assistance.";
    }

    public String complaintAckReply(Tenant tenant, String complaintId) {
        return String.format(
            "✅ Hi %s, your complaint has been registered!\n\n" +
            "🎫 Ticket ID: *%s*\n" +
            "📋 Status: Open\n\n" +
            "Your landlord will review this shortly. " +
            "You'll receive an update here on WhatsApp.",
            tenant.getFullName(),
            complaintId.substring(0, 8).toUpperCase()   // short ID
        );
    }

    public String balanceReply(Tenant tenant) {
        return String.format(
            "💰 Hi %s!\n\n" +
            "Your monthly rent: *₹%.0f*\n" +
            "Due on: *%dth of every month*\n\n" +
            "For payment history, please check with your landlord.",
            tenant.getFullName(),
            tenant.getRentAmount(),
            tenant.getDueDay()
        );
    }

    public String paymentQueryReply(Tenant tenant) {
        return String.format(
            "🧾 Hi %s!\n\n" +
            "Thank you for reaching out about your payment. " +
            "Your landlord will verify and send your receipt shortly.\n\n" +
            "If you need immediate assistance, please contact them directly.",
            tenant.getFullName()
        );
    }

    public String greetingUnknownReply() {
        return "👋 Hello! Your number is not registered in our RentFlow system. " +
               "Please contact your landlord to get registered.";
    }
}