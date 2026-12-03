package com.agricycle.controller;

import com.agricycle.dto.*;
import com.agricycle.entity.User;
import com.agricycle.repository.UserRepository;
import com.agricycle.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepository;

    @PostMapping("/api/auth/register/farmer")
    public ResponseEntity<ApiResponse<AuthResponse>> registerFarmer(@Valid @RequestBody RegisterFarmerRequest request) {
        AuthResponse response = authService.registerFarmer(request);
        return ResponseEntity.ok(ApiResponse.success("Farmer registered successfully", response));
    }

    @PostMapping("/api/auth/register/industry")
    public ResponseEntity<ApiResponse<AuthResponse>> registerIndustry(@Valid @RequestBody RegisterIndustryRequest request) {
        AuthResponse response = authService.registerIndustry(request);
        return ResponseEntity.ok(ApiResponse.success("Industry registered successfully", response));
    }

    @PostMapping("/api/auth/register/logistics")
    public ResponseEntity<ApiResponse<AuthResponse>> registerLogistics(@Valid @RequestBody RegisterLogisticsRequest request) {
        AuthResponse response = authService.registerLogistics(request);
        return ResponseEntity.ok(ApiResponse.success("Logistics provider registered successfully", response));
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @GetMapping("/api/auth/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", authService.getProfile(user.getId())));
    }

    @GetMapping("/api/farmers/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getFarmerProfile(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Farmer profile retrieved", authService.getProfile(user.getId())));
    }

    @PutMapping("/api/farmers/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateFarmerProfile(
            @RequestBody UserProfileResponse.FarmerProfile profile,
            Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Farmer profile updated", authService.updateFarmerProfile(user.getId(), profile)));
    }

    @GetMapping("/api/industries/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getIndustryProfile(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Industry profile retrieved", authService.getProfile(user.getId())));
    }

    @PutMapping("/api/industries/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateIndustryProfile(
            @RequestBody UserProfileResponse.IndustryProfile profile,
            Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Industry profile updated", authService.updateIndustryProfile(user.getId(), profile)));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
