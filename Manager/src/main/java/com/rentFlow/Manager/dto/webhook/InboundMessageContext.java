package com.rentFlow.Manager.dto.webhook;

import com.rentFlow.Manager.entity.Tenant;
import com.rentFlow.Manager.webhook.IntentClassifier.Intent;

import lombok.Builder;
import lombok.Data;

/**
 * Enriched context assembled during webhook processing.
 * Passed between services to avoid redundant DB lookups.
 */
@Data
@Builder
public class InboundMessageContext {
    private String messageSid;
    private String fromNumber;
    private String rawBody;
    private String profileName;

    private Tenant tenant;              // null if phone not found
    private boolean tenantFound;

    private Intent intent;
    private String normalizedBody;      // trimmed, lowercased body
}