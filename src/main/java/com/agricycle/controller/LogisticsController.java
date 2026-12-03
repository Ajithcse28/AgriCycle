package com.agricycle.controller;

import com.agricycle.dto.ApiResponse;
import com.agricycle.dto.LogisticsAssignmentRequest;
import com.agricycle.dto.TruckRequest;
import com.agricycle.dto.TruckResponse;
import com.agricycle.entity.User;
import com.agricycle.enums.DeliveryStatus;
import com.agricycle.enums.UserRole;
import com.agricycle.repository.UserRepository;
import com.agricycle.service.LogisticsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LogisticsController {

    private final LogisticsService logisticsService;
    private final UserRepository userRepository;

    @PostMapping("/trucks")
    public ResponseEntity<ApiResponse<TruckResponse>> addTruck(
            @Valid @RequestBody TruckRequest request,
            Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Truck registered", logisticsService.addTruck(request, user.getId())));
    }

    @GetMapping("/trucks")
    public ResponseEntity<ApiResponse<List<TruckResponse>>> getTrucks(Authentication auth) {
        User user = getCurrentUser(auth);
        if (user.getRole() == UserRole.LOGISTICS) {
            return ResponseEntity.ok(ApiResponse.success("My trucks retrieved", logisticsService.getMyTrucks(user.getId())));
        }
        return ResponseEntity.ok(ApiResponse.success("Available trucks retrieved", logisticsService.getAllAvailableTrucks()));
    }

    @PostMapping("/logistics/assign")
    public ResponseEntity<ApiResponse<Map<String, Object>>> assignLogistics(
            @Valid @RequestBody LogisticsAssignmentRequest request,
            Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Logistics assigned successfully",
                logisticsService.assignLogistics(request, user.getId())));
    }

    @PutMapping("/logistics/{id}/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateStatus(
            @PathVariable Long id,
            @RequestParam DeliveryStatus status,
            Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Delivery status updated",
                logisticsService.updateDeliveryStatus(id, status, user.getId())));
    }

    @GetMapping("/logistics/assignments")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyAssignments(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Assignments retrieved",
                logisticsService.getMyAssignments(user.getId())));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
