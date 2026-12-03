package com.agricycle.service;

import com.agricycle.dto.PurchaseRequestDTO;
import com.agricycle.entity.*;
import com.agricycle.enums.*;
import com.agricycle.repository.*;
import com.agricycle.websocket.WebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseRequestService {

    private final PurchaseRequestRepository purchaseRequestRepository;
    private final CropListingRepository cropListingRepository;
    private final WasteListingRepository wasteListingRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final IndustryProfileRepository industryProfileRepository;
    private final NotificationService notificationService;
    private final WebSocketService webSocketService;
    private final CropService cropService;
    private final WasteService wasteService;

    @Transactional
    public Map<String, Object> createRequest(PurchaseRequestDTO dto, Long buyerId) {
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Buyer not found"));

        ListingType listingType;
        try {
            listingType = ListingType.valueOf(dto.getListingType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid listing type. Must be CROP or WASTE");
        }

        User seller;
        CropListing cropListing = null;
        WasteListing wasteListing = null;
        String itemName;

        if (listingType == ListingType.CROP) {
            if (dto.getCropListingId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cropListingId is required");
            }
            cropListing = cropListingRepository.findById(dto.getCropListingId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Crop listing not found"));
            if (cropListing.getStatus() != ListingStatus.AVAILABLE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Crop listing is not available");
            }
            if (dto.getRequestedQuantityTons() > cropListing.getQuantityTons()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested quantity exceeds available quantity");
            }
            seller = cropListing.getFarmer();
            itemName = cropListing.getCropName();
        } else {
            if (dto.getWasteListingId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "wasteListingId is required");
            }
            wasteListing = wasteListingRepository.findById(dto.getWasteListingId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Waste listing not found"));
            if (wasteListing.getStatus() != ListingStatus.AVAILABLE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Waste listing is not available");
            }
            if (dto.getRequestedQuantityTons() > wasteListing.getQuantityTons()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested quantity exceeds available quantity");
            }
            seller = wasteListing.getIndustry();
            itemName = wasteListing.getWasteName();
        }

        if (seller.getId().equals(buyerId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot send a purchase request for your own listing");
        }

        BigDecimal totalAmount = dto.getOfferedPricePerTon()
                .multiply(BigDecimal.valueOf(dto.getRequestedQuantityTons()));

        PurchaseRequest request = PurchaseRequest.builder()
                .buyer(buyer)
                .seller(seller)
                .listingType(listingType)
                .cropListing(cropListing)
                .wasteListing(wasteListing)
                .requestedQuantityTons(dto.getRequestedQuantityTons())
                .offeredPricePerTon(dto.getOfferedPricePerTon())
                .totalAmount(totalAmount)
                .status(PurchaseRequestStatus.PENDING)
                .message(dto.getMessage())
                .build();

        PurchaseRequest saved = purchaseRequestRepository.save(request);

        notificationService.createNotification(
                seller.getId(),
                "New Purchase Request",
                buyer.getFullName() + " requested " + dto.getRequestedQuantityTons() + " tons of " + itemName,
                NotificationType.PURCHASE_REQUEST,
                saved.getId(),
                "PURCHASE_REQUEST"
        );

        Map<String, Object> mapped = toMap(saved);
        webSocketService.publishPurchaseRequestEvent(seller.getId(), "PURCHASE_REQUEST_CREATED", mapped);
        return mapped;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getMyRequests(Long userId) {
        return purchaseRequestRepository.findByBuyerIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toMap)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getReceivedRequests(Long userId) {
        return purchaseRequestRepository.findBySellerIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toMap)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> acceptRequest(Long requestId, Long userId) {
        PurchaseRequest request = purchaseRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Purchase request not found"));

        if (!request.getSeller().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the seller can accept this request");
        }
        if (request.getStatus() != PurchaseRequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Purchase request is already " + request.getStatus());
        }

        String pickupLocation = null;
        Double pickupLat = null;
        Double pickupLng = null;
        String itemName;

        if (request.getListingType() == ListingType.CROP) {
            CropListing crop = request.getCropListing();
            if (crop.getQuantityTons() < request.getRequestedQuantityTons()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient crop quantity available");
            }
            double remaining = crop.getQuantityTons() - request.getRequestedQuantityTons();
            crop.setQuantityTons(remaining);
            if (remaining <= 0.001) {
                crop.setQuantityTons(0.0);
                crop.setStatus(ListingStatus.SOLD_OUT);
            }
            cropListingRepository.save(crop);
            webSocketService.publishCropListingEvent("CROP_LISTING_UPDATED", cropService.toResponse(crop, null));

            pickupLocation = crop.getLocation();
            pickupLat = crop.getLatitude();
            pickupLng = crop.getLongitude();
            itemName = crop.getCropName();
        } else {
            WasteListing waste = request.getWasteListing();
            if (waste.getQuantityTons() < request.getRequestedQuantityTons()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient waste quantity available");
            }
            double remaining = waste.getQuantityTons() - request.getRequestedQuantityTons();
            waste.setQuantityTons(remaining);
            if (remaining <= 0.001) {
                waste.setQuantityTons(0.0);
                waste.setStatus(ListingStatus.SOLD_OUT);
            }
            wasteListingRepository.save(waste);
            webSocketService.publishWasteListingEvent("WASTE_LISTING_UPDATED", wasteService.toResponse(waste, null));

            pickupLocation = waste.getLocation();
            pickupLat = waste.getLatitude();
            pickupLng = waste.getLongitude();
            itemName = waste.getWasteName();
        }

        request.setStatus(PurchaseRequestStatus.ACCEPTED);
        purchaseRequestRepository.save(request);

        String deliveryLocation = "Buyer Location";
        Double deliveryLat = null;
        Double deliveryLng = null;
        User buyer = request.getBuyer();
        if (buyer.getRole() == UserRole.INDUSTRY) {
            IndustryProfile ip = industryProfileRepository.findByUserId(buyer.getId()).orElse(null);
            if (ip != null) {
                deliveryLocation = ip.getAddress() + ", " + ip.getDistrict();
                deliveryLat = ip.getLatitude();
                deliveryLng = ip.getLongitude();
            }
        } else if (buyer.getRole() == UserRole.FARMER) {
            FarmerProfile fp = farmerProfileRepository.findByUserId(buyer.getId()).orElse(null);
            if (fp != null) {
                deliveryLocation = fp.getVillage() + ", " + fp.getDistrict();
                deliveryLat = fp.getLatitude();
                deliveryLng = fp.getLongitude();
            }
        }

        Order order = Order.builder()
                .purchaseRequest(request)
                .buyer(buyer)
                .seller(request.getSeller())
                .listingType(request.getListingType())
                .cropListing(request.getCropListing())
                .wasteListing(request.getWasteListing())
                .quantityTons(request.getRequestedQuantityTons())
                .pricePerTon(request.getOfferedPricePerTon())
                .totalAmount(request.getTotalAmount())
                .status(OrderStatus.CONFIRMED)
                .pickupLocation(pickupLocation)
                .pickupLatitude(pickupLat)
                .pickupLongitude(pickupLng)
                .deliveryLocation(deliveryLocation)
                .deliveryLatitude(deliveryLat)
                .deliveryLongitude(deliveryLng)
                .confirmedAt(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        OrderItem orderItem = OrderItem.builder()
                .order(savedOrder)
                .itemName(itemName)
                .quantityTons(request.getRequestedQuantityTons())
                .pricePerTon(request.getOfferedPricePerTon())
                .subtotal(request.getTotalAmount())
                .build();
        orderItemRepository.save(orderItem);

        notificationService.createNotification(
                buyer.getId(),
                "Purchase Request Accepted",
                "Your request for " + request.getRequestedQuantityTons() + " tons of " + itemName + " was accepted. Order #" + savedOrder.getId() + " confirmed.",
                NotificationType.REQUEST_ACCEPTED,
                savedOrder.getId(),
                "ORDER"
        );

        Map<String, Object> mapped = toMap(request);
        webSocketService.publishPurchaseRequestEvent(buyer.getId(), "PURCHASE_REQUEST_ACCEPTED", mapped);
        return mapped;
    }

    @Transactional
    public Map<String, Object> rejectRequest(Long requestId, Long userId) {
        PurchaseRequest request = purchaseRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Purchase request not found"));

        if (!request.getSeller().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the seller can reject this request");
        }
        if (request.getStatus() != PurchaseRequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Purchase request is already " + request.getStatus());
        }

        request.setStatus(PurchaseRequestStatus.REJECTED);
        purchaseRequestRepository.save(request);

        String itemName = request.getListingType() == ListingType.CROP
                ? request.getCropListing().getCropName()
                : request.getWasteListing().getWasteName();

        notificationService.createNotification(
                request.getBuyer().getId(),
                "Purchase Request Rejected",
                "Your request for " + request.getRequestedQuantityTons() + " tons of " + itemName + " was rejected.",
                NotificationType.REQUEST_REJECTED,
                request.getId(),
                "PURCHASE_REQUEST"
        );

        return toMap(request);
    }

    private Map<String, Object> toMap(PurchaseRequest pr) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", pr.getId());
        map.put("listingType", pr.getListingType().name());
        map.put("requestedQuantityTons", pr.getRequestedQuantityTons());
        map.put("offeredPricePerTon", pr.getOfferedPricePerTon());
        map.put("totalAmount", pr.getTotalAmount());
        map.put("status", pr.getStatus().name());
        map.put("message", pr.getMessage());
        map.put("createdAt", pr.getCreatedAt());
        map.put("buyerId", pr.getBuyer().getId());
        map.put("buyerName", pr.getBuyer().getFullName());
        map.put("sellerId", pr.getSeller().getId());
        map.put("sellerName", pr.getSeller().getFullName());
        if (pr.getCropListing() != null) {
            map.put("listingId", pr.getCropListing().getId());
            map.put("itemName", pr.getCropListing().getCropName());
            map.put("location", pr.getCropListing().getLocation());
        } else if (pr.getWasteListing() != null) {
            map.put("listingId", pr.getWasteListing().getId());
            map.put("itemName", pr.getWasteListing().getWasteName());
            map.put("location", pr.getWasteListing().getLocation());
        }
        return map;
    }
}
