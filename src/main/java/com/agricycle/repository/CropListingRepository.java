package com.agricycle.repository;

import com.agricycle.entity.CropCategory;
import com.agricycle.entity.CropListing;
import com.agricycle.entity.User;
import com.agricycle.enums.ListingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CropListingRepository extends JpaRepository<CropListing, Long> {
    List<CropListing> findByFarmer(User farmer);
    List<CropListing> findByFarmerId(Long farmerId);
    List<CropListing> findByStatus(ListingStatus status);
    List<CropListing> findByCropCategory(CropCategory cropCategory);
    List<CropListing> findByCropCategoryAndStatus(CropCategory cropCategory, ListingStatus status);
    long countByFarmerId(Long farmerId);
    long countByFarmerIdAndStatus(Long farmerId, ListingStatus status);
    long countByStatus(ListingStatus status);

    @Query(value = "SELECT * FROM crop_listings WHERE status = 'AVAILABLE' AND latitude IS NOT NULL AND longitude IS NOT NULL " +
            "AND (6371 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(latitude)))))) <= :radius " +
            "ORDER BY (6371 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(latitude)))))) ASC",
            nativeQuery = true)
    List<CropListing> findNearbyListings(@Param("lat") double lat, @Param("lng") double lng, @Param("radius") double radius);
}
