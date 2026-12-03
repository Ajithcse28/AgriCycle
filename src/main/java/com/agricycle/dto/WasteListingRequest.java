package com.agricycle.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WasteListingRequest {

    @NotBlank(message = "Waste name is required")
    @Size(max = 100, message = "Waste name must not exceed 100 characters")
    private String wasteName;

    @NotNull(message = "Waste category ID is required")
    private Long wasteCategoryId;

    @NotBlank(message = "Waste type is required")
    private String wasteType;

    @NotNull(message = "Quantity in tons is required")
    @Min(value = 0, message = "Quantity must be a positive number")
    private Double quantityTons;

    @NotNull(message = "Price per ton is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price per ton must be greater than zero")
    private BigDecimal pricePerTon;

    @NotBlank(message = "Waste condition is required")
    private String wasteCondition;

    @Min(value = 0, message = "Moisture percentage must be a positive number")
    @Max(value = 100, message = "Moisture percentage must not exceed 100")
    private Double moisturePercentage;

    @NotBlank(message = "Location is required")
    @Size(max = 255, message = "Location must not exceed 255 characters")
    private String location;

    @NotNull(message = "Latitude is required")
    @Min(value = -90, message = "Latitude must be between -90 and 90")
    @Max(value = 90, message = "Latitude must be between -90 and 90")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @Min(value = -180, message = "Longitude must be between -180 and 180")
    @Max(value = 180, message = "Longitude must be between -180 and 180")
    private Double longitude;
}
