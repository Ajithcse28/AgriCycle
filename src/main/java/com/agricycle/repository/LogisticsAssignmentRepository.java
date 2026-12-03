package com.agricycle.repository;

import com.agricycle.entity.LogisticsAssignment;
import com.agricycle.entity.Truck;
import com.agricycle.enums.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LogisticsAssignmentRepository extends JpaRepository<LogisticsAssignment, Long> {
    Optional<LogisticsAssignment> findByOrderId(Long orderId);
    boolean existsByOrderIdAndTruckLogisticsProfileUserId(Long orderId, Long userId);
    List<LogisticsAssignment> findByTruck(Truck truck);
    List<LogisticsAssignment> findByTruckId(Long truckId);
    List<LogisticsAssignment> findByTruckLogisticsProfileUserIdOrderByCreatedAtDesc(Long userId);
    List<LogisticsAssignment> findByStatus(DeliveryStatus status);
    List<LogisticsAssignment> findByAssignedById(Long assignedById);
    long countByStatus(DeliveryStatus status);
    long countByTruckLogisticsProfileUserId(Long userId);
    long countByTruckLogisticsProfileUserIdAndStatus(Long userId, DeliveryStatus status);
}
