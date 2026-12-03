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
public class DashboardStats {

    // Farmer stats
    private Long totalCropListings;
    private Long activeCropListings;
    private Long totalOrdersReceived;
    private Long pendingOrders;
    private Long completedOrders;
    private BigDecimal totalRevenue;
    private Double totalQuantitySoldTons;

    // Industry stats
    private Long totalWasteListings;
    private Long activeWasteListings;
    private Long totalPurchaseRequests;
    private Long totalOrdersPlaced;
    private BigDecimal totalSpent;
    private Double totalQuantityPurchasedTons;

    // Logistics stats
    private Long totalTrucks;
    private Long availableTrucks;
    private Long totalAssignments;
    private Long activeDeliveries;
    private Long completedDeliveries;

    // Platform-wide stats
    private Long totalUsers;
    private Long totalFarmers;
    private Long totalIndustries;
    private Long totalLogisticsProviders;
    private BigDecimal totalTransactionValue;
    private Long totalTransactions;
}
