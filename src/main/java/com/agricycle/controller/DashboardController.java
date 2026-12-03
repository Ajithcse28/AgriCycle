package com.agricycle.controller;

import com.agricycle.dto.ApiResponse;
import com.agricycle.dto.DashboardStats;
import com.agricycle.entity.User;
import com.agricycle.repository.UserRepository;
import com.agricycle.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    @GetMapping("/farmer")
    public ResponseEntity<ApiResponse<DashboardStats>> getFarmerDashboard(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Farmer dashboard stats", dashboardService.getFarmerDashboard(user.getId())));
    }

    @GetMapping("/industry")
    public ResponseEntity<ApiResponse<DashboardStats>> getIndustryDashboard(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Industry dashboard stats", dashboardService.getIndustryDashboard(user.getId())));
    }

    @GetMapping("/logistics")
    public ResponseEntity<ApiResponse<DashboardStats>> getLogisticsDashboard(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Logistics dashboard stats", dashboardService.getLogisticsDashboard(user.getId())));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
