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
public class CropListingRequest {

    @NotBlank(message = "Crop name is required")
    @Size(max = 100, message = "Crop name must not exceed 100 characters")
    private String cropName;

    @NotNull(message = "Crop category ID is required")
    private Long cropCategoryId;

    @Size(max = 100, message = "Crop variety must not exceed 100 characters")
    private String cropVariety;

    @NotNull(message = "Quantity in tons is required")
    @Min(value = 0, message = "Quantity must be a positive number")
    private Double quantityTons;

    @NotNull(message = "Price per ton is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price per ton must be greater than zero")
    private BigDecimal pricePerTon;

    @NotBlank(message = "Harvest date is required")
    private String harvestDate;

    @NotBlank(message = "Crop quality is required")
    private String cropQuality;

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
