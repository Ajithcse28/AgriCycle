package com.agricycle.service;

import com.agricycle.dto.LogisticsAssignmentRequest;
import com.agricycle.dto.TruckRequest;
import com.agricycle.dto.TruckResponse;
import com.agricycle.entity.*;
import com.agricycle.enums.*;
import com.agricycle.repository.*;
import com.agricycle.websocket.WebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LogisticsService {

    private final TruckRepository truckRepository;
    private final LogisticsProfileRepository logisticsProfileRepository;
    private final LogisticsAssignmentRepository logisticsAssignmentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final OrderService orderService;
    private final WebSocketService webSocketService;

    @Transactional
    public TruckResponse addTruck(TruckRequest request, Long userId) {
        LogisticsProfile profile = logisticsProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Only logistics providers can register trucks"));

        if (truckRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Truck with this registration number already exists");
        }

        Truck truck = Truck.builder()
                .logisticsProfile(profile)
                .registrationNumber(request.getRegistrationNumber())
                .truckType(request.getTruckType())
                .capacityTons(request.getCapacityTons())
                .driverName(request.getDriverName())
                .driverPhone(request.getDriverPhone())
                .availability(TruckAvailability.AVAILABLE)
                .build();

        return toTruckResponse(truckRepository.save(truck));
    }

    @Transactional(readOnly = true)
    public List<TruckResponse> getMyTrucks(Long userId) {
        return truckRepository.findByLogisticsProfileUserId(userId)
                .stream()
                .map(this::toTruckResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TruckResponse> getAllAvailableTrucks() {
        return truckRepository.findByAvailability(TruckAvailability.AVAILABLE)
                .stream()
                .map(this::toTruckResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> assignLogistics(LogisticsAssignmentRequest request, Long userId) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getBuyer().getId().equals(userId) && !order.getSeller().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to assign logistics for this order");
        }

        if (logisticsAssignmentRepository.findByOrderId(order.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Logistics already assigned to this order");
        }

        Truck truck = truckRepository.findById(request.getTruckId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Truck not found"));

        if (truck.getAvailability() != TruckAvailability.AVAILABLE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected truck is not currently available");
        }

        if (truck.getCapacityTons() < order.getQuantityTons()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Truck capacity (" + truck.getCapacityTons() + " tons) is less than order quantity (" + order.getQuantityTons() + " tons)");
        }

        User assignedBy = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        LogisticsAssignment assignment = LogisticsAssignment.builder()
                .order(order)
                .truck(truck)
                .assignedBy(assignedBy)
                .status(DeliveryStatus.ASSIGNED)
                .pickupLocation(order.getPickupLocation())
                .pickupLatitude(order.getPickupLatitude())
                .pickupLongitude(order.getPickupLongitude())
                .destinationLocation(order.getDeliveryLocation())
                .destinationLatitude(order.getDeliveryLatitude())
                .destinationLongitude(order.getDeliveryLongitude())
                .estimatedDeliveryDate(LocalDate.now().plusDays(2))
                .notes("Assigned truck " + truck.getRegistrationNumber())
                .build();

        LogisticsAssignment saved = logisticsAssignmentRepository.save(assignment);

        truck.setAvailability(TruckAvailability.ON_DUTY);
        truckRepository.save(truck);

        order.setStatus(OrderStatus.LOGISTICS_ASSIGNED);
        orderRepository.save(order);

        Long logisticsUserId = truck.getLogisticsProfile().getUser().getId();
        notificationService.createNotification(
                logisticsUserId,
                "New Delivery Assignment",
                "Truck " + truck.getRegistrationNumber() + " assigned to Order #" + order.getId() + " (" + order.getQuantityTons() + " tons)",
                NotificationType.LOGISTICS_ASSIGNED,
                saved.getId(),
                "LOGISTICS_ASSIGNMENT"
        );

        webSocketService.publishOrderUpdate("ORDER_STATUS_UPDATED", orderService.toResponse(order));
        return toAssignmentMap(saved);
    }

    @Transactional
    public Map<String, Object> updateDeliveryStatus(Long assignmentId, DeliveryStatus status, Long userId) {
        LogisticsAssignment assignment = logisticsAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Logistics assignment not found"));

        if (!assignment.getTruck().getLogisticsProfile().getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to update this delivery");
        }

        assignment.setStatus(status);
        Order order = assignment.getOrder();

        if (status == DeliveryStatus.PICKUP_SCHEDULED) {
            order.setStatus(OrderStatus.PICKUP_SCHEDULED);
        } else if (status == DeliveryStatus.IN_TRANSIT) {
            order.setStatus(OrderStatus.IN_TRANSIT);
        } else if (status == DeliveryStatus.DELIVERED || status == DeliveryStatus.COMPLETED) {
            order.setStatus(OrderStatus.DELIVERED);
            assignment.setActualDeliveryDate(LocalDate.now());
            Truck truck = assignment.getTruck();
            truck.setAvailability(TruckAvailability.AVAILABLE);
            truckRepository.save(truck);
        } else if (status == DeliveryStatus.CANCELLED) {
            Truck truck = assignment.getTruck();
            truck.setAvailability(TruckAvailability.AVAILABLE);
            truckRepository.save(truck);
        }

        orderRepository.save(order);
        LogisticsAssignment saved = logisticsAssignmentRepository.save(assignment);

        webSocketService.publishOrderUpdate("DELIVERY_STATUS_UPDATED", orderService.toResponse(order));
        return toAssignmentMap(saved);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMyAssignments(Long userId) {
        return logisticsAssignmentRepository.findByTruckLogisticsProfileUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toAssignmentMap)
                .collect(Collectors.toList());
    }

    private TruckResponse toTruckResponse(Truck t) {
        return TruckResponse.builder()
                .id(t.getId())
                .registrationNumber(t.getRegistrationNumber())
                .truckType(t.getTruckType())
                .capacityTons(t.getCapacityTons())
                .driverName(t.getDriverName())
                .driverPhone(t.getDriverPhone())
                .isAvailable(t.getAvailability() == TruckAvailability.AVAILABLE)
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .logisticsProviderId(t.getLogisticsProfile().getId())
                .logisticsProviderName(t.getLogisticsProfile().getCompanyName())
                .build();
    }

    private Map<String, Object> toAssignmentMap(LogisticsAssignment la) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", la.getId());
        map.put("orderId", la.getOrder().getId());
        map.put("truckId", la.getTruck().getId());
        map.put("truckRegistrationNumber", la.getTruck().getRegistrationNumber());
        map.put("driverName", la.getTruck().getDriverName());
        map.put("driverPhone", la.getTruck().getDriverPhone());
        map.put("quantityTons", la.getOrder().getQuantityTons());
        map.put("status", la.getStatus().name());
        map.put("pickupLocation", la.getPickupLocation());
        map.put("pickupLatitude", la.getPickupLatitude());
        map.put("pickupLongitude", la.getPickupLongitude());
        map.put("destinationLocation", la.getDestinationLocation());
        map.put("destinationLatitude", la.getDestinationLatitude());
        map.put("destinationLongitude", la.getDestinationLongitude());
        map.put("estimatedDeliveryDate", la.getEstimatedDeliveryDate());
        map.put("actualDeliveryDate", la.getActualDeliveryDate());
        map.put("notes", la.getNotes());
        map.put("createdAt", la.getCreatedAt());
        return map;
    }
}
