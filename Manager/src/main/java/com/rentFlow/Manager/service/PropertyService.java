package com.rentFlow.Manager.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentFlow.Manager.dto.request.PropertyRequest;
import com.rentFlow.Manager.dto.response.PropertyResponse;
import com.rentFlow.Manager.entity.Profile;
import com.rentFlow.Manager.entity.Property;
import com.rentFlow.Manager.exception.ResourceNotFoundException;
import com.rentFlow.Manager.repository.ProfileRepository;
import com.rentFlow.Manager.repository.PropertyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final ProfileRepository profileRepository;

    public List<PropertyResponse> getAll(UUID profileId) {
        Profile owner = resolveProfile(profileId);
        return propertyRepository.findByOwner(owner)
            .stream().map(this::toResponse).toList();
    }

    @Transactional
    public PropertyResponse create(UUID profileId, PropertyRequest req) {
        Profile owner = resolveProfile(profileId);
        Property property = Property.builder()
            .owner(owner)
            .name(req.getName())
            .address(req.getAddress())
            .city(req.getCity())
            .state(req.getState())
            .pincode(req.getPincode())
            .totalUnits(req.getTotalUnits())
            .isActive(true)
            .build();
        return toResponse(propertyRepository.save(property));
    }

    @Transactional
    public PropertyResponse update(UUID profileId, UUID propertyId, PropertyRequest req) {
        Profile owner = resolveProfile(profileId);
        Property property = propertyRepository.findByIdAndOwner(propertyId, owner)
            .orElseThrow(() -> new ResourceNotFoundException("Property not found"));

        property.setName(req.getName());
        property.setAddress(req.getAddress());
        property.setCity(req.getCity());
        property.setState(req.getState());
        property.setPincode(req.getPincode());
        property.setTotalUnits(req.getTotalUnits());

        return toResponse(propertyRepository.save(property));
    }

    @Transactional
    public void delete(UUID profileId, UUID propertyId) {
        Profile owner = resolveProfile(profileId);
        Property property = propertyRepository.findByIdAndOwner(propertyId, owner)
            .orElseThrow(() -> new ResourceNotFoundException("Property not found"));
        // Soft delete
        property.setIsActive(false);
        propertyRepository.save(property);
    }

    private Profile resolveProfile(UUID profileId) {
        return profileRepository.findById(profileId)
            .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }

    private PropertyResponse toResponse(Property p) {
        return PropertyResponse.builder()
            .id(p.getId())
            .name(p.getName())
            .address(p.getAddress())
            .city(p.getCity())
            .state(p.getState())
            .pincode(p.getPincode())
            .totalUnits(p.getTotalUnits())
            .isActive(p.getIsActive())
            .createdAt(p.getCreatedAt())
            .updatedAt(p.getUpdatedAt())
            .build();
    }
}