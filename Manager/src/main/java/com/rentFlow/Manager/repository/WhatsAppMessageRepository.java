package com.rentFlow.Manager.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.rentFlow.Manager.entity.WhatsAppMessage;
import com.rentFlow.Manager.enums.MessageStatus;

public interface WhatsAppMessageRepository extends JpaRepository<WhatsAppMessage, UUID> {

    Optional<WhatsAppMessage> findByWhatsappMessageId(String whatsappMessageId);

    @Modifying
    @Query("UPDATE WhatsAppMessage m SET m.status = :status WHERE m.whatsappMessageId = :sid")
    int updateStatusBySid(String sid, MessageStatus status);
}