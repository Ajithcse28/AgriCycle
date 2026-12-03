package com.agricycle.controller;

import com.agricycle.dto.ApiResponse;
import com.agricycle.entity.CropCategory;
import com.agricycle.entity.WasteCategory;
import com.agricycle.repository.CropCategoryRepository;
import com.agricycle.repository.WasteCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CropCategoryRepository cropCategoryRepository;
    private final WasteCategoryRepository wasteCategoryRepository;

    @GetMapping("/crops")
    public ResponseEntity<ApiResponse<List<CropCategory>>> getCropCategories() {
        return ResponseEntity.ok(ApiResponse.success("Crop categories retrieved", cropCategoryRepository.findAll()));
    }

    @GetMapping("/waste")
    public ResponseEntity<ApiResponse<List<WasteCategory>>> getWasteCategories() {
        return ResponseEntity.ok(ApiResponse.success("Waste categories retrieved", wasteCategoryRepository.findAll()));
    }
}
