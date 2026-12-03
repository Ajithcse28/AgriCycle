package com.agricycle.controller;

import com.agricycle.dto.ApiResponse;
import com.agricycle.dto.MapMarkerDTO;
import com.agricycle.service.MapService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/map")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;

    @GetMapping("/farmers")
    public ResponseEntity<ApiResponse<List<MapMarkerDTO>>> getFarmerMarkers() {
        return ResponseEntity.ok(ApiResponse.success("Farmer markers retrieved", mapService.getFarmerMarkers()));
    }

    @GetMapping("/industries")
    public ResponseEntity<ApiResponse<List<MapMarkerDTO>>> getIndustryMarkers() {
        return ResponseEntity.ok(ApiResponse.success("Industry markers retrieved", mapService.getIndustryMarkers()));
    }

    @GetMapping("/crops")
    public ResponseEntity<ApiResponse<List<MapMarkerDTO>>> getCropMarkers() {
        return ResponseEntity.ok(ApiResponse.success("Crop markers retrieved", mapService.getCropMarkers()));
    }

    @GetMapping("/waste")
    public ResponseEntity<ApiResponse<List<MapMarkerDTO>>> getWasteMarkers() {
        return ResponseEntity.ok(ApiResponse.success("Waste markers retrieved", mapService.getWasteMarkers()));
    }

    @GetMapping("/nearby")
    public ResponseEntity<ApiResponse<List<MapMarkerDTO>>> getNearbyMarkers(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "50") double radiusKm,
            @RequestParam(defaultValue = "ALL") String type) {
        return ResponseEntity.ok(ApiResponse.success("Nearby markers retrieved",
                mapService.getNearbyMarkers(lat, lng, radiusKm, type)));
    }
}
