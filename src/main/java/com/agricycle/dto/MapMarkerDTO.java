package com.agricycle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MapMarkerDTO {

    private Long id;
    private String type;
    private String name;
    private Double latitude;
    private Double longitude;
    private String details;
    private Double quantityTons;
    private BigDecimal pricePerTon;
    private Double distance;
}
