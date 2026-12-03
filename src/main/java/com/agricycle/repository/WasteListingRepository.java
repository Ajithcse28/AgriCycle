package com.agricycle.repository;

import com.agricycle.entity.User;
import com.agricycle.entity.WasteCategory;
import com.agricycle.entity.WasteListing;
import com.agricycle.enums.ListingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WasteListingRepository extends JpaRepository<WasteListing, Long> {
    List<WasteListing> findByIndustry(User industry);
    List<WasteListing> findByIndustryId(Long industryId);
    List<WasteListing> findByStatus(ListingStatus status);
    List<WasteListing> findByWasteCategory(WasteCategory wasteCategory);
    List<WasteListing> findByWasteCategoryAndStatus(WasteCategory wasteCategory, ListingStatus status);
    long countByIndustryId(Long industryId);
    long countByIndustryIdAndStatus(Long industryId, ListingStatus status);
    long countByStatus(ListingStatus status);

    @Query(value = "SELECT * FROM waste_listings WHERE status = 'AVAILABLE' AND latitude IS NOT NULL AND longitude IS NOT NULL " +
            "AND (6371 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(latitude)))))) <= :radius " +
            "ORDER BY (6371 * acos(LEAST(1.0, GREATEST(-1.0, cos(radians(:lat)) * cos(radians(latitude)) * cos(radians(longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(latitude)))))) ASC",
            nativeQuery = true)
    List<WasteListing> findNearbyListings(@Param("lat") double lat, @Param("lng") double lng, @Param("radius") double radius);
}
