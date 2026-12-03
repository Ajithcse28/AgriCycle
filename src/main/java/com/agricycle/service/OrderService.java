package com.agricycle.service;

import com.agricycle.dto.OrderResponse;
import com.agricycle.entity.*;
import com.agricycle.enums.*;
import com.agricycle.repository.*;
import com.agricycle.websocket.WebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final LogisticsAssignmentRepository logisticsAssignmentRepository;
    private final CropListingRepository cropListingRepository;
    private final WasteListingRepository wasteListingRepository;
    private final TransactionRepository transactionRepository;
    private final NotificationService notificationService;
    private final WebSocketService webSocketService;

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrders(Long userId) {
        return orderRepository.findByBuyerIdOrSellerIdOrderByCreatedAtDesc(userId, userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        boolean isBuyerOrSeller = order.getBuyer().getId().equals(userId) || order.getSeller().getId().equals(userId);
        boolean isAssignedLogisticsProvider = logisticsAssignmentRepository
                .existsByOrderIdAndTruckLogisticsProfileUserId(orderId, userId);
        if (!isBuyerOrSeller && !isAssignedLogisticsProvider) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to view this order");
        }
        return toResponse(order);
    }

    @Transactional
    public OrderResponse confirmDelivery(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (!order.getBuyer().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the buyer can confirm delivery");
        }
        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order cannot be confirmed in status: " + order.getStatus());
        }

        order.setStatus(OrderStatus.COMPLETED);
        order.setDeliveredAt(LocalDateTime.now());
        Order saved = orderRepository.save(order);

        logisticsAssignmentRepository.findByOrderId(orderId).ifPresent(assignment -> {
            assignment.setStatus(DeliveryStatus.COMPLETED);
            assignment.setActualDeliveryDate(java.time.LocalDate.now());
            logisticsAssignmentRepository.save(assignment);
        });

        Transaction transaction = Transaction.builder()
                .order(saved)
                .payer(saved.getBuyer())
                .payee(saved.getSeller())
                .amount(saved.getTotalAmount())
                .transactionType(saved.getListingType().name() + "_TRADE")
                .transactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .status("COMPLETED")
                .build();
        transactionRepository.save(transaction);

        notificationService.createNotification(
                saved.getSeller().getId(),
                "Order Completed",
                "Order #" + saved.getId() + " delivery confirmed by " + saved.getBuyer().getFullName(),
                NotificationType.DELIVERY_COMPLETED,
                saved.getId(),
                "ORDER"
        );

        OrderResponse response = toResponse(saved);
        webSocketService.publishOrderUpdate("ORDER_STATUS_UPDATED", response);
        return response;
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (!order.getBuyer().getId().equals(userId) && !order.getSeller().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to cancel this order");
        }
        if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot cancel order in status: " + order.getStatus());
        }

        if (order.getListingType() == ListingType.CROP && order.getCropListing() != null) {
            CropListing crop = order.getCropListing();
            crop.setQuantityTons(crop.getQuantityTons() + order.getQuantityTons());
            if (crop.getStatus() == ListingStatus.SOLD_OUT) {
                crop.setStatus(ListingStatus.AVAILABLE);
            }
            cropListingRepository.save(crop);
        } else if (order.getListingType() == ListingType.WASTE && order.getWasteListing() != null) {
            WasteListing waste = order.getWasteListing();
            waste.setQuantityTons(waste.getQuantityTons() + order.getQuantityTons());
            if (waste.getStatus() == ListingStatus.SOLD_OUT) {
                waste.setStatus(ListingStatus.AVAILABLE);
            }
            wasteListingRepository.save(waste);
        }

        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);
        OrderResponse response = toResponse(saved);
        webSocketService.publishOrderUpdate("ORDER_STATUS_UPDATED", response);
        return response;
    }

    public OrderResponse toResponse(Order o) {
        OrderResponse.OrderResponseBuilder builder = OrderResponse.builder()
                .orderId(o.getId())
                .orderStatus(o.getStatus().name())
                .listingType(o.getListingType().name())
                .orderDate(o.getCreatedAt())
                .updatedAt(o.getUpdatedAt())
                .quantityTons(o.getQuantityTons())
                .pricePerTon(o.getPricePerTon())
                .totalAmount(o.getTotalAmount())
                .location(o.getPickupLocation())
                .buyerId(o.getBuyer().getId())
                .buyerName(o.getBuyer().getFullName())
                .buyerEmail(o.getBuyer().getEmail())
                .buyerPhone(o.getBuyer().getPhone())
                .sellerId(o.getSeller().getId())
                .sellerName(o.getSeller().getFullName())
                .sellerEmail(o.getSeller().getEmail())
                .sellerPhone(o.getSeller().getPhone())
                .deliveryDate(o.getDeliveredAt());

        if (o.getCropListing() != null) {
            builder.listingId(o.getCropListing().getId())
                    .listingName(o.getCropListing().getCropName())
                    .listingCategory(o.getCropListing().getCropCategory().getName())
                    .quality(o.getCropListing().getCropQuality());
        } else if (o.getWasteListing() != null) {
            builder.listingId(o.getWasteListing().getId())
                    .listingName(o.getWasteListing().getWasteName())
                    .listingCategory(o.getWasteListing().getWasteCategory().getName())
                    .quality(o.getWasteListing().getWasteCondition());
        }

        logisticsAssignmentRepository.findByOrderId(o.getId()).ifPresent(la -> {
            builder.logisticsAssignmentId(la.getId())
                    .logisticsProviderName(la.getTruck().getLogisticsProfile().getCompanyName())
                    .truckRegistrationNumber(la.getTruck().getRegistrationNumber())
                    .driverName(la.getTruck().getDriverName())
                    .driverPhone(la.getTruck().getDriverPhone())
                    .logisticsStatus(la.getStatus().name())
                    .trackingNotes(la.getNotes());
        });

        return builder.build();
    }
}
