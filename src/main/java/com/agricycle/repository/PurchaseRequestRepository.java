package com.agricycle.repository;

import com.agricycle.entity.PurchaseRequest;
import com.agricycle.entity.User;
import com.agricycle.enums.PurchaseRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {
    List<PurchaseRequest> findByBuyerOrderByCreatedAtDesc(User buyer);
    List<PurchaseRequest> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<PurchaseRequest> findBySellerOrderByCreatedAtDesc(User seller);
    List<PurchaseRequest> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
    List<PurchaseRequest> findByStatus(PurchaseRequestStatus status);
    List<PurchaseRequest> findByCropListingId(Long cropListingId);
    List<PurchaseRequest> findByWasteListingId(Long wasteListingId);
    long countBySellerIdAndStatus(Long sellerId, PurchaseRequestStatus status);
    long countByBuyerId(Long buyerId);
}
