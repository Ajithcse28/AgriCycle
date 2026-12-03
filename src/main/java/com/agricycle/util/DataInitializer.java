package com.agricycle.util;

import com.agricycle.entity.*;
import com.agricycle.enums.DeliveryStatus;
import com.agricycle.enums.ListingType;
import com.agricycle.enums.ListingStatus;
import com.agricycle.enums.OrderStatus;
import com.agricycle.enums.PurchaseRequestStatus;
import com.agricycle.enums.TruckAvailability;
import com.agricycle.enums.UserRole;
import com.agricycle.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final IndustryProfileRepository industryProfileRepository;
    private final LogisticsProfileRepository logisticsProfileRepository;
    private final TruckRepository truckRepository;
    private final LogisticsAssignmentRepository logisticsAssignmentRepository;
    private final PurchaseRequestRepository purchaseRequestRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final TransactionRepository transactionRepository;
    private final CropCategoryRepository cropCategoryRepository;
    private final WasteCategoryRepository wasteCategoryRepository;
    private final CropListingRepository cropListingRepository;
    private final WasteListingRepository wasteListingRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            seedLogisticsDemoData();
            seedCompletedTransactionDemoData();
            log.info("Database already seeded, skipping DataInitializer.");
            return;
        }

        log.info("Seeding AgriCycle database with Tamil Nadu sample data...");

        // 1. Crop Categories (6)
        List<CropCategory> cropCategories = cropCategoryRepository.saveAll(List.of(
                CropCategory.builder().name("Rice").description("Paddy and milled rice varieties").build(),
                CropCategory.builder().name("Sugarcane").description("Fresh sugarcane stalks for sugar and jaggery").build(),
                CropCategory.builder().name("Wheat").description("High-protein wheat grains").build(),
                CropCategory.builder().name("Coconut").description("Mature coconuts and copra").build(),
                CropCategory.builder().name("Groundnut").description("Raw groundnut pods and kernels").build(),
                CropCategory.builder().name("Maize").description("Yellow and white maize corn").build()
        ));

        // 2. Waste Categories (6)
        List<WasteCategory> wasteCategories = wasteCategoryRepository.saveAll(List.of(
                WasteCategory.builder().name("Sugarcane Bagasse").description("Fibrous residue after sugarcane juice extraction").build(),
                WasteCategory.builder().name("Rice Husk").description("Outer protective covering of rice grains").build(),
                WasteCategory.builder().name("Wheat Straw").description("Dry stalks left after wheat harvest").build(),
                WasteCategory.builder().name("Coconut Husk").description("Coir and outer shell of coconut").build(),
                WasteCategory.builder().name("Groundnut Shells").description("Dry outer shells from groundnut processing").build(),
                WasteCategory.builder().name("Wheat Husk").description("Bran and chaff from wheat milling").build()
        ));

        // 3. Admin User
        userRepository.save(User.builder()
                .fullName("Admin User")
                .email("admin@agricycle.com")
                .phone("9000000000")
                .password(passwordEncoder.encode("admin123"))
                .role(UserRole.ADMIN)
                .enabled(true)
                .build());

        // 4. Farmers (10)
        Object[][] farmerData = {
                {"Ajith Kumar", "ajith@farm.com", "9800000001", "Ajith Farm", "Villupuram", "Villupuram", 11.9401, 79.4861, 12.5},
                {"Bala Murugan", "bala@farm.com", "9800000002", "Bala Farm", "Cuddalore", "Cuddalore", 11.7480, 79.7714, 15.0},
                {"Chandra Sekar", "chandra@farm.com", "9800000003", "Chandra Farm", "Thanjavur", "Thanjavur", 10.7870, 79.1378, 22.0},
                {"Durai Raj", "durai@farm.com", "9800000004", "Durai Farm", "Salem", "Salem", 11.6643, 78.1460, 10.0},
                {"Elango Vel", "elango@farm.com", "9800000005", "Elango Farm", "Coimbatore", "Coimbatore", 11.0168, 76.9558, 18.5},
                {"Fathima Banu", "fathima@farm.com", "9800000006", "Fathima Farm", "Tiruchirappalli", "Tiruchirappalli", 10.7905, 78.7047, 14.0},
                {"Gopal Krishnan", "gopal@farm.com", "9800000007", "Gopal Farm", "Madurai", "Madurai", 9.9252, 78.1198, 20.0},
                {"Hari Prasad", "hari@farm.com", "9800000008", "Hari Farm", "Erode", "Erode", 11.3410, 77.7172, 16.0},
                {"Indra Kumari", "indra@farm.com", "9800000009", "Indra Farm", "Dindigul", "Dindigul", 10.3624, 77.9695, 11.5},
                {"Jaya Lakshmi", "jaya@farm.com", "9800000010", "Jaya Farm", "Kanchipuram", "Kanchipuram", 12.8342, 79.7036, 13.0}
        };

        List<User> farmers = new ArrayList<>();
        List<FarmerProfile> farmerProfiles = new ArrayList<>();
        for (Object[] fd : farmerData) {
            User u = userRepository.save(User.builder()
                    .fullName((String) fd[0])
                    .email((String) fd[1])
                    .phone((String) fd[2])
                    .password(passwordEncoder.encode("farmer123"))
                    .role(UserRole.FARMER)
                    .enabled(true)
                    .build());
            farmers.add(u);
            farmerProfiles.add(farmerProfileRepository.save(FarmerProfile.builder()
                    .user(u)
                    .farmName((String) fd[3])
                    .village((String) fd[4])
                    .district((String) fd[5])
                    .state("Tamil Nadu")
                    .postalCode("605602")
                    .latitude((Double) fd[6])
                    .longitude((Double) fd[7])
                    .farmSizeAcres((Double) fd[8])
                    .build()));
        }

        // 5. Industries (5)
        Object[][] industryData = {
                {"Tamil Nadu Rice Mills", "Senthil Nathan", "ricemills@industry.com", "9700000001", "Rice Processing", "Villupuram", 11.9500, 79.5000, "Rice", "Rice Husk"},
                {"Cauvery Sugar Industries", "Karthik Raja", "sugar@industry.com", "9700000002", "Sugar Processing", "Thanjavur", 10.8000, 79.1500, "Sugarcane", "Sugarcane Bagasse"},
                {"Southern Wheat Processing", "Meenakshi Sundaram", "wheat@industry.com", "9700000003", "Wheat Processing", "Salem", 11.6700, 78.1500, "Wheat, Maize", "Wheat Straw, Wheat Husk"},
                {"Coimbatore Coconut Industries", "Prakash Vel", "coconut@industry.com", "9700000004", "Coconut Processing", "Coimbatore", 11.0200, 76.9600, "Coconut", "Coconut Husk"},
                {"Madurai Groundnut Oil Mills", "Anand Raj", "groundnut@industry.com", "9700000005", "Oil Processing", "Madurai", 9.9300, 78.1200, "Groundnut", "Groundnut Shells"}
        };

        List<User> industries = new ArrayList<>();
        List<IndustryProfile> industryProfiles = new ArrayList<>();
        for (Object[] idata : industryData) {
            User u = userRepository.save(User.builder()
                    .fullName((String) idata[0])
                    .email((String) idata[2])
                    .phone((String) idata[3])
                    .password(passwordEncoder.encode("industry123"))
                    .role(UserRole.INDUSTRY)
                    .enabled(true)
                    .build());
            industries.add(u);
            industryProfiles.add(industryProfileRepository.save(IndustryProfile.builder()
                    .user(u)
                    .industryName((String) idata[0])
                    .ownerName((String) idata[1])
                    .industryType((String) idata[4])
                    .address("Industrial Estate, " + idata[5])
                    .villageOrCity((String) idata[5])
                    .district((String) idata[5])
                    .state("Tamil Nadu")
                    .postalCode("600001")
                    .latitude((Double) idata[6])
                    .longitude((Double) idata[7])
                    .requiredCropCategories((String) idata[8])
                    .wasteCategories((String) idata[9])
                    .build()));
        }

        // 6. Logistics Providers (5) & 7. Trucks (10)
        Object[][] logisticsData = {
                {"Fast Agri Transport", "transport1@logistics.com", "9600000001", "Chennai", 13.0827, 80.2707, "TN01AB1234", "Heavy Truck", 25.0, "Ravi Kumar", "9876543210", "TN01CD5678", "Medium Truck", 15.0, "Suresh Kumar", "9876543211"},
                {"Green Cargo Services", "transport2@logistics.com", "9600000002", "Coimbatore", 11.0168, 76.9558, "TN38EF9012", "Heavy Truck", 30.0, "Murugan P", "9876543212", "TN38GH3456", "Light Truck", 10.0, "Senthil S", "9876543213"},
                {"Southern Logistics", "transport3@logistics.com", "9600000003", "Madurai", 9.9252, 78.1198, "TN58IJ7890", "Heavy Truck", 25.0, "Pandian R", "9876543214", "TN58KL2345", "Medium Truck", 15.0, "Mani K", "9876543215"},
                {"Tamil Express Carriers", "transport4@logistics.com", "9600000004", "Salem", 11.6643, 78.1460, "TN30MN6789", "Heavy Truck", 20.0, "Arjun V", "9876543216", "TN30OP1234", "Light Truck", 10.0, "Kumar S", "9876543217"},
                {"Delta Transport Co", "transport5@logistics.com", "9600000005", "Thanjavur", 10.7870, 79.1378, "TN45QR5678", "Heavy Truck", 25.0, "Babu T", "9876543218", "TN45ST9012", "Medium Truck", 15.0, "Velu M", "9876543219"}
        };

        for (Object[] ld : logisticsData) {
            User u = userRepository.save(User.builder()
                    .fullName((String) ld[0])
                    .email((String) ld[1])
                    .phone((String) ld[2])
                    .password(passwordEncoder.encode("logistics123"))
                    .role(UserRole.LOGISTICS)
                    .enabled(true)
                    .build());
            LogisticsProfile lp = logisticsProfileRepository.save(LogisticsProfile.builder()
                    .user(u)
                    .companyName((String) ld[0])
                    .address("Transport Nagar, " + ld[3])
                    .district((String) ld[3])
                    .state("Tamil Nadu")
                    .latitude((Double) ld[4])
                    .longitude((Double) ld[5])
                    .build());

            truckRepository.save(Truck.builder()
                    .logisticsProfile(lp)
                    .registrationNumber((String) ld[6])
                    .truckType((String) ld[7])
                    .capacityTons((Double) ld[8])
                    .driverName((String) ld[9])
                    .driverPhone((String) ld[10])
                    .availability(TruckAvailability.AVAILABLE)
                    .build());

            truckRepository.save(Truck.builder()
                    .logisticsProfile(lp)
                    .registrationNumber((String) ld[11])
                    .truckType((String) ld[12])
                    .capacityTons((Double) ld[13])
                    .driverName((String) ld[14])
                    .driverPhone((String) ld[15])
                    .availability(TruckAvailability.AVAILABLE)
                    .build());
        }

        // 8. Crop Listings (20)
        Object[][] cropSpecs = {
                {0, 0, "Rice", "Ponni Rice", 25.0, "22000", "Grade A", 12.0},
                {1, 0, "Rice", "Sona Masoori", 18.0, "21000", "Grade A", 11.5},
                {2, 0, "Rice", "ADT-45 Paddy", 30.0, "19500", "Grade B", 13.0},
                {3, 1, "Sugarcane", "CO-86032", 45.0, "3100", "Grade A", 65.0},
                {4, 1, "Sugarcane", "CO-0238", 35.0, "2900", "Grade A", 68.0},
                {5, 2, "Wheat", "Sharbati Wheat", 20.0, "25000", "Grade A", 11.0},
                {6, 2, "Wheat", "Lokwan Wheat", 15.0, "23500", "Grade B", 12.0},
                {7, 3, "Coconut", "Pollachi Tall", 22.0, "18000", "Grade A", 15.0},
                {8, 3, "Coconut", "West Coast Tall", 16.0, "17000", "Grade A", 16.0},
                {9, 4, "Groundnut", "TMV-7 Groundnut", 12.0, "50000", "Grade A", 8.5},
                {0, 4, "Groundnut", "VRI-2 Groundnut", 10.0, "48000", "Grade B", 9.0},
                {1, 5, "Maize", "Yellow Maize", 28.0, "16500", "Grade A", 13.5},
                {2, 5, "Maize", "Hybrid Maize", 24.0, "15500", "Grade B", 14.0},
                {3, 0, "Rice", "Basmati", 14.0, "24000", "Grade A", 11.0},
                {4, 1, "Sugarcane", "CO-99004", 50.0, "3200", "Grade A", 64.0},
                {5, 2, "Wheat", "Durum Wheat", 18.0, "26500", "Grade A", 10.5},
                {6, 3, "Coconut", "Copra Grade 1", 12.0, "19500", "Grade A", 7.0},
                {7, 4, "Groundnut", "Bold Kernels", 15.0, "52000", "Grade A", 8.0},
                {8, 5, "Maize", "White Maize", 20.0, "16000", "Grade A", 13.0},
                {9, 0, "Rice", "IR-20 Rice", 32.0, "20000", "Grade B", 12.5}
        };

        for (int i = 0; i < cropSpecs.length; i++) {
            Object[] cs = cropSpecs[i];
            int fIdx = (Integer) cs[0];
            int cIdx = (Integer) cs[1];
            User farmer = farmers.get(fIdx);
            FarmerProfile fp = farmerProfiles.get(fIdx);
            BigDecimal price = new BigDecimal((String) cs[5]);
            Double qty = (Double) cs[4];

            cropListingRepository.save(CropListing.builder()
                    .farmer(farmer)
                    .cropCategory(cropCategories.get(cIdx))
                    .cropName((String) cs[2])
                    .cropVariety((String) cs[3])
                    .quantityTons(qty)
                    .pricePerTon(price)
                    .totalAmount(price.multiply(BigDecimal.valueOf(qty)))
                    .harvestDate(LocalDate.now().minusDays(i + 1))
                    .cropQuality((String) cs[6])
                    .moisturePercentage((Double) cs[7])
                    .location(fp.getVillage() + ", Tamil Nadu")
                    .latitude(fp.getLatitude())
                    .longitude(fp.getLongitude())
                    .status(ListingStatus.AVAILABLE)
                    .build());
        }

        // 9. Waste Listings (20)
        Object[][] wasteSpecs = {
                {0, 1, "Rice Husk", "Raw Husk", 15.0, "1200", "Dry", 8.0},
                {1, 0, "Sugarcane Bagasse", "Pressed Bagasse", 40.0, "1500", "Dry", 12.0},
                {2, 2, "Wheat Straw", "Chopped Straw", 25.0, "1600", "Dry", 10.0},
                {3, 3, "Coconut Husk", "Coir Husk", 30.0, "2000", "Dry", 14.0},
                {4, 4, "Groundnut Shells", "Crushed Shells", 20.0, "1400", "Dry", 9.0},
                {2, 5, "Wheat Husk", "Fine Bran Husk", 18.0, "1300", "Dry", 10.0},
                {0, 1, "Rice Husk", "Parboiled Husk", 35.0, "1100", "Dry", 9.5},
                {1, 0, "Sugarcane Bagasse", "Baled Bagasse", 60.0, "1400", "Dry", 15.0},
                {3, 3, "Coconut Husk", "Whole Husk", 45.0, "1800", "Dry", 16.0},
                {4, 4, "Groundnut Shells", "Whole Shells", 22.0, "1250", "Dry", 8.5},
                {0, 1, "Rice Husk", "Compost Grade Husk", 50.0, "950", "Mixed", 12.0},
                {1, 0, "Sugarcane Bagasse", "Fresh Bagasse", 75.0, "1150", "Wet", 40.0},
                {2, 2, "Wheat Straw", "Baled Straw", 30.0, "1750", "Dry", 9.0},
                {2, 5, "Wheat Husk", "Coarse Husk", 25.0, "1100", "Dry", 11.0},
                {3, 3, "Coconut Husk", "Shredded Coir", 20.0, "2200", "Dry", 12.0},
                {4, 4, "Groundnut Shells", "Biofuel Grade", 35.0, "1500", "Dry", 7.5},
                {0, 1, "Rice Husk", "Ash-Free Husk", 28.0, "1350", "Dry", 8.0},
                {1, 0, "Sugarcane Bagasse", "Pellet-Ready", 45.0, "1700", "Dry", 10.0},
                {2, 2, "Wheat Straw", "Mulch Straw", 40.0, "1450", "Dry", 11.0},
                {3, 3, "Coconut Husk", "Organic Mulch", 32.0, "1900", "Dry", 13.0}
        };

        for (Object[] ws : wasteSpecs) {
            int iIdx = (Integer) ws[0];
            int wcIdx = (Integer) ws[1];
            User industry = industries.get(iIdx);
            IndustryProfile ip = industryProfiles.get(iIdx);
            BigDecimal price = new BigDecimal((String) ws[5]);
            Double qty = (Double) ws[4];

            wasteListingRepository.save(WasteListing.builder()
                    .industry(industry)
                    .wasteCategory(wasteCategories.get(wcIdx))
                    .wasteName((String) ws[2])
                    .wasteType((String) ws[3])
                    .quantityTons(qty)
                    .pricePerTon(price)
                    .totalAmount(price.multiply(BigDecimal.valueOf(qty)))
                    .wasteCondition((String) ws[6])
                    .moisturePercentage((Double) ws[7])
                    .location(ip.getDistrict() + ", Tamil Nadu")
                    .latitude(ip.getLatitude())
                    .longitude(ip.getLongitude())
                    .status(ListingStatus.AVAILABLE)
                    .build());
        }

        seedLogisticsDemoData();
        seedCompletedTransactionDemoData();
        log.info("AgriCycle database seeding complete!");
    }

    private void seedCompletedTransactionDemoData() {
        seedCompletedSampleTransaction("AGC-DEMO-2026-001",
                "ricemills@industry.com", "ajith@farm.com", ListingType.CROP);
        seedCompletedSampleTransaction("AGC-DEMO-2026-002",
                "sugar@industry.com", "bala@farm.com", ListingType.CROP);
        seedCompletedSampleTransaction("AGC-DEMO-2026-003",
                "ajith@farm.com", "ricemills@industry.com", ListingType.WASTE);
    }

    private void seedCompletedSampleTransaction(String transactionRef, String buyerEmail,
                                                String sellerEmail, ListingType listingType) {
        if (transactionRepository.findByTransactionRef(transactionRef).isPresent()) {
            return;
        }

        User buyer = userRepository.findByEmail(buyerEmail).orElse(null);
        User seller = userRepository.findByEmail(sellerEmail).orElse(null);
        if (buyer == null || seller == null) {
            log.info("Skipping sample transaction {} because a sample account is missing.", transactionRef);
            return;
        }

        CropListing cropListing = null;
        WasteListing wasteListing = null;
        String itemName;
        double availableQuantity;
        BigDecimal pricePerTon;
        String pickupLocation;
        Double pickupLatitude;
        Double pickupLongitude;

        if (listingType == ListingType.CROP) {
            cropListing = cropListingRepository.findByFarmerId(seller.getId()).stream()
                    .filter(listing -> listing.getStatus() == ListingStatus.AVAILABLE
                            && listing.getQuantityTons() >= 1.0)
                    .findFirst()
                    .orElse(null);
            if (cropListing == null) {
                log.info("Skipping sample transaction {} because no available crop listing was found.", transactionRef);
                return;
            }
            itemName = cropListing.getCropName();
            availableQuantity = cropListing.getQuantityTons();
            pricePerTon = cropListing.getPricePerTon();
            pickupLocation = cropListing.getLocation();
            pickupLatitude = cropListing.getLatitude();
            pickupLongitude = cropListing.getLongitude();
        } else {
            wasteListing = wasteListingRepository.findByIndustryId(seller.getId()).stream()
                    .filter(listing -> listing.getStatus() == ListingStatus.AVAILABLE
                            && listing.getQuantityTons() >= 1.0)
                    .findFirst()
                    .orElse(null);
            if (wasteListing == null) {
                log.info("Skipping sample transaction {} because no available waste listing was found.", transactionRef);
                return;
            }
            itemName = wasteListing.getWasteName();
            availableQuantity = wasteListing.getQuantityTons();
            pricePerTon = wasteListing.getPricePerTon();
            pickupLocation = wasteListing.getLocation();
            pickupLatitude = wasteListing.getLatitude();
            pickupLongitude = wasteListing.getLongitude();
        }

        double quantityTons = Math.min(2.0, availableQuantity);
        BigDecimal totalAmount = pricePerTon.multiply(BigDecimal.valueOf(quantityTons));
        PurchaseRequest request = purchaseRequestRepository.save(PurchaseRequest.builder()
                .buyer(buyer)
                .seller(seller)
                .listingType(listingType)
                .cropListing(cropListing)
                .wasteListing(wasteListing)
                .requestedQuantityTons(quantityTons)
                .offeredPricePerTon(pricePerTon)
                .totalAmount(totalAmount)
                .status(PurchaseRequestStatus.ACCEPTED)
                .message("Seeded sample completed transaction " + transactionRef)
                .build());

        String deliveryLocation = "Sample delivery destination";
        Double deliveryLatitude = null;
        Double deliveryLongitude = null;
        if (buyer.getRole() == UserRole.INDUSTRY) {
            IndustryProfile profile = industryProfileRepository.findByUserId(buyer.getId()).orElse(null);
            if (profile != null) {
                deliveryLocation = profile.getAddress() + ", " + profile.getDistrict();
                deliveryLatitude = profile.getLatitude();
                deliveryLongitude = profile.getLongitude();
            }
        } else if (buyer.getRole() == UserRole.FARMER) {
            FarmerProfile profile = farmerProfileRepository.findByUserId(buyer.getId()).orElse(null);
            if (profile != null) {
                deliveryLocation = profile.getVillage() + ", " + profile.getDistrict();
                deliveryLatitude = profile.getLatitude();
                deliveryLongitude = profile.getLongitude();
            }
        }

        LocalDateTime deliveredAt = LocalDateTime.now().minusDays(1);
        Order order = orderRepository.save(Order.builder()
                .purchaseRequest(request)
                .buyer(buyer)
                .seller(seller)
                .listingType(listingType)
                .cropListing(cropListing)
                .wasteListing(wasteListing)
                .quantityTons(quantityTons)
                .pricePerTon(pricePerTon)
                .totalAmount(totalAmount)
                .status(OrderStatus.COMPLETED)
                .pickupLocation(pickupLocation)
                .pickupLatitude(pickupLatitude)
                .pickupLongitude(pickupLongitude)
                .deliveryLocation(deliveryLocation)
                .deliveryLatitude(deliveryLatitude)
                .deliveryLongitude(deliveryLongitude)
                .confirmedAt(deliveredAt.minusDays(1))
                .deliveredAt(deliveredAt)
                .build());

        orderItemRepository.save(OrderItem.builder()
                .order(order)
                .itemName(itemName)
                .quantityTons(quantityTons)
                .pricePerTon(pricePerTon)
                .subtotal(totalAmount)
                .build());

        transactionRepository.save(Transaction.builder()
                .order(order)
                .payer(buyer)
                .payee(seller)
                .amount(totalAmount)
                .transactionType(listingType.name() + "_TRADE")
                .transactionRef(transactionRef)
                .status("COMPLETED")
                .build());

        double remainingQuantity = availableQuantity - quantityTons;
        if (cropListing != null) {
            cropListing.setQuantityTons(remainingQuantity);
            cropListing.setTotalAmount(pricePerTon.multiply(BigDecimal.valueOf(remainingQuantity)));
            if (remainingQuantity <= 0.001) {
                cropListing.setStatus(ListingStatus.SOLD_OUT);
            }
            cropListingRepository.save(cropListing);
        } else {
            wasteListing.setQuantityTons(remainingQuantity);
            wasteListing.setTotalAmount(pricePerTon.multiply(BigDecimal.valueOf(remainingQuantity)));
            if (remainingQuantity <= 0.001) {
                wasteListing.setStatus(ListingStatus.SOLD_OUT);
            }
            wasteListingRepository.save(wasteListing);
        }

        log.info("Created sample completed order #{} with transaction reference {}.",
                order.getId(), transactionRef);
    }

    private void seedLogisticsDemoData() {
        if (orderRepository.count() > 0 || logisticsAssignmentRepository.count() > 0) {
            return;
        }

        User logisticsUser = userRepository.findByEmail("transport1@logistics.com").orElse(null);
        User buyer = userRepository.findByEmail("ricemills@industry.com").orElse(null);
        User seller = userRepository.findByEmail("ajith@farm.com").orElse(null);
        if (logisticsUser == null || buyer == null || seller == null) {
            log.info("Skipping sample logistics delivery because the sample accounts are not present.");
            return;
        }

        List<Truck> trucks = truckRepository.findByLogisticsProfileUserId(logisticsUser.getId());
        CropListing listing = cropListingRepository.findByFarmerId(seller.getId()).stream()
                .filter(crop -> crop.getStatus() == ListingStatus.AVAILABLE && crop.getQuantityTons() >= 3.0)
                .findFirst()
                .orElse(null);
        IndustryProfile industry = industryProfileRepository.findByUserId(buyer.getId()).orElse(null);
        if (trucks.isEmpty() || listing == null || industry == null) {
            log.info("Skipping sample logistics delivery because required listings, trucks, or profiles are missing.");
            return;
        }

        Truck truck = trucks.get(0);
        double quantityTons = 3.0;
        BigDecimal pricePerTon = listing.getPricePerTon();
        BigDecimal totalAmount = pricePerTon.multiply(BigDecimal.valueOf(quantityTons));

        PurchaseRequest request = purchaseRequestRepository.save(PurchaseRequest.builder()
                .buyer(buyer)
                .seller(seller)
                .listingType(ListingType.CROP)
                .cropListing(listing)
                .requestedQuantityTons(quantityTons)
                .offeredPricePerTon(pricePerTon)
                .totalAmount(totalAmount)
                .status(PurchaseRequestStatus.ACCEPTED)
                .message("Sample delivery for logistics dashboard")
                .build());

        String destination = industry.getAddress() + ", " + industry.getDistrict();
        Order order = orderRepository.save(Order.builder()
                .purchaseRequest(request)
                .buyer(buyer)
                .seller(seller)
                .listingType(ListingType.CROP)
                .cropListing(listing)
                .quantityTons(quantityTons)
                .pricePerTon(pricePerTon)
                .totalAmount(totalAmount)
                .status(OrderStatus.IN_TRANSIT)
                .pickupLocation(listing.getLocation())
                .pickupLatitude(listing.getLatitude())
                .pickupLongitude(listing.getLongitude())
                .deliveryLocation(destination)
                .deliveryLatitude(industry.getLatitude())
                .deliveryLongitude(industry.getLongitude())
                .confirmedAt(LocalDateTime.now().minusHours(2))
                .build());

        orderItemRepository.save(OrderItem.builder()
                .order(order)
                .itemName(listing.getCropName())
                .quantityTons(quantityTons)
                .pricePerTon(pricePerTon)
                .subtotal(totalAmount)
                .build());

        logisticsAssignmentRepository.save(LogisticsAssignment.builder()
                .order(order)
                .truck(truck)
                .assignedBy(buyer)
                .status(DeliveryStatus.IN_TRANSIT)
                .pickupLocation(listing.getLocation())
                .pickupLatitude(listing.getLatitude())
                .pickupLongitude(listing.getLongitude())
                .destinationLocation(destination)
                .destinationLatitude(industry.getLatitude())
                .destinationLongitude(industry.getLongitude())
                .estimatedDeliveryDate(LocalDate.now().plusDays(1))
                .notes("Sample live delivery. Status changes are saved to this order.")
                .build());

        truck.setAvailability(TruckAvailability.ON_DUTY);
        truckRepository.save(truck);

        double remainingQuantity = listing.getQuantityTons() - quantityTons;
        listing.setQuantityTons(remainingQuantity);
        listing.setTotalAmount(listing.getPricePerTon().multiply(BigDecimal.valueOf(remainingQuantity)));
        if (remainingQuantity <= 0.001) {
            listing.setStatus(ListingStatus.SOLD_OUT);
        }
        cropListingRepository.save(listing);

        log.info("Created sample logistics delivery for order #{}.", order.getId());
    }
}
