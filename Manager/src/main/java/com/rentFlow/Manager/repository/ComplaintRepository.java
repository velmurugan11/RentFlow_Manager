package com.rentFlow.Manager.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentFlow.Manager.entity.Complaint;
import com.rentFlow.Manager.entity.Profile;
import com.rentFlow.Manager.enums.ComplaintStatus;

public interface ComplaintRepository extends JpaRepository<Complaint, UUID> {

    List<Complaint> findByOwnerOrderByCreatedAtDesc(Profile owner);

    List<Complaint> findByOwnerAndStatusOrderByCreatedAtDesc(Profile owner, ComplaintStatus status);

    boolean existsByWhatsappMessageId(String whatsappMessageId);
}