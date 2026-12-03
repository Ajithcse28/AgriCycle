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
public class OrderResponse {

    private Long orderId;
    private String orderStatus;
    private String listingType;
    private LocalDateTime orderDate;
    private LocalDateTime updatedAt;

    // Listing details
    private Long listingId;
    private String listingName;
    private String listingCategory;
    private Double quantityTons;
    private BigDecimal pricePerTon;
    private BigDecimal totalAmount;
    private String quality;
    private String location;

    // Buyer details
    private Long buyerId;
    private String buyerName;
    private String buyerEmail;
    private String buyerPhone;

    // Seller details
    private Long sellerId;
    private String sellerName;
    private String sellerEmail;
    private String sellerPhone;

    // Logistics details
    private Long logisticsAssignmentId;
    private String logisticsProviderName;
    private String truckRegistrationNumber;
    private String driverName;
    private String driverPhone;
    private String logisticsStatus;
    private LocalDateTime pickupDate;
    private LocalDateTime deliveryDate;
    private String trackingNotes;
}
