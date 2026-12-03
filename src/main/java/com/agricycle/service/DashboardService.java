package com.agricycle.service;

import com.agricycle.dto.DashboardStats;
import com.agricycle.enums.*;
import com.agricycle.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UserRepository userRepository;
    private final CropListingRepository cropListingRepository;
    private final WasteListingRepository wasteListingRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final OrderRepository orderRepository;
    private final TruckRepository truckRepository;
    private final LogisticsAssignmentRepository logisticsAssignmentRepository;
    private final TransactionRepository transactionRepository;

    public DashboardStats getFarmerDashboard(Long userId) {
        long totalCropListings = cropListingRepository.countByFarmerId(userId);
        long activeCropListings = cropListingRepository.countByFarmerIdAndStatus(userId, ListingStatus.AVAILABLE);
        long pendingRequests = purchaseRequestRepository.countBySellerIdAndStatus(userId, PurchaseRequestStatus.PENDING);
        long totalOrdersReceived = orderRepository.countBySellerId(userId);
        long completedOrders = orderRepository.countBySellerIdAndStatus(userId, OrderStatus.COMPLETED);
        BigDecimal totalRevenue = orderRepository.sumTotalAmountBySellerId(userId);
        Double totalQuantitySold = orderRepository.sumQuantityBySellerId(userId);
        long activeWasteListings = wasteListingRepository.countByStatus(ListingStatus.AVAILABLE);

        return DashboardStats.builder()
                .totalCropListings(totalCropListings)
                .activeCropListings(activeCropListings)
                .totalOrdersReceived(totalOrdersReceived)
                .pendingOrders(pendingRequests)
                .completedOrders(completedOrders)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .totalQuantitySoldTons(totalQuantitySold != null ? totalQuantitySold : 0.0)
                .activeWasteListings(activeWasteListings)
                .build();
    }

    public DashboardStats getIndustryDashboard(Long userId) {
        long totalWasteListings = wasteListingRepository.countByIndustryId(userId);
        long activeWasteListings = wasteListingRepository.countByIndustryIdAndStatus(userId, ListingStatus.AVAILABLE);
        long pendingRequests = purchaseRequestRepository.countBySellerIdAndStatus(userId, PurchaseRequestStatus.PENDING);
        long totalOrdersPlaced = orderRepository.countByBuyerId(userId);
        long completedOrders = orderRepository.countByBuyerIdAndStatus(userId, OrderStatus.COMPLETED)
                + orderRepository.countBySellerIdAndStatus(userId, OrderStatus.COMPLETED);
        BigDecimal totalSpent = orderRepository.sumTotalAmountByBuyerId(userId);
        BigDecimal totalRevenue = orderRepository.sumTotalAmountBySellerId(userId);
        Double totalQtyPurchased = orderRepository.sumQuantityByBuyerId(userId);
        long activeCropListings = cropListingRepository.countByStatus(ListingStatus.AVAILABLE);

        return DashboardStats.builder()
                .totalWasteListings(totalWasteListings)
                .activeWasteListings(activeWasteListings)
                .activeCropListings(activeCropListings)
                .totalPurchaseRequests(pendingRequests)
                .totalOrdersPlaced(totalOrdersPlaced)
                .completedOrders(completedOrders)
                .totalSpent(totalSpent != null ? totalSpent : BigDecimal.ZERO)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .totalQuantityPurchasedTons(totalQtyPurchased != null ? totalQtyPurchased : 0.0)
                .build();
    }

    public DashboardStats getLogisticsDashboard(Long userId) {
        long totalTrucks = truckRepository.countByLogisticsProfileUserId(userId);
        long availableTrucks = truckRepository.countByLogisticsProfileUserIdAndAvailability(userId, TruckAvailability.AVAILABLE);
        long totalAssignments = logisticsAssignmentRepository.countByTruckLogisticsProfileUserId(userId);
        long activeDeliveries = logisticsAssignmentRepository.countByTruckLogisticsProfileUserIdAndStatus(userId, DeliveryStatus.IN_TRANSIT)
                + logisticsAssignmentRepository.countByTruckLogisticsProfileUserIdAndStatus(userId, DeliveryStatus.ASSIGNED)
                + logisticsAssignmentRepository.countByTruckLogisticsProfileUserIdAndStatus(userId, DeliveryStatus.PICKUP_SCHEDULED);
        long completedDeliveries = logisticsAssignmentRepository.countByTruckLogisticsProfileUserIdAndStatus(userId, DeliveryStatus.COMPLETED)
                + logisticsAssignmentRepository.countByTruckLogisticsProfileUserIdAndStatus(userId, DeliveryStatus.DELIVERED);

        return DashboardStats.builder()
                .totalTrucks(totalTrucks)
                .availableTrucks(availableTrucks)
                .totalAssignments(totalAssignments)
                .activeDeliveries(activeDeliveries)
                .completedDeliveries(completedDeliveries)
                .build();
    }

    public DashboardStats getAdminDashboard() {
        long totalUsers = userRepository.count();
        long totalFarmers = userRepository.countByRole(UserRole.FARMER);
        long totalIndustries = userRepository.countByRole(UserRole.INDUSTRY);
        long totalLogistics = userRepository.countByRole(UserRole.LOGISTICS);
        long activeCropListings = cropListingRepository.countByStatus(ListingStatus.AVAILABLE);
        long activeWasteListings = wasteListingRepository.countByStatus(ListingStatus.AVAILABLE);
        long completedOrders = orderRepository.countByStatus(OrderStatus.COMPLETED);
        long totalTransactions = transactionRepository.count();
        BigDecimal totalTxnValue = transactionRepository.sumTotalAmount();

        return DashboardStats.builder()
                .totalUsers(totalUsers)
                .totalFarmers(totalFarmers)
                .totalIndustries(totalIndustries)
                .totalLogisticsProviders(totalLogistics)
                .activeCropListings(activeCropListings)
                .activeWasteListings(activeWasteListings)
                .completedOrders(completedOrders)
                .totalTransactions(totalTransactions)
                .totalTransactionValue(totalTxnValue != null ? totalTxnValue : BigDecimal.ZERO)
                .build();
    }
}
