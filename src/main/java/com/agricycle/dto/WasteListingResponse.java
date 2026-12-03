package com.agricycle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WasteListingResponse {

    private Long id;
    private String wasteName;
    private Long wasteCategoryId;
    private String wasteCategoryName;
    private String wasteType;
    private Double quantityTons;
    private BigDecimal pricePerTon;
    private String wasteCondition;
    private Double moisturePercentage;
    private String location;
    private Double latitude;
    private Double longitude;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Industry details
    private Long industryId;
    private String industryName;

    // Computed field
    private Double distance;
}
