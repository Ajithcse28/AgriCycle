package com.agricycle.controller;

import com.agricycle.dto.*;
import com.agricycle.entity.*;
import com.agricycle.enums.ListingStatus;
import com.agricycle.enums.UserRole;
import com.agricycle.repository.*;
import com.agricycle.service.AiChatService;
import com.agricycle.service.CropService;
import com.agricycle.service.WasteService;
import com.agricycle.util.GeoUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final AiChatService aiChatService;
    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final IndustryProfileRepository industryProfileRepository;
    private final CropListingRepository cropListingRepository;
    private final WasteListingRepository wasteListingRepository;
    private final CropService cropService;
    private final WasteService wasteService;

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<AiChatResponse>> chat(
            @Valid @RequestBody AiChatRequest request,
            Authentication auth) {
        User user = getCurrentUser(auth);
        AiChatResponse response = aiChatService.chat(request.getMessage(), request.getConversationId(), user.getId());
        return ResponseEntity.ok(ApiResponse.success("AI response generated", response));
    }

    @PostMapping("/recommendations")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRecommendations(Authentication auth) {
        User user = getCurrentUser(auth);
        double lat = 11.1271;
        double lng = 78.6569;

        if (user.getRole() == UserRole.FARMER) {
            FarmerProfile fp = farmerProfileRepository.findByUserId(user.getId()).orElse(null);
            if (fp != null && fp.getLatitude() != null) {
                lat = fp.getLatitude();
                lng = fp.getLongitude();
            }
            double finalLat = lat;
            double finalLng = lng;
            List<WasteListingResponse> recommendedWaste = wasteListingRepository.findByStatus(ListingStatus.AVAILABLE)
                    .stream()
                    .map(w -> {
                        double dist = w.getLatitude() != null
                                ? GeoUtils.calculateDistance(finalLat, finalLng, w.getLatitude(), w.getLongitude())
                                : 999.0;
                        return wasteService.toResponse(w, dist);
                    })
                    .sorted(Comparator.comparingDouble(w -> w.getDistance() != null ? w.getDistance() : 999.0))
                    .limit(10)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success("Recommendations fetched", Map.of(
                    "type", "WASTE",
                    "recommendations", recommendedWaste
            )));
        } else {
            IndustryProfile ip = industryProfileRepository.findByUserId(user.getId()).orElse(null);
            if (ip != null && ip.getLatitude() != null) {
                lat = ip.getLatitude();
                lng = ip.getLongitude();
            }
            double finalLat = lat;
            double finalLng = lng;
            List<CropListingResponse> recommendedCrops = cropListingRepository.findByStatus(ListingStatus.AVAILABLE)
                    .stream()
                    .map(c -> {
                        double dist = c.getLatitude() != null
                                ? GeoUtils.calculateDistance(finalLat, finalLng, c.getLatitude(), c.getLongitude())
                                : 999.0;
                        return cropService.toResponse(c, dist);
                    })
                    .sorted(Comparator.comparingDouble(c -> c.getDistance() != null ? c.getDistance() : 999.0))
                    .limit(10)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponse.success("Recommendations fetched", Map.of(
                    "type", "CROP",
                    "recommendations", recommendedCrops
            )));
        }
    }

    @PostMapping("/smart-match")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> smartMatch(
            @RequestBody Map<String, Object> criteria,
            Authentication auth) {
        User user = getCurrentUser(auth);
        String listingType = String.valueOf(criteria.getOrDefault("listingType", "CROP")).toUpperCase();
        String query = criteria.get("query") != null ? criteria.get("query").toString().toLowerCase() : "";
        double requiredQty = criteria.get("requiredQuantityTons") != null
                ? Double.parseDouble(criteria.get("requiredQuantityTons").toString()) : 1.0;
        double maxDistance = criteria.get("maxDistanceKm") != null
                ? Double.parseDouble(criteria.get("maxDistanceKm").toString()) : 200.0;

        double userLat = 11.1271;
        double userLng = 78.6569;
        if (user.getRole() == UserRole.FARMER) {
            FarmerProfile fp = farmerProfileRepository.findByUserId(user.getId()).orElse(null);
            if (fp != null && fp.getLatitude() != null) {
                userLat = fp.getLatitude();
                userLng = fp.getLongitude();
            }
        } else if (user.getRole() == UserRole.INDUSTRY) {
            IndustryProfile ip = industryProfileRepository.findByUserId(user.getId()).orElse(null);
            if (ip != null && ip.getLatitude() != null) {
                userLat = ip.getLatitude();
                userLng = ip.getLongitude();
            }
        }

        double finalLat = userLat;
        double finalLng = userLng;
        List<Map<String, Object>> scored = new ArrayList<>();

        if ("WASTE".equals(listingType)) {
            for (WasteListing w : wasteListingRepository.findByStatus(ListingStatus.AVAILABLE)) {
                if (!query.isBlank() && !w.getWasteName().toLowerCase().contains(query)
                        && !w.getWasteCategory().getName().toLowerCase().contains(query)) {
                    continue;
                }
                double dist = w.getLatitude() != null
                        ? GeoUtils.calculateDistance(finalLat, finalLng, w.getLatitude(), w.getLongitude())
                        : 100.0;
                if (dist > maxDistance) continue;

                double distScore = Math.max(0, 1.0 - (dist / maxDistance)) * 0.4;
                double qtyScore = (w.getQuantityTons() >= requiredQty ? 1.0 : w.getQuantityTons() / requiredQty) * 0.3;
                double priceScore = Math.max(0, 1.0 - (w.getPricePerTon().doubleValue() / 10000.0)) * 0.2;
                double freshScore = 0.1;
                double totalScore = Math.round((distScore + qtyScore + priceScore + freshScore) * 1000.0) / 10.0;

                Map<String, Object> item = new HashMap<>();
                item.put("listing", wasteService.toResponse(w, dist));
                item.put("matchScore", totalScore);
                scored.add(item);
            }
        } else {
            for (CropListing c : cropListingRepository.findByStatus(ListingStatus.AVAILABLE)) {
                if (!query.isBlank() && !c.getCropName().toLowerCase().contains(query)
                        && !c.getCropCategory().getName().toLowerCase().contains(query)) {
                    continue;
                }
                double dist = c.getLatitude() != null
                        ? GeoUtils.calculateDistance(finalLat, finalLng, c.getLatitude(), c.getLongitude())
                        : 100.0;
                if (dist > maxDistance) continue;

                double distScore = Math.max(0, 1.0 - (dist / maxDistance)) * 0.4;
                double qtyScore = (c.getQuantityTons() >= requiredQty ? 1.0 : c.getQuantityTons() / requiredQty) * 0.3;
                double priceScore = Math.max(0, 1.0 - (c.getPricePerTon().doubleValue() / 100000.0)) * 0.2;
                double freshScore = 0.1;
                double totalScore = Math.round((distScore + qtyScore + priceScore + freshScore) * 1000.0) / 10.0;

                Map<String, Object> item = new HashMap<>();
                item.put("listing", cropService.toResponse(c, dist));
                item.put("matchScore", totalScore);
                scored.add(item);
            }
        }

        scored.sort((a, b) -> Double.compare((double) b.get("matchScore"), (double) a.get("matchScore")));
        return ResponseEntity.ok(ApiResponse.success("Smart matches calculated", scored));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
    }
}
