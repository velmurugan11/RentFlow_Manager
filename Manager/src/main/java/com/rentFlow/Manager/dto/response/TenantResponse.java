package com.rentFlow.Manager.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import com.rentFlow.Manager.enums.TenantStatus;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class TenantResponse {
    private UUID id;
    private UUID propertyId;
    private String propertyName;
    private String fullName;
    private String phone;
    private String whatsappNumber;
    private String email;
    private String unitNumber;
    private BigDecimal rentAmount;
    private Integer dueDay;
    private LocalDate leaseStart;
    private LocalDate leaseEnd;
    private TenantStatus status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}