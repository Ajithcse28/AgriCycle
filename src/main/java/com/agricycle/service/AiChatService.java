package com.agricycle.service;

import com.agricycle.dto.AiChatResponse;
import com.agricycle.entity.*;
import com.agricycle.enums.ListingStatus;
import com.agricycle.enums.UserRole;
import com.agricycle.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AiChatService {

    private final AiChatHistoryRepository chatHistoryRepository;
    private final UserRepository userRepository;
    private final FarmerProfileRepository farmerProfileRepository;
    private final IndustryProfileRepository industryProfileRepository;
    private final CropListingRepository cropListingRepository;
    private final WasteListingRepository wasteListingRepository;
    private final ChatClient chatClient;

    public AiChatService(
            AiChatHistoryRepository chatHistoryRepository,
            UserRepository userRepository,
            FarmerProfileRepository farmerProfileRepository,
            IndustryProfileRepository industryProfileRepository,
            CropListingRepository cropListingRepository,
            WasteListingRepository wasteListingRepository,
            @Autowired(required = false) ChatModel chatModel) {
        this.chatHistoryRepository = chatHistoryRepository;
        this.userRepository = userRepository;
        this.farmerProfileRepository = farmerProfileRepository;
        this.industryProfileRepository = industryProfileRepository;
        this.cropListingRepository = cropListingRepository;
        this.wasteListingRepository = wasteListingRepository;
        this.chatClient = chatModel != null ? ChatClient.builder(chatModel).build() : null;
    }

    @Transactional
    public AiChatResponse chat(String message, String conversationId, Long userId) {
        if (conversationId == null || conversationId.isBlank()) {
            conversationId = UUID.randomUUID().toString();
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Save user message
        chatHistoryRepository.save(AiChatHistory.builder()
                .user(user)
                .conversationId(conversationId)
                .role("user")
                .content(message)
                .build());

        String locationContext = buildUserLocationContext(user);
        String historyContext = buildRecentHistory(conversationId);

        String systemPrompt = """
                You are AgriCycle AI, an intelligent agricultural trading assistant on the AgriCycle platform.
                You help farmers, industries, and logistics providers with:
                - Crop trading and agricultural waste trading
                - Finding nearby farmers or industries
                - Platform price comparisons using ONLY actual database records
                - Organic fertilizer and crop residue management advice
                - Order status and truck availability

                IMPORTANT RULES:
                1. NEVER invent or hallucinate farmers, industries, crop quantities, prices, orders, or locations.
                2. Always use the provided tools (searchAvailableCrops, searchAvailableWaste, searchNearbyFarmers, searchNearbyIndustries, getUserOrders, getOrderStatus, calculateDistance, getTruckAvailability) to retrieve real database records.
                3. If no matching records exist in the database, clearly state that no matching listings were found.
                4. Keep responses concise, helpful, and formatted clearly.

                Current User Context:
                User ID: %d | Name: %s | Role: %s
                %s

                Recent Conversation History:
                %s
                """.formatted(user.getId(), user.getFullName(), user.getRole().name(), locationContext, historyContext);

        String reply;
        if (chatClient == null) {
            reply = buildFallbackResponse(message, user);
        } else {
            try {
                reply = chatClient.prompt()
                        .system(systemPrompt)
                        .user(message)
                        .toolNames(
                                "searchAvailableCrops",
                                "searchAvailableWaste",
                                "searchNearbyFarmers",
                                "searchNearbyIndustries",
                                "getUserOrders",
                                "getOrderStatus",
                                "calculateDistance",
                                "getTruckAvailability"
                        )
                        .call()
                        .content();
                if (reply == null || reply.isBlank()) {
                    reply = buildFallbackResponse(message, user);
                }
            } catch (Exception ex) {
                log.warn("Gemini API call failed, using database-backed fallback: {}", ex.getMessage());
                reply = buildFallbackResponse(message, user);
            }
        }

        // Save assistant reply
        chatHistoryRepository.save(AiChatHistory.builder()
                .user(user)
                .conversationId(conversationId)
                .role("assistant")
                .content(reply)
                .build());

        return AiChatResponse.builder()
                .reply(reply)
                .conversationId(conversationId)
                .build();
    }

    private String buildUserLocationContext(User user) {
        if (user.getRole() == UserRole.FARMER) {
            return farmerProfileRepository.findByUserId(user.getId())
                    .map(fp -> String.format("Farm: %s | Location: %s, %s | Lat: %s, Lng: %s",
                            fp.getFarmName(), fp.getVillage(), fp.getDistrict(), fp.getLatitude(), fp.getLongitude()))
                    .orElse("Location not set");
        } else if (user.getRole() == UserRole.INDUSTRY) {
            return industryProfileRepository.findByUserId(user.getId())
                    .map(ip -> String.format("Industry: %s | Type: %s | District: %s | Lat: %s, Lng: %s",
                            ip.getIndustryName(), ip.getIndustryType(), ip.getDistrict(), ip.getLatitude(), ip.getLongitude()))
                    .orElse("Location not set");
        }
        return "Role: " + user.getRole().name();
    }

    private String buildRecentHistory(String conversationId) {
        List<AiChatHistory> history = chatHistoryRepository.findByConversationIdOrderByCreatedAtAsc(conversationId);
        int start = Math.max(0, history.size() - 6);
        return history.subList(start, history.size()).stream()
                .map(h -> h.getRole() + ": " + h.getContent())
                .collect(Collectors.joining("\n"));
    }

    private String buildFallbackResponse(String message, User user) {
        String lower = message.toLowerCase();
        StringBuilder sb = new StringBuilder();

        if (lower.contains("crop") || lower.contains("rice") || lower.contains("wheat") || lower.contains("sugarcane") || lower.contains("coconut") || lower.contains("groundnut") || lower.contains("maize")) {
            List<CropListing> crops = cropListingRepository.findByStatus(ListingStatus.AVAILABLE).stream()
                    .filter(c -> lower.contains("crop") || lower.contains(c.getCropName().toLowerCase()) || lower.contains(c.getCropCategory().getName().toLowerCase()))
                    .limit(5)
                    .toList();
            if (crops.isEmpty()) {
                sb.append("No matching crop listings were found in the database right now.");
            } else {
                sb.append("Here are the matching crop listings currently available on AgriCycle:\n");
                for (CropListing c : crops) {
                    sb.append(String.format("• %s (%s) — %.1f tons at ₹%s/ton in %s (Farmer: %s)\n",
                            c.getCropName(), c.getCropCategory().getName(), c.getQuantityTons(),
                            c.getPricePerTon(), c.getLocation(), c.getFarmer().getFullName()));
                }
            }
        } else if (lower.contains("waste") || lower.contains("husk") || lower.contains("bagasse") || lower.contains("straw") || lower.contains("shell") || lower.contains("compost") || lower.contains("fertilizer")) {
            List<WasteListing> wastes = wasteListingRepository.findByStatus(ListingStatus.AVAILABLE).stream()
                    .limit(5)
                    .toList();
            if (wastes.isEmpty()) {
                sb.append("No agricultural waste listings are currently available.");
            } else {
                sb.append("Here are available agricultural waste listings for composting/fertilizer:\n");
                for (WasteListing w : wastes) {
                    sb.append(String.format("• %s (%s) — %.1f tons at ₹%s/ton in %s (Industry: %s)\n",
                            w.getWasteName(), w.getWasteCategory().getName(), w.getQuantityTons(),
                            w.getPricePerTon(), w.getLocation(), w.getIndustry().getFullName()));
                }
            }
        } else if (lower.contains("industry") || lower.contains("industries") || lower.contains("buyer")) {
            List<IndustryProfile> industries = industryProfileRepository.findAll().stream().limit(5).toList();
            if (industries.isEmpty()) {
                sb.append("No registered industries found.");
            } else {
                sb.append("Registered industries on AgriCycle:\n");
                for (IndustryProfile ip : industries) {
                    sb.append(String.format("• %s (%s) — %s | Crops needed: %s\n",
                            ip.getIndustryName(), ip.getIndustryType(), ip.getDistrict(), ip.getRequiredCropCategories()));
                }
            }
        } else {
            sb.append("Hello ").append(user.getFullName()).append("! I'm AgriCycle AI. ")
              .append("Ask me about available crops (Rice, Wheat, Sugarcane, etc.), agricultural waste (Rice Husk, Bagasse, etc.), ")
              .append("nearby farmers/industries, or your order status. (Note: Set GEMINI_API_KEY for full conversational Gemini AI responses.)");
        }
        return sb.toString();
    }
}
