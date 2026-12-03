package com.agricycle.service;

import com.agricycle.dto.MapMarkerDTO;
import com.agricycle.enums.ListingStatus;
import com.agricycle.repository.CropListingRepository;
import com.agricycle.repository.FarmerProfileRepository;
import com.agricycle.repository.IndustryProfileRepository;
import com.agricycle.repository.WasteListingRepository;
import com.agricycle.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MapService {

    private final FarmerProfileRepository farmerProfileRepository;
    private final IndustryProfileRepository industryProfileRepository;
    private final CropListingRepository cropListingRepository;
    private final WasteListingRepository wasteListingRepository;

    public List<MapMarkerDTO> getFarmerMarkers() {
        return farmerProfileRepository.findAll().stream()
                .filter(fp -> fp.getLatitude() != null && fp.getLongitude() != null)
                .map(fp -> MapMarkerDTO.builder()
                        .id(fp.getUser().getId())
                        .type("FARMER")
                        .name(fp.getFarmName())
                        .latitude(fp.getLatitude())
                        .longitude(fp.getLongitude())
                        .details(fp.getVillage() + ", " + fp.getDistrict() + " (" + fp.getFarmSizeAcres() + " acres)")
                        .build())
                .collect(Collectors.toList());
    }

    public List<MapMarkerDTO> getIndustryMarkers() {
        return industryProfileRepository.findAll().stream()
                .filter(ip -> ip.getLatitude() != null && ip.getLongitude() != null)
                .map(ip -> MapMarkerDTO.builder()
                        .id(ip.getUser().getId())
                        .type("INDUSTRY")
                        .name(ip.getIndustryName())
                        .latitude(ip.getLatitude())
                        .longitude(ip.getLongitude())
                        .details(ip.getIndustryType() + " - " + ip.getDistrict())
                        .build())
                .collect(Collectors.toList());
    }

    public List<MapMarkerDTO> getCropMarkers() {
        return cropListingRepository.findByStatus(ListingStatus.AVAILABLE).stream()
                .filter(c -> c.getLatitude() != null && c.getLongitude() != null)
                .map(c -> MapMarkerDTO.builder()
                        .id(c.getId())
                        .type("CROP")
                        .name(c.getCropName() + " (" + c.getCropCategory().getName() + ")")
                        .latitude(c.getLatitude())
                        .longitude(c.getLongitude())
                        .details("Seller: " + c.getFarmer().getFullName() + " | " + c.getLocation())
                        .quantityTons(c.getQuantityTons())
                        .pricePerTon(c.getPricePerTon())
                        .build())
                .collect(Collectors.toList());
    }

    public List<MapMarkerDTO> getWasteMarkers() {
        return wasteListingRepository.findByStatus(ListingStatus.AVAILABLE).stream()
                .filter(w -> w.getLatitude() != null && w.getLongitude() != null)
                .map(w -> MapMarkerDTO.builder()
                        .id(w.getId())
                        .type("WASTE")
                        .name(w.getWasteName() + " (" + w.getWasteCategory().getName() + ")")
                        .latitude(w.getLatitude())
                        .longitude(w.getLongitude())
                        .details("Seller: " + w.getIndustry().getFullName() + " | " + w.getLocation())
                        .quantityTons(w.getQuantityTons())
                        .pricePerTon(w.getPricePerTon())
                        .build())
                .collect(Collectors.toList());
    }

    public List<MapMarkerDTO> getNearbyMarkers(double lat, double lng, double radiusKm, String type) {
        List<MapMarkerDTO> all = new ArrayList<>();
        String filter = type != null ? type.toUpperCase() : "ALL";

        if (filter.equals("ALL") || filter.equals("FARMER")) {
            all.addAll(getFarmerMarkers());
        }
        if (filter.equals("ALL") || filter.equals("INDUSTRY")) {
            all.addAll(getIndustryMarkers());
        }
        if (filter.equals("ALL") || filter.equals("CROP")) {
            all.addAll(getCropMarkers());
        }
        if (filter.equals("ALL") || filter.equals("WASTE")) {
            all.addAll(getWasteMarkers());
        }

        return all.stream()
                .peek(m -> m.setDistance(GeoUtils.calculateDistance(lat, lng, m.getLatitude(), m.getLongitude())))
                .filter(m -> m.getDistance() <= radiusKm)
                .sorted((a, b) -> Double.compare(a.getDistance(), b.getDistance()))
                .collect(Collectors.toList());
    }
}
