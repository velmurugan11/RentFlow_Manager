package com.rentFlow.Manager.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class ProfileResponse {
    private UUID id;
    private UUID userId;
    private String fullName;
    private String companyName;
    private String phone;
    private OffsetDateTime createdAt;
}