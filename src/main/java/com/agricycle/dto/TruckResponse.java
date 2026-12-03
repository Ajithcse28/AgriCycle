package com.agricycle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TruckResponse {

    private Long id;
    private String registrationNumber;
    private String truckType;
    private Double capacityTons;
    private String driverName;
    private String driverPhone;
    private Boolean isAvailable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Logistics provider details
    private Long logisticsProviderId;
    private String logisticsProviderName;
}
