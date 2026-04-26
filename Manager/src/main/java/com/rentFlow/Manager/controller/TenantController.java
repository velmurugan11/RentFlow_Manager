package com.rentFlow.Manager.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rentFlow.Manager.dto.request.TenantRequest;
import com.rentFlow.Manager.dto.response.ApiResponse;
import com.rentFlow.Manager.dto.response.TenantResponse;
import com.rentFlow.Manager.enums.TenantStatus;
import com.rentFlow.Manager.security.RentFlowPrincipal;
import com.rentFlow.Manager.service.TenantService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<TenantResponse>>> getAll(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @RequestParam(required = false) TenantStatus status,
            @RequestParam(required = false) String search) {

        List<TenantResponse> result = (search != null && !search.isBlank())
            ? tenantService.search(principal.getProfileId(), search)
            : tenantService.getAll(principal.getProfileId(), status);

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TenantResponse>> getById(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(
            tenantService.getById(principal.getProfileId(), id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TenantResponse>> create(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @Valid @RequestBody TenantRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Tenant created",
            tenantService.create(principal.getProfileId(), req)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TenantResponse>> update(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @PathVariable UUID id,
            @Valid @RequestBody TenantRequest req) {
        return ResponseEntity.ok(ApiResponse.success("Tenant updated",
            tenantService.update(principal.getProfileId(), id, req)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<Void>> updateStatus(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @PathVariable UUID id,
            @RequestParam TenantStatus status) {
        tenantService.updateStatus(principal.getProfileId(), id, status);
        return ResponseEntity.ok(ApiResponse.success("Status updated", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @AuthenticationPrincipal RentFlowPrincipal principal,
            @PathVariable UUID id) {
        tenantService.delete(principal.getProfileId(), id);
        return ResponseEntity.ok(ApiResponse.success("Tenant deactivated", null));
    }
}
