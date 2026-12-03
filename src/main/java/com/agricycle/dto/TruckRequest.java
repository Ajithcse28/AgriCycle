package com.agricycle.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TruckRequest {

    @NotBlank(message = "Registration number is required")
    @Size(max = 20, message = "Registration number must not exceed 20 characters")
    private String registrationNumber;

    @NotBlank(message = "Truck type is required")
    private String truckType;

    @NotNull(message = "Capacity in tons is required")
    @DecimalMin(value = "0.1", message = "Capacity must be greater than zero")
    private Double capacityTons;

    @NotBlank(message = "Driver name is required")
    @Size(min = 2, max = 100, message = "Driver name must be between 2 and 100 characters")
    private String driverName;

    @NotBlank(message = "Driver phone is required")
    @Size(min = 10, max = 15, message = "Driver phone must be between 10 and 15 characters")
    private String driverPhone;
}
