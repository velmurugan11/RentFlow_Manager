package com.rentFlow.Manager.webhook;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.rentFlow.Manager.entity.Profile;
import com.rentFlow.Manager.entity.Tenant;
import com.rentFlow.Manager.entity.WhatsAppMessage;
import com.rentFlow.Manager.enums.MessageDirection;
import com.rentFlow.Manager.enums.MessageStatus;
import com.rentFlow.Manager.enums.MessageType;
import com.rentFlow.Manager.repository.WhatsAppMessageRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessageLogService {

    private final WhatsAppMessageRepository repository;

    /**
     * Logs an inbound message. Uses REQUIRES_NEW so logging never
     * rolls back due to business logic failures.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public WhatsAppMessage logInbound(Tenant tenant, Profile owner,
                                      String messageSid, String body,
                                      MessageType type) {
        WhatsAppMessage msg = WhatsAppMessage.builder()
            .tenant(tenant)
            .owner(owner)
            .direction(MessageDirection.inbound)
            .messageType(type)
            .content(body)
            .whatsappMessageId(messageSid)
            .status(MessageStatus.delivered)    // inbound = already delivered to us
            .build();
        return repository.save(msg);
    }

    /**
     * Logs an outbound reply with the Twilio SID returned after sending.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public WhatsAppMessage logOutbound(Tenant tenant, Profile owner,
                                       String replySid, String body,
                                       MessageType type, UUID relatedEntityId,
                                       String relatedEntityType) {
        WhatsAppMessage msg = WhatsAppMessage.builder()
            .tenant(tenant)
            .owner(owner)
            .direction(MessageDirection.outbound)
            .messageType(type)
            .content(body)
            .whatsappMessageId(replySid)
            .status(replySid != null ? MessageStatus.sent : MessageStatus.failed)
            .relatedEntityId(relatedEntityId)
            .relatedEntityType(relatedEntityType)
            .build();
        return repository.save(msg);
    }

    /**
     * Updates message status from Twilio delivery callback.
     */
    @Transactional
    public void updateStatus(String messageSid, MessageStatus status) {
        int updated = repository.updateStatusBySid(messageSid, status);
        if (updated == 0) {
            log.warn("Status update: no message found for SID {}", messageSid);
        }
    }
}