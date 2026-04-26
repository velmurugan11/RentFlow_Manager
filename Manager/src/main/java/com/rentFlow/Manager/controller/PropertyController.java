package com.rentFlow.Manager.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rentFlow.Manager.dto.request.PropertyRequest;
import com.rentFlow.Manager.dto.response.ApiResponse;
import com.rentFlow.Manager.dto.response.PropertyResponse;
import com.rentFlow.Manager.security.RentFlowPrincipal;
import com.rentFlow.Manager.service.PropertyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<PropertyResponse>>> getAll(
            @AuthenticationPrincipal RentFlowPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(
            propertyService.getAll(principal.getProfileId())));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PropertyResponse>> create(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @Valid @RequestBody PropertyRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Property created",
            propertyService.create(principal.getProfileId(), req)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PropertyResponse>> update(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody PropertyRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Property updated",
            propertyService.update(principal.getProfileId(), id, req)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @PathVariable UUID id) {
        propertyService.delete(principal.getProfileId(), id);
        return ResponseEntity.ok(ApiResponse.success("Property deactivated", null));
    }
}
