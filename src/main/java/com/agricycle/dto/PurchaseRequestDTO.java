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
public class PurchaseRequestDTO {

    @NotBlank(message = "Listing type is required (CROP or WASTE)")
    private String listingType;

    private Long cropListingId;

    private Long wasteListingId;

    @NotNull(message = "Requested quantity in tons is required")
    @DecimalMin(value = "0.01", message = "Requested quantity must be greater than zero")
    private Double requestedQuantityTons;

    @NotNull(message = "Offered price per ton is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Offered price must be greater than zero")
    private BigDecimal offeredPricePerTon;

    @Size(max = 500, message = "Message must not exceed 500 characters")
    private String message;
}
