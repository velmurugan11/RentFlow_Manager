package com.rentFlow.Manager.webhook;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.rentFlow.Manager.entity.Tenant;
import com.rentFlow.Manager.repository.TenantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TenantLookupService {

    private final TenantRepository tenantRepository;

    /**
     * Looks up a tenant by their WhatsApp number (E.164 format).
     * Checks whatsapp_number first, falls back to phone column.
     */
    public Optional<Tenant> findByPhone(String e164Number) {
        if (e164Number == null || e164Number.isBlank()) {
            return Optional.empty();
        }

        // Try whatsapp_number column first
        Optional<Tenant> tenant = tenantRepository.findByWhatsappNumber(e164Number);
        if (tenant.isPresent()) {
            log.debug("Tenant found by whatsapp_number: {}", e164Number);
            return tenant;
        }

        // Fallback: phone column
        tenant = tenantRepository.findByPhone(e164Number);
        if (tenant.isPresent()) {
            log.debug("Tenant found by phone: {}", e164Number);
        } else {
            log.warn("No tenant found for number: {}", e164Number);
        }
        return tenant;
    }
}