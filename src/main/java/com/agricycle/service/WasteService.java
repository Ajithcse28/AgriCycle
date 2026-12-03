package com.agricycle.service;

import com.agricycle.dto.WasteListingRequest;
import com.agricycle.dto.WasteListingResponse;
import com.agricycle.entity.User;
import com.agricycle.entity.WasteCategory;
import com.agricycle.entity.WasteListing;
import com.agricycle.enums.ListingStatus;
import com.agricycle.enums.UserRole;
import com.agricycle.repository.UserRepository;
import com.agricycle.repository.WasteCategoryRepository;
import com.agricycle.repository.WasteListingRepository;
import com.agricycle.util.GeoUtils;
import com.agricycle.websocket.WebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WasteService {

    private final WasteListingRepository wasteListingRepository;
    private final WasteCategoryRepository wasteCategoryRepository;
    private final UserRepository userRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public WasteListingResponse createListing(WasteListingRequest request, Long userId) {
        User industry = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (industry.getRole() != UserRole.INDUSTRY) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only industries can create waste listings");
        }

        WasteCategory category = wasteCategoryRepository.findById(request.getWasteCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid waste category"));

        BigDecimal totalAmount = request.getPricePerTon()
                .multiply(BigDecimal.valueOf(request.getQuantityTons()));

        WasteListing listing = WasteListing.builder()
                .industry(industry)
                .wasteCategory(category)
                .wasteName(request.getWasteName())
                .wasteType(request.getWasteType())
                .quantityTons(request.getQuantityTons())
                .pricePerTon(request.getPricePerTon())
                .totalAmount(totalAmount)
                .wasteCondition(request.getWasteCondition())
                .moisturePercentage(request.getMoisturePercentage())
                .location(request.getLocation())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .status(ListingStatus.AVAILABLE)
                .build();

        WasteListing saved = wasteListingRepository.save(listing);
        WasteListingResponse response = toResponse(saved, null);
        webSocketService.publishWasteListingEvent("WASTE_LISTING_CREATED", response);
        return response;
    }

    public List<WasteListingResponse> getAllListings() {
        return wasteListingRepository.findByStatus(ListingStatus.AVAILABLE)
                .stream()
                .map(w -> toResponse(w, null))
                .collect(Collectors.toList());
    }

    public WasteListingResponse getListingById(Long id) {
        WasteListing listing = wasteListingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Waste listing not found"));
        return toResponse(listing, null);
    }

    @Transactional
    public WasteListingResponse updateListing(Long id, WasteListingRequest request, Long userId) {
        WasteListing listing = wasteListingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Waste listing not found"));
        if (!listing.getIndustry().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update your own waste listings");
        }

        WasteCategory category = wasteCategoryRepository.findById(request.getWasteCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid waste category"));

        listing.setWasteCategory(category);
        listing.setWasteName(request.getWasteName());
        listing.setWasteType(request.getWasteType());
        listing.setQuantityTons(request.getQuantityTons());
        listing.setPricePerTon(request.getPricePerTon());
        listing.setTotalAmount(request.getPricePerTon().multiply(BigDecimal.valueOf(request.getQuantityTons())));
        listing.setWasteCondition(request.getWasteCondition());
        listing.setMoisturePercentage(request.getMoisturePercentage());
        listing.setLocation(request.getLocation());
        listing.setLatitude(request.getLatitude());
        listing.setLongitude(request.getLongitude());

        WasteListing updated = wasteListingRepository.save(listing);
        WasteListingResponse response = toResponse(updated, null);
        webSocketService.publishWasteListingEvent("WASTE_LISTING_UPDATED", response);
        return response;
    }

    @Transactional
    public void deleteListing(Long id, Long userId) {
        WasteListing listing = wasteListingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Waste listing not found"));
        if (!listing.getIndustry().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own waste listings");
        }
        listing.setStatus(ListingStatus.REMOVED);
        wasteListingRepository.save(listing);
        webSocketService.publishWasteListingEvent("WASTE_LISTING_REMOVED", toResponse(listing, null));
    }

    public List<WasteListingResponse> getNearbyListings(double lat, double lng, double radiusKm) {
        return wasteListingRepository.findNearbyListings(lat, lng, radiusKm)
                .stream()
                .map(w -> toResponse(w, GeoUtils.calculateDistance(lat, lng, w.getLatitude(), w.getLongitude())))
                .collect(Collectors.toList());
    }

    public List<WasteListingResponse> searchListings(String wasteName, String category, Double minPrice, Double maxPrice, Double minQuantity) {
        return wasteListingRepository.findByStatus(ListingStatus.AVAILABLE)
                .stream()
                .filter(w -> wasteName == null || wasteName.isBlank() || w.getWasteName().toLowerCase().contains(wasteName.toLowerCase()))
                .filter(w -> category == null || category.isBlank() || w.getWasteCategory().getName().equalsIgnoreCase(category))
                .filter(w -> minPrice == null || w.getPricePerTon().doubleValue() >= minPrice)
                .filter(w -> maxPrice == null || w.getPricePerTon().doubleValue() <= maxPrice)
                .filter(w -> minQuantity == null || w.getQuantityTons() >= minQuantity)
                .map(w -> toResponse(w, null))
                .collect(Collectors.toList());
    }

    public List<WasteListingResponse> getMyListings(Long userId) {
        return wasteListingRepository.findByIndustryId(userId)
                .stream()
                .filter(w -> w.getStatus() != ListingStatus.REMOVED)
                .map(w -> toResponse(w, null))
                .collect(Collectors.toList());
    }

    public WasteListingResponse toResponse(WasteListing w, Double distance) {
        return WasteListingResponse.builder()
                .id(w.getId())
                .wasteName(w.getWasteName())
                .wasteCategoryId(w.getWasteCategory().getId())
                .wasteCategoryName(w.getWasteCategory().getName())
                .wasteType(w.getWasteType())
                .quantityTons(w.getQuantityTons())
                .pricePerTon(w.getPricePerTon())
                .wasteCondition(w.getWasteCondition())
                .moisturePercentage(w.getMoisturePercentage())
                .location(w.getLocation())
                .latitude(w.getLatitude())
                .longitude(w.getLongitude())
                .status(w.getStatus().name())
                .createdAt(w.getCreatedAt())
                .updatedAt(w.getUpdatedAt())
                .industryId(w.getIndustry().getId())
                .industryName(w.getIndustry().getFullName())
                .distance(distance)
                .build();
    }
}
