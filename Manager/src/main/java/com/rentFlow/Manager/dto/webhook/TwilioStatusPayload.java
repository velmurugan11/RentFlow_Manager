package com.rentFlow.Manager.dto.webhook;

import lombok.Data;

/**
 * Twilio delivery status callback payload.
 * MessageStatus values: queued, sent, delivered, read, failed, undelivered
 */
@Data
public class TwilioStatusPayload {
    private String MessageSid;
    private String MessageStatus;   // Twilio's string status
    private String ErrorCode;       // Non-null when failed
    private String ErrorMessage;
    private String To;
    private String From;
}