package com.agricycle.controller;

import com.agricycle.dto.ApiResponse;
import com.agricycle.dto.WasteListingRequest;
import com.agricycle.dto.WasteListingResponse;
import com.agricycle.entity.User;
import com.agricycle.repository.UserRepository;
import com.agricycle.service.WasteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/waste")
@RequiredArgsConstructor
public class WasteController {

    private final WasteService wasteService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<WasteListingResponse>> createListing(
            @Valid @RequestBody WasteListingRequest request,
            Authentication auth) {
        User user = getCurrentUser(auth);
        WasteListingResponse created = wasteService.createListing(request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Waste listing created", created));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<WasteListingResponse>>> getAllListings() {
        return ResponseEntity.ok(ApiResponse.success("Waste listings retrieved", wasteService.getAllListings()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WasteListingResponse>> getListingById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Waste listing retrieved", wasteService.getListingById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WasteListingResponse>> updateListing(
            @PathVariable Long id,
            @Valid @RequestBody WasteListingRequest request,
            Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Waste listing updated", wasteService.updateListing(id, request, user.getId())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteListing(@PathVariable Long id, Authentication auth) {
        User user = getCurrentUser(auth);
        wasteService.deleteListing(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Waste listing deleted"));
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<WasteListingResponse>>> getNearbyListings(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "50") double radiusKm) {
        return ResponseEntity.ok(ApiResponse.success("Nearby waste retrieved", wasteService.getNearbyListings(lat, lng, radiusKm)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<WasteListingResponse>>> searchListings(
            @RequestParam(required = false) String wasteName,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Double minQuantity) {
        return ResponseEntity.ok(ApiResponse.success("Search results",
                wasteService.searchListings(wasteName, category, minPrice, maxPrice, minQuantity)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<WasteListingResponse>>> getMyListings(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("My waste listings retrieved", wasteService.getMyListings(user.getId())));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
