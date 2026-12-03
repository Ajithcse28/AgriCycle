package com.agricycle.entity;

import com.agricycle.enums.ListingStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "waste_listings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WasteListing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "industry_id", nullable = false)
    private User industry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "waste_category_id", nullable = false)
    private WasteCategory wasteCategory;

    @Column(nullable = false)
    private String wasteName;

    private String wasteType;

    @Column(nullable = false)
    private Double quantityTons;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal pricePerTon;

    @Column(precision = 14, scale = 2)
    private BigDecimal totalAmount;

    private String wasteCondition;

    private Double moisturePercentage;

    private String location;

    private Double latitude;

    private Double longitude;

    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ListingStatus status = ListingStatus.AVAILABLE;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
