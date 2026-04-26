package com.rentFlow.Manager.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class TenantRequest {

    @NotNull
    private UUID propertyId;

    @NotBlank
    private String fullName;

    @NotBlank
    @Pattern(regexp = "\\+91[0-9]{10}", message = "Phone must be E.164 format: +91XXXXXXXXXX")
    private String phone;

    private String whatsappNumber;
    private String email;

    @NotBlank
    private String unitNumber;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal rentAmount;

    @Min(1) @Max(28)
    private Integer dueDay = 1;

    private LocalDate leaseStart;
    private LocalDate leaseEnd;
}