package com.rentFlow.Manager.dto.response;

import java.time.OffsetDateTime;
import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class PropertyResponse {
    private UUID id;
    private String name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private Integer totalUnits;
    private Boolean isActive;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}