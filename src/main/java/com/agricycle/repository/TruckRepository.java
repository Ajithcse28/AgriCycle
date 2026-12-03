package com.agricycle.repository;

import com.agricycle.entity.LogisticsProfile;
import com.agricycle.entity.Truck;
import com.agricycle.enums.TruckAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TruckRepository extends JpaRepository<Truck, Long> {
    List<Truck> findByLogisticsProfile(LogisticsProfile logisticsProfile);
    List<Truck> findByLogisticsProfileId(Long logisticsProfileId);
    List<Truck> findByLogisticsProfileUserId(Long userId);
    List<Truck> findByAvailability(TruckAvailability availability);
    List<Truck> findByCapacityTonsGreaterThanEqualAndAvailability(Double capacityTons, TruckAvailability availability);
    boolean existsByRegistrationNumber(String registrationNumber);
    long countByAvailability(TruckAvailability availability);
    long countByLogisticsProfileUserId(Long userId);
    long countByLogisticsProfileUserIdAndAvailability(Long userId, TruckAvailability availability);
}
