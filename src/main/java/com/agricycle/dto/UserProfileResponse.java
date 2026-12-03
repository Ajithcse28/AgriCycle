package com.agricycle.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String role;
    private LocalDateTime createdAt;

    // Farmer profile details (populated if role == FARMER)
    private FarmerProfile farmerProfile;

    // Industry profile details (populated if role == INDUSTRY)
    private IndustryProfile industryProfile;

    // Logistics profile details (populated if role == LOGISTICS)
    private LogisticsProfile logisticsProfile;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FarmerProfile {
        private String farmName;
        private String village;
        private String district;
        private String state;
        private String postalCode;
        private Double latitude;
        private Double longitude;
        private Double farmSizeAcres;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IndustryProfile {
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
        private String requiredCropCategories;
        private String wasteCategories;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LogisticsProfile {
        private String companyName;
        private String address;
        private String district;
        private String state;
        private Double latitude;
        private Double longitude;
    }
}
