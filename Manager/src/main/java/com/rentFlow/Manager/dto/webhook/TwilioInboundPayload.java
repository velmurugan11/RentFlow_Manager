package com.rentFlow.Manager.dto.webhook;

import lombok.Data;

/**
 * Twilio sends inbound WhatsApp messages as application/x-www-form-urlencoded.
 * Spring binds these from @ModelAttribute / @RequestParam.
 */
@Data
public class TwilioInboundPayload {
    private String MessageSid;          // Unique message ID
    private String From;                // whatsapp:+919876543210
    private String To;                  // whatsapp:+14155238886 (your Twilio number)
    private String Body;                // Message text
    private String ProfileName;         // WhatsApp display name
    private String NumMedia;            // Number of media attachments
    private String MediaUrl0;           // First media URL if present
    private String MediaContentType0;   // MIME type of media

    /** Strips the "whatsapp:" prefix and returns the raw E.164 number */
    public String fromNumber() {
        if (From == null) return null;
        return From.replace("whatsapp:", "").trim();
    }
}