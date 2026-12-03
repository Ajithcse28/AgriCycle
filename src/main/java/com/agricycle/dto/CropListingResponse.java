package com.agricycle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CropListingResponse {

    private Long id;
    private String cropName;
    private Long cropCategoryId;
    private String cropCategoryName;
    private String cropVariety;
    private Double quantityTons;
    private BigDecimal pricePerTon;
    private String harvestDate;
    private String cropQuality;
    private Double moisturePercentage;
    private String location;
    private Double latitude;
    private Double longitude;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Farmer details
    private Long farmerId;
    private String farmerName;

    // Computed field
    private Double distance;
}
