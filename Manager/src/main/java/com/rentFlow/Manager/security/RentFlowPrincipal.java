package com.rentFlow.Manager.security;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RentFlowPrincipal {
    private final UUID userId;
    private final UUID profileId;
}