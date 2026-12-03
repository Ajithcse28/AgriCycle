package com.agricycle.service;

import com.agricycle.dto.*;
import com.agricycle.entity.FarmerProfile;
import com.agricycle.entity.IndustryProfile;
import com.agricycle.entity.LogisticsProfile;
import com.agricycle.entity.User;
import com.agricycle.enums.UserRole;
import com.agricycle.repository.FarmerProfileRepository;
import com.agricycle.repository.IndustryProfileRepository;
import com.agricycle.repository.LogisticsProfileRepository;
import com.agricycle.repository.UserRepository;
import com.agricycle.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final IndustryProfileRepository industryProfileRepository;
    private final LogisticsProfileRepository logisticsProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse registerFarmer(RegisterFarmerRequest request) {
        validateUniqueEmailAndPhone(request.getEmail(), request.getPhone());

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.FARMER)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        FarmerProfile profile = FarmerProfile.builder()
                .user(user)
                .farmName(request.getFarmName())
                .village(request.getVillage())
                .district(request.getDistrict())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .farmSizeAcres(request.getFarmSizeAcres())
                .build();
        farmerProfileRepository.save(profile);

        String token = jwtTokenProvider.generateTokenForEmail(user.getEmail(), user.getRole().name());
        return AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .userId(user.getId())
                .build();
    }

    @Transactional
    public AuthResponse registerIndustry(RegisterIndustryRequest request) {
        validateUniqueEmailAndPhone(request.getEmail(), request.getPhone());

        User user = User.builder()
                .fullName(request.getOwnerName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.INDUSTRY)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        IndustryProfile profile = IndustryProfile.builder()
                .user(user)
                .industryName(request.getIndustryName())
                .ownerName(request.getOwnerName())
                .industryType(request.getIndustryType())
                .address(request.getAddress())
                .villageOrCity(request.getVillageOrCity())
                .district(request.getDistrict())
                .state(request.getState())
                .postalCode(request.getPostalCode())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .requiredCropCategories(request.getRequiredCropCategories())
                .wasteCategories(request.getWasteCategories())
                .build();
        industryProfileRepository.save(profile);

        String token = jwtTokenProvider.generateTokenForEmail(user.getEmail(), user.getRole().name());
        return AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .userId(user.getId())
                .build();
    }

    @Transactional
    public AuthResponse registerLogistics(RegisterLogisticsRequest request) {
        validateUniqueEmailAndPhone(request.getEmail(), request.getPhone());

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.LOGISTICS)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        LogisticsProfile profile = LogisticsProfile.builder()
                .user(user)
                .companyName(request.getCompanyName())
                .address(request.getAddress())
                .district(request.getDistrict())
                .state(request.getState())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();
        logisticsProfileRepository.save(profile);

        String token = jwtTokenProvider.generateTokenForEmail(user.getEmail(), user.getRole().name());
        return AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .userId(user.getId())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!user.getEnabled()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is blocked or disabled");
        }

        String token = jwtTokenProvider.generateToken(authentication);
        return AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .userId(user.getId())
                .build();
    }

    public UserProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        UserProfileResponse.UserProfileResponseBuilder builder = UserProfileResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt());

        if (user.getRole() == UserRole.FARMER) {
            farmerProfileRepository.findByUserId(userId).ifPresent(fp ->
                    builder.farmerProfile(UserProfileResponse.FarmerProfile.builder()
                            .farmName(fp.getFarmName())
                            .village(fp.getVillage())
                            .district(fp.getDistrict())
                            .state(fp.getState())
                            .postalCode(fp.getPostalCode())
                            .latitude(fp.getLatitude())
                            .longitude(fp.getLongitude())
                            .farmSizeAcres(fp.getFarmSizeAcres())
                            .build()));
        } else if (user.getRole() == UserRole.INDUSTRY) {
            industryProfileRepository.findByUserId(userId).ifPresent(ip ->
                    builder.industryProfile(UserProfileResponse.IndustryProfile.builder()
                            .industryName(ip.getIndustryName())
                            .ownerName(ip.getOwnerName())
                            .industryType(ip.getIndustryType())
                            .address(ip.getAddress())
                            .villageOrCity(ip.getVillageOrCity())
                            .district(ip.getDistrict())
                            .state(ip.getState())
                            .postalCode(ip.getPostalCode())
                            .latitude(ip.getLatitude())
                            .longitude(ip.getLongitude())
                            .requiredCropCategories(ip.getRequiredCropCategories())
                            .wasteCategories(ip.getWasteCategories())
                            .build()));
        } else if (user.getRole() == UserRole.LOGISTICS) {
            logisticsProfileRepository.findByUserId(userId).ifPresent(lp ->
                    builder.logisticsProfile(UserProfileResponse.LogisticsProfile.builder()
                            .companyName(lp.getCompanyName())
                            .address(lp.getAddress())
                            .district(lp.getDistrict())
                            .state(lp.getState())
                            .latitude(lp.getLatitude())
                            .longitude(lp.getLongitude())
                            .build()));
        }

        return builder.build();
    }

    @Transactional
    public UserProfileResponse updateFarmerProfile(Long userId, UserProfileResponse.FarmerProfile req) {
        FarmerProfile fp = farmerProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Farmer profile not found"));
        if (req.getFarmName() != null) fp.setFarmName(req.getFarmName());
        if (req.getVillage() != null) fp.setVillage(req.getVillage());
        if (req.getDistrict() != null) fp.setDistrict(req.getDistrict());
        if (req.getState() != null) fp.setState(req.getState());
        if (req.getPostalCode() != null) fp.setPostalCode(req.getPostalCode());
        if (req.getLatitude() != null) fp.setLatitude(req.getLatitude());
        if (req.getLongitude() != null) fp.setLongitude(req.getLongitude());
        if (req.getFarmSizeAcres() != null) fp.setFarmSizeAcres(req.getFarmSizeAcres());
        farmerProfileRepository.save(fp);
        return getProfile(userId);
    }

    @Transactional
    public UserProfileResponse updateIndustryProfile(Long userId, UserProfileResponse.IndustryProfile req) {
        IndustryProfile ip = industryProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Industry profile not found"));
        if (req.getIndustryName() != null) ip.setIndustryName(req.getIndustryName());
        if (req.getOwnerName() != null) ip.setOwnerName(req.getOwnerName());
        if (req.getIndustryType() != null) ip.setIndustryType(req.getIndustryType());
        if (req.getAddress() != null) ip.setAddress(req.getAddress());
        if (req.getVillageOrCity() != null) ip.setVillageOrCity(req.getVillageOrCity());
        if (req.getDistrict() != null) ip.setDistrict(req.getDistrict());
        if (req.getState() != null) ip.setState(req.getState());
        if (req.getPostalCode() != null) ip.setPostalCode(req.getPostalCode());
        if (req.getLatitude() != null) ip.setLatitude(req.getLatitude());
        if (req.getLongitude() != null) ip.setLongitude(req.getLongitude());
        if (req.getRequiredCropCategories() != null) ip.setRequiredCropCategories(req.getRequiredCropCategories());
        if (req.getWasteCategories() != null) ip.setWasteCategories(req.getWasteCategories());
        industryProfileRepository.save(ip);
        return getProfile(userId);
    }

    private void validateUniqueEmailAndPhone(String email, String phone) {
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        if (userRepository.existsByPhone(phone)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already registered");
        }
    }
}
