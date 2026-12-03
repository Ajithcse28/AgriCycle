package com.agricycle.repository;

import com.agricycle.entity.WasteCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WasteCategoryRepository extends JpaRepository<WasteCategory, Long> {
    Optional<WasteCategory> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
}
