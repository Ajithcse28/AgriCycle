package com.agricycle.service;

import com.agricycle.dto.CropListingRequest;
import com.agricycle.dto.CropListingResponse;
import com.agricycle.entity.CropCategory;
import com.agricycle.entity.CropListing;
import com.agricycle.entity.User;
import com.agricycle.enums.ListingStatus;
import com.agricycle.enums.UserRole;
import com.agricycle.repository.CropCategoryRepository;
import com.agricycle.repository.CropListingRepository;
import com.agricycle.repository.UserRepository;
import com.agricycle.util.GeoUtils;
import com.agricycle.websocket.WebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CropService {

    private final CropListingRepository cropListingRepository;
    private final CropCategoryRepository cropCategoryRepository;
    private final UserRepository userRepository;
    private final WebSocketService webSocketService;

    @Transactional
    public CropListingResponse createListing(CropListingRequest request, Long userId) {
        User farmer = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (farmer.getRole() != UserRole.FARMER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only farmers can create crop listings");
        }

        CropCategory category = cropCategoryRepository.findById(request.getCropCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid crop category"));

        BigDecimal totalAmount = request.getPricePerTon()
                .multiply(BigDecimal.valueOf(request.getQuantityTons()));

        LocalDate harvestDate = null;
        if (request.getHarvestDate() != null && !request.getHarvestDate().isBlank()) {
            harvestDate = LocalDate.parse(request.getHarvestDate());
        }

        CropListing listing = CropListing.builder()
                .farmer(farmer)
                .cropCategory(category)
                .cropName(request.getCropName())
                .cropVariety(request.getCropVariety())
                .quantityTons(request.getQuantityTons())
                .pricePerTon(request.getPricePerTon())
                .totalAmount(totalAmount)
                .harvestDate(harvestDate)
                .cropQuality(request.getCropQuality())
                .moisturePercentage(request.getMoisturePercentage())
                .location(request.getLocation())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .status(ListingStatus.AVAILABLE)
                .build();

        CropListing saved = cropListingRepository.save(listing);
        CropListingResponse response = toResponse(saved, null);
        webSocketService.publishCropListingEvent("CROP_LISTING_CREATED", response);
        return response;
    }

    public List<CropListingResponse> getAllListings() {
        return cropListingRepository.findByStatus(ListingStatus.AVAILABLE)
                .stream()
                .map(c -> toResponse(c, null))
                .collect(Collectors.toList());
    }

    public CropListingResponse getListingById(Long id) {
        CropListing listing = cropListingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Crop listing not found"));
        return toResponse(listing, null);
    }

    @Transactional
    public CropListingResponse updateListing(Long id, CropListingRequest request, Long userId) {
        CropListing listing = cropListingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Crop listing not found"));
        if (!listing.getFarmer().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only update your own crop listings");
        }

        CropCategory category = cropCategoryRepository.findById(request.getCropCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid crop category"));

        listing.setCropCategory(category);
        listing.setCropName(request.getCropName());
        listing.setCropVariety(request.getCropVariety());
        listing.setQuantityTons(request.getQuantityTons());
        listing.setPricePerTon(request.getPricePerTon());
        listing.setTotalAmount(request.getPricePerTon().multiply(BigDecimal.valueOf(request.getQuantityTons())));
        if (request.getHarvestDate() != null && !request.getHarvestDate().isBlank()) {
            listing.setHarvestDate(LocalDate.parse(request.getHarvestDate()));
        }
        listing.setCropQuality(request.getCropQuality());
        listing.setMoisturePercentage(request.getMoisturePercentage());
        listing.setLocation(request.getLocation());
        listing.setLatitude(request.getLatitude());
        listing.setLongitude(request.getLongitude());

        CropListing updated = cropListingRepository.save(listing);
        CropListingResponse response = toResponse(updated, null);
        webSocketService.publishCropListingEvent("CROP_LISTING_UPDATED", response);
        return response;
    }

    @Transactional
    public void deleteListing(Long id, Long userId) {
        CropListing listing = cropListingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Crop listing not found"));
        if (!listing.getFarmer().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only delete your own crop listings");
        }
        listing.setStatus(ListingStatus.REMOVED);
        cropListingRepository.save(listing);
        webSocketService.publishCropListingEvent("CROP_LISTING_REMOVED", toResponse(listing, null));
    }

    public List<CropListingResponse> getNearbyListings(double lat, double lng, double radiusKm) {
        return cropListingRepository.findNearbyListings(lat, lng, radiusKm)
                .stream()
                .map(c -> toResponse(c, GeoUtils.calculateDistance(lat, lng, c.getLatitude(), c.getLongitude())))
                .collect(Collectors.toList());
    }

    public List<CropListingResponse> searchListings(String cropName, String category, Double minPrice, Double maxPrice, Double minQuantity) {
        return cropListingRepository.findByStatus(ListingStatus.AVAILABLE)
                .stream()
                .filter(c -> cropName == null || cropName.isBlank() || c.getCropName().toLowerCase().contains(cropName.toLowerCase()))
                .filter(c -> category == null || category.isBlank() || c.getCropCategory().getName().equalsIgnoreCase(category))
                .filter(c -> minPrice == null || c.getPricePerTon().doubleValue() >= minPrice)
                .filter(c -> maxPrice == null || c.getPricePerTon().doubleValue() <= maxPrice)
                .filter(c -> minQuantity == null || c.getQuantityTons() >= minQuantity)
                .map(c -> toResponse(c, null))
                .collect(Collectors.toList());
    }

    public List<CropListingResponse> getMyListings(Long userId) {
        return cropListingRepository.findByFarmerId(userId)
                .stream()
                .filter(c -> c.getStatus() != ListingStatus.REMOVED)
                .map(c -> toResponse(c, null))
                .collect(Collectors.toList());
    }

    public CropListingResponse toResponse(CropListing c, Double distance) {
        return CropListingResponse.builder()
                .id(c.getId())
                .cropName(c.getCropName())
                .cropCategoryId(c.getCropCategory().getId())
                .cropCategoryName(c.getCropCategory().getName())
                .cropVariety(c.getCropVariety())
                .quantityTons(c.getQuantityTons())
                .pricePerTon(c.getPricePerTon())
                .harvestDate(c.getHarvestDate() != null ? c.getHarvestDate().toString() : null)
                .cropQuality(c.getCropQuality())
                .moisturePercentage(c.getMoisturePercentage())
                .location(c.getLocation())
                .latitude(c.getLatitude())
                .longitude(c.getLongitude())
                .status(c.getStatus().name())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .farmerId(c.getFarmer().getId())
                .farmerName(c.getFarmer().getFullName())
                .distance(distance)
                .build();
    }
}
