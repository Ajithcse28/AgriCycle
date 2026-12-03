package com.agricycle.controller;

import com.agricycle.dto.*;
import com.agricycle.entity.*;
import com.agricycle.repository.*;
import com.agricycle.service.CropService;
import com.agricycle.service.DashboardService;
import com.agricycle.service.OrderService;
import com.agricycle.service.WasteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;
    private final OrderService orderService;
    private final CropService cropService;
    private final WasteService wasteService;
    private final CropCategoryRepository cropCategoryRepository;
    private final WasteCategoryRepository wasteCategoryRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<DashboardStats>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success("Admin dashboard stats", dashboardService.getAdminDashboard()));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAllUsers() {
        List<Map<String, Object>> users = userRepository.findAll().stream().map(u -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("fullName", u.getFullName());
            map.put("email", u.getEmail());
            map.put("phone", u.getPhone());
            map.put("role", u.getRole().name());
            map.put("enabled", u.getEnabled());
            map.put("createdAt", u.getCreatedAt());
            return map;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", users));
    }

    @PutMapping("/users/{id}/toggle-status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleUserStatus(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setEnabled(!user.getEnabled());
        userRepository.save(user);
        return ResponseEntity.ok(ApiResponse.success("User status updated", Map.of(
                "id", user.getId(),
                "enabled", user.getEnabled()
        )));
    }

    @GetMapping("/orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        return ResponseEntity.ok(ApiResponse.success("All orders retrieved", orderService.getAllOrders()));
    }

    @GetMapping("/listings/crops")
    public ResponseEntity<ApiResponse<List<CropListingResponse>>> getAllCropListings() {
        return ResponseEntity.ok(ApiResponse.success("All crop listings", cropService.getAllListings()));
    }

    @GetMapping("/listings/waste")
    public ResponseEntity<ApiResponse<List<WasteListingResponse>>> getAllWasteListings() {
        return ResponseEntity.ok(ApiResponse.success("All waste listings", wasteService.getAllListings()));
    }

    @GetMapping("/categories/crops")
    public ResponseEntity<ApiResponse<List<CropCategory>>> getCropCategories() {
        return ResponseEntity.ok(ApiResponse.success("Crop categories", cropCategoryRepository.findAll()));
    }

    @GetMapping("/categories/waste")
    public ResponseEntity<ApiResponse<List<WasteCategory>>> getWasteCategories() {
        return ResponseEntity.ok(ApiResponse.success("Waste categories", wasteCategoryRepository.findAll()));
    }
}
