package com.agricycle.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false)
    private String itemName;

    @Column(nullable = false)
    private Double quantityTons;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerTon;

    @Column(precision = 14, scale = 2)
    private BigDecimal subtotal;
}
