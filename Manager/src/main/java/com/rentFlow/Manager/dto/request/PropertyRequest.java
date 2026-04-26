package com.rentFlow.Manager.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PropertyRequest {

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    @NotBlank
    private String city;

    private String state = "Tamil Nadu";
    private String pincode;

    @NotNull
    @Min(1)
    private Integer totalUnits = 1;
}