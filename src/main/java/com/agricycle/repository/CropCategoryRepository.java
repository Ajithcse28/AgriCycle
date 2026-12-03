package com.agricycle.repository;

import com.agricycle.entity.CropCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CropCategoryRepository extends JpaRepository<CropCategory, Long> {
    Optional<CropCategory> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
