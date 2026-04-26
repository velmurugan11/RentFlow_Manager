package com.rentFlow.Manager.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentFlow.Manager.dto.request.TenantRequest;
import com.rentFlow.Manager.dto.response.TenantResponse;
import com.rentFlow.Manager.entity.Profile;
import com.rentFlow.Manager.entity.Property;
import com.rentFlow.Manager.entity.Tenant;
import com.rentFlow.Manager.enums.TenantStatus;
import com.rentFlow.Manager.exception.ResourceNotFoundException;
import com.rentFlow.Manager.repository.ProfileRepository;
import com.rentFlow.Manager.repository.PropertyRepository;
import com.rentFlow.Manager.repository.TenantRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;
    private final PropertyRepository propertyRepository;
    private final ProfileRepository profileRepository;

    public List<TenantResponse> getAll(UUID profileId, TenantStatus status) {
        Profile owner = resolveProfile(profileId);
        List<Tenant> tenants = (status != null)
            ? tenantRepository.findByOwnerAndStatus(owner, status)
            : tenantRepository.findByOwner(owner);
        return tenants.stream().map(this::toResponse).toList();
    }

    public TenantResponse getById(UUID profileId, UUID tenantId) {
        Profile owner = resolveProfile(profileId);
        return tenantRepository.findByIdAndOwner(tenantId, owner)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
    }

    @Transactional
    public TenantResponse create(UUID profileId, TenantRequest req) {
        Profile owner = resolveProfile(profileId);
        Property property = propertyRepository.findByIdAndOwner(req.getPropertyId(), owner)
            .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        if (tenantRepository.existsByPropertyAndUnitNumber(property, req.getUnitNumber())) {
            throw new IllegalArgumentException(
                "Unit " + req.getUnitNumber() + " already occupied in this property");
        }

        Tenant tenant = Tenant.builder()
            .property(property)
            .owner(owner)
            .fullName(req.getFullName())
            .phone(req.getPhone())
            .whatsappNumber(req.getWhatsappNumber() != null ? req.getWhatsappNumber() : req.getPhone())
            .email(req.getEmail())
            .unitNumber(req.getUnitNumber())
            .rentAmount(req.getRentAmount())
            .dueDay(req.getDueDay())
            .leaseStart(req.getLeaseStart())
            .leaseEnd(req.getLeaseEnd())
            .status(TenantStatus.Active)
            .build();

        return toResponse(tenantRepository.save(tenant));
    }

    @Transactional
    public TenantResponse update(UUID profileId, UUID tenantId, TenantRequest req) {
        Profile owner = resolveProfile(profileId);
        Tenant tenant = tenantRepository.findByIdAndOwner(tenantId, owner)
            .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));

        // If unit number changed, validate no conflict
        if (!tenant.getUnitNumber().equals(req.getUnitNumber())) {
            Property property = propertyRepository.findByIdAndOwner(req.getPropertyId(), owner)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found"));
            if (tenantRepository.existsByPropertyAndUnitNumber(property, req.getUnitNumber())) {
                throw new IllegalArgumentException("Unit already occupied");
            }
            tenant.setUnitNumber(req.getUnitNumber());
        }

        tenant.setFullName(req.getFullName());
        tenant.setPhone(req.getPhone());
        tenant.setWhatsappNumber(req.getWhatsappNumber());
        tenant.setEmail(req.getEmail());
        tenant.setRentAmount(req.getRentAmount());
        tenant.setDueDay(req.getDueDay());
        tenant.setLeaseStart(req.getLeaseStart());
        tenant.setLeaseEnd(req.getLeaseEnd());

        return toResponse(tenantRepository.save(tenant));
    }

    @Transactional
    public void updateStatus(UUID profileId, UUID tenantId, TenantStatus newStatus) {
        Profile owner = resolveProfile(profileId);
        Tenant tenant = tenantRepository.findByIdAndOwner(tenantId, owner)
            .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        tenant.setStatus(newStatus);
        tenantRepository.save(tenant);
    }

    @Transactional
    public void delete(UUID profileId, UUID tenantId) {
        Profile owner = resolveProfile(profileId);
        Tenant tenant = tenantRepository.findByIdAndOwner(tenantId, owner)
            .orElseThrow(() -> new ResourceNotFoundException("Tenant not found"));
        tenant.setStatus(TenantStatus.Inactive);
        tenantRepository.save(tenant);
    }

    public List<TenantResponse> search(UUID profileId, String name) {
        Profile owner = resolveProfile(profileId);
        return tenantRepository.searchByName(owner, name)
            .stream().map(this::toResponse).toList();
    }

    private Profile resolveProfile(UUID profileId) {
        return profileRepository.findById(profileId)
            .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }

    private TenantResponse toResponse(Tenant t) {
        return TenantResponse.builder()
            .id(t.getId())
            .propertyId(t.getProperty().getId())
            .propertyName(t.getProperty().getName())
            .fullName(t.getFullName())
            .phone(t.getPhone())
            .whatsappNumber(t.getWhatsappNumber())
            .email(t.getEmail())
            .unitNumber(t.getUnitNumber())
            .rentAmount(t.getRentAmount())
            .dueDay(t.getDueDay())
            .leaseStart(t.getLeaseStart())
            .leaseEnd(t.getLeaseEnd())
            .status(t.getStatus())
            .createdAt(t.getCreatedAt())
            .updatedAt(t.getUpdatedAt())
            .build();
    }
}
