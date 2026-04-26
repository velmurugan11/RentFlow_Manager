package com.rentFlow.Manager.dto.response;

import java.util.UUID;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class AuthResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private UUID profileId;
    private String fullName;
    private String email;
}