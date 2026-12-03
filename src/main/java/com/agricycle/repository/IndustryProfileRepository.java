package com.agricycle.repository;

import com.agricycle.entity.IndustryProfile;
import com.agricycle.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IndustryProfileRepository extends JpaRepository<IndustryProfile, Long> {
    Optional<IndustryProfile> findByUser(User user);
    Optional<IndustryProfile> findByUserId(Long userId);
}
