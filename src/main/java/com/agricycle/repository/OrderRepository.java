package com.agricycle.repository;

import com.agricycle.entity.Order;
import com.agricycle.entity.User;
import com.agricycle.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByBuyerOrderByCreatedAtDesc(User buyer);
    List<Order> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<Order> findBySellerOrderByCreatedAtDesc(User seller);
    List<Order> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
    List<Order> findByBuyerIdOrSellerIdOrderByCreatedAtDesc(Long buyerId, Long sellerId);
    List<Order> findByStatus(OrderStatus status);
    long countByBuyerId(Long buyerId);
    long countBySellerId(Long sellerId);
    long countBySellerIdAndStatus(Long sellerId, OrderStatus status);
    long countByBuyerIdAndStatus(Long buyerId, OrderStatus status);
    long countByStatus(OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.buyer.id = :buyerId AND o.status <> 'CANCELLED'")
    BigDecimal sumTotalAmountByBuyerId(@Param("buyerId") Long buyerId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.seller.id = :sellerId AND o.status <> 'CANCELLED'")
    BigDecimal sumTotalAmountBySellerId(@Param("sellerId") Long sellerId);

    @Query("SELECT COALESCE(SUM(o.quantityTons), 0) FROM Order o WHERE o.seller.id = :sellerId AND o.status <> 'CANCELLED'")
    Double sumQuantityBySellerId(@Param("sellerId") Long sellerId);

    @Query("SELECT COALESCE(SUM(o.quantityTons), 0) FROM Order o WHERE o.buyer.id = :buyerId AND o.status <> 'CANCELLED'")
    Double sumQuantityByBuyerId(@Param("buyerId") Long buyerId);
}
