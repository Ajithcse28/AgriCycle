package com.agricycle.ai;

import com.agricycle.entity.*;
import com.agricycle.enums.ListingStatus;
import com.agricycle.enums.TruckAvailability;
import com.agricycle.repository.*;
import com.agricycle.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class AgriCycleAiTools {

    private final CropListingRepository cropListingRepository;
    private final WasteListingRepository wasteListingRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final IndustryProfileRepository industryProfileRepository;
    private final OrderRepository orderRepository;
    private final TruckRepository truckRepository;

    public record SearchNameRequest(String query) {}
    public record NearbySearchParams(double lat, double lng, double radiusKm) {}
    public record UserIdRequest(Long userId) {}
    public record OrderIdRequest(Long orderId) {}
    public record DistanceRequest(double lat1, double lng1, double lat2, double lng2) {}
    public record EmptyRequest(String dummy) {}

    @Bean
    @Description("Search available agricultural crop listings in the database by crop name or keyword (e.g., Rice, Wheat, Sugarcane)")
    public Function<SearchNameRequest, String> searchAvailableCrops() {
        return req -> {
            String q = req.query() == null ? "" : req.query().toLowerCase();
            List<CropListing> list = cropListingRepository.findByStatus(ListingStatus.AVAILABLE).stream()
                    .filter(c -> q.isBlank()
                            || c.getCropName().toLowerCase().contains(q)
                            || c.getCropCategory().getName().toLowerCase().contains(q)
                            || (c.getLocation() != null && c.getLocation().toLowerCase().contains(q)))
                    .limit(15)
                    .toList();
            if (list.isEmpty()) {
                return "No available crop listings found matching '" + req.query() + "'.";
            }
            return list.stream()
                    .map(c -> String.format("ID:%d | %s (%s) | Qty: %.1f tons | Price: ₹%s/ton | Quality: %s | Location: %s | Farmer: %s",
                            c.getId(), c.getCropName(), c.getCropCategory().getName(),
                            c.getQuantityTons(), c.getPricePerTon(), c.getCropQuality(),
                            c.getLocation(), c.getFarmer().getFullName()))
                    .collect(Collectors.joining("\n"));
        };
    }

    @Bean
    @Description("Search available agricultural waste listings in the database by waste name or keyword (e.g., Rice Husk, Sugarcane Bagasse)")
    public Function<SearchNameRequest, String> searchAvailableWaste() {
        return req -> {
            String q = req.query() == null ? "" : req.query().toLowerCase();
            List<WasteListing> list = wasteListingRepository.findByStatus(ListingStatus.AVAILABLE).stream()
                    .filter(w -> q.isBlank()
                            || w.getWasteName().toLowerCase().contains(q)
                            || w.getWasteCategory().getName().toLowerCase().contains(q)
                            || (w.getLocation() != null && w.getLocation().toLowerCase().contains(q)))
                    .limit(15)
                    .toList();
            if (list.isEmpty()) {
                return "No available waste listings found matching '" + req.query() + "'.";
            }
            return list.stream()
                    .map(w -> String.format("ID:%d | %s (%s) | Qty: %.1f tons | Price: ₹%s/ton | Condition: %s | Location: %s | Industry: %s",
                            w.getId(), w.getWasteName(), w.getWasteCategory().getName(),
                            w.getQuantityTons(), w.getPricePerTon(), w.getWasteCondition(),
                            w.getLocation(), w.getIndustry().getFullName()))
                    .collect(Collectors.joining("\n"));
        };
    }

    @Bean
    @Description("Search nearby registered farmers within a radius in km from given latitude and longitude")
    public Function<NearbySearchParams, String> searchNearbyFarmers() {
        return req -> {
            double radius = req.radiusKm() > 0 ? req.radiusKm() : 50.0;
            List<String> results = farmerProfileRepository.findAll().stream()
                    .filter(fp -> fp.getLatitude() != null && fp.getLongitude() != null)
                    .map(fp -> {
                        double dist = GeoUtils.calculateDistance(req.lat(), req.lng(), fp.getLatitude(), fp.getLongitude());
                        return new Object[]{fp, dist};
                    })
                    .filter(arr -> (double) arr[1] <= radius)
                    .sorted((a, b) -> Double.compare((double) a[1], (double) b[1]))
                    .limit(10)
                    .map(arr -> {
                        FarmerProfile fp = (FarmerProfile) arr[0];
                        double dist = (double) arr[1];
                        return String.format("%s (%s, %s) | %.1f km away | Farm size: %.1f acres",
                                fp.getFarmName(), fp.getVillage(), fp.getDistrict(), dist,
                                fp.getFarmSizeAcres() != null ? fp.getFarmSizeAcres() : 0.0);
                    })
                    .toList();
            return results.isEmpty() ? "No farmers found within " + radius + " km." : String.join("\n", results);
        };
    }

    @Bean
    @Description("Search nearby registered agricultural industries within a radius in km from given latitude and longitude")
    public Function<NearbySearchParams, String> searchNearbyIndustries() {
        return req -> {
            double radius = req.radiusKm() > 0 ? req.radiusKm() : 50.0;
            List<String> results = industryProfileRepository.findAll().stream()
                    .filter(ip -> ip.getLatitude() != null && ip.getLongitude() != null)
                    .map(ip -> {
                        double dist = GeoUtils.calculateDistance(req.lat(), req.lng(), ip.getLatitude(), ip.getLongitude());
                        return new Object[]{ip, dist};
                    })
                    .filter(arr -> (double) arr[1] <= radius)
                    .sorted((a, b) -> Double.compare((double) a[1], (double) b[1]))
                    .limit(10)
                    .map(arr -> {
                        IndustryProfile ip = (IndustryProfile) arr[0];
                        double dist = (double) arr[1];
                        return String.format("%s (%s, %s) | %.1f km away | Required Crops: %s | Waste Offered: %s",
                                ip.getIndustryName(), ip.getIndustryType(), ip.getDistrict(), dist,
                                ip.getRequiredCropCategories(), ip.getWasteCategories());
                    })
                    .toList();
            return results.isEmpty() ? "No industries found within " + radius + " km." : String.join("\n", results);
        };
    }

    @Bean
    @Description("Get orders belonging to a specific user ID")
    public Function<UserIdRequest, String> getUserOrders() {
        return req -> {
            List<Order> orders = orderRepository.findByBuyerIdOrSellerIdOrderByCreatedAtDesc(req.userId(), req.userId());
            if (orders.isEmpty()) {
                return "No orders found for this user.";
            }
            return orders.stream().limit(10)
                    .map(o -> String.format("Order #%d | Type: %s | Qty: %.1f tons | Total: ₹%s | Status: %s",
                            o.getId(), o.getListingType(), o.getQuantityTons(), o.getTotalAmount(), o.getStatus()))
                    .collect(Collectors.joining("\n"));
        };
    }

    @Bean
    @Description("Get status of a specific order by order ID")
    public Function<OrderIdRequest, String> getOrderStatus() {
        return req -> orderRepository.findById(req.orderId())
                .map(o -> String.format("Order #%d | Status: %s | Qty: %.1f tons | Total: ₹%s | Pickup: %s | Delivery: %s",
                        o.getId(), o.getStatus(), o.getQuantityTons(), o.getTotalAmount(),
                        o.getPickupLocation(), o.getDeliveryLocation()))
                .orElse("Order #" + req.orderId() + " not found.");
    }

    @Bean
    @Description("Calculate Haversine distance in km between two latitude/longitude points")
    public Function<DistanceRequest, String> calculateDistance() {
        return req -> String.format("%.2f km", GeoUtils.calculateDistance(req.lat1(), req.lng1(), req.lat2(), req.lng2()));
    }

    @Bean
    @Description("Get list of currently available trucks and their capacities")
    public Function<EmptyRequest, String> getTruckAvailability() {
        return req -> {
            List<Truck> trucks = truckRepository.findByAvailability(TruckAvailability.AVAILABLE);
            if (trucks.isEmpty()) {
                return "No trucks currently available.";
            }
            return trucks.stream().limit(15)
                    .map(t -> String.format("Truck %s | Type: %s | Capacity: %.1f tons | Provider: %s",
                            t.getRegistrationNumber(), t.getTruckType(), t.getCapacityTons(),
                            t.getLogisticsProfile().getCompanyName()))
                    .collect(Collectors.joining("\n"));
        };
    }
}
