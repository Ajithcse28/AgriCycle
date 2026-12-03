package com.agricycle.controller;

import com.agricycle.dto.ApiResponse;
import com.agricycle.dto.CropListingRequest;
import com.agricycle.dto.CropListingResponse;
import com.agricycle.entity.User;
import com.agricycle.repository.UserRepository;
import com.agricycle.service.CropService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crops")
@RequiredArgsConstructor
public class CropController {

    private final CropService cropService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<CropListingResponse>> createListing(
            @Valid @RequestBody CropListingRequest request,
            Authentication auth) {
        User user = getCurrentUser(auth);
        CropListingResponse created = cropService.createListing(request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Crop listing created", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CropListingResponse>>> getAllListings() {
        return ResponseEntity.ok(ApiResponse.success("Crop listings retrieved", cropService.getAllListings()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CropListingResponse>> getListingById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Crop listing retrieved", cropService.getListingById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CropListingResponse>> updateListing(
            @PathVariable Long id,
            @Valid @RequestBody CropListingRequest request,
            Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Crop listing updated", cropService.updateListing(id, request, user.getId())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteListing(@PathVariable Long id, Authentication auth) {
        User user = getCurrentUser(auth);
        cropService.deleteListing(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Crop listing deleted"));
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<CropListingResponse>>> getNearbyListings(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "50") double radiusKm) {
        return ResponseEntity.ok(ApiResponse.success("Nearby crops retrieved", cropService.getNearbyListings(lat, lng, radiusKm)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<CropListingResponse>>> searchListings(
            @RequestParam(required = false) String cropName,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Double minQuantity) {
        return ResponseEntity.ok(ApiResponse.success("Search results",
                cropService.searchListings(cropName, category, minPrice, maxPrice, minQuantity)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<CropListingResponse>>> getMyListings(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("My crop listings retrieved", cropService.getMyListings(user.getId())));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
