package com.agricycle.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "industry_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndustryProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false)
    private String industryName;

    private String ownerName;

    private String industryType;

    private String address;

    private String villageOrCity;

    private String district;

    private String state;

    private String postalCode;

    private Double latitude;

    private Double longitude;

    @Column(columnDefinition = "TEXT")
    private String requiredCropCategories;

    @Column(columnDefinition = "TEXT")
    private String wasteCategories;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
