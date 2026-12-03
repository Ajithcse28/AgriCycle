package com.agricycle.websocket;

import com.agricycle.dto.CropListingResponse;
import com.agricycle.dto.NotificationDTO;
import com.agricycle.dto.OrderResponse;
import com.agricycle.dto.WasteListingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public void publishCropListingEvent(String eventType, CropListingResponse listing) {
        messagingTemplate.convertAndSend("/topic/crops", Map.of(
                "event", eventType,
                "data", listing
        ));
    }

    public void publishWasteListingEvent(String eventType, WasteListingResponse listing) {
        messagingTemplate.convertAndSend("/topic/waste", Map.of(
                "event", eventType,
                "data", listing
        ));
    }

    public void publishNotification(Long userId, NotificationDTO notification) {
        messagingTemplate.convertAndSend("/queue/notifications-" + userId, notification);
    }

    public void publishOrderUpdate(String eventType, OrderResponse order) {
        messagingTemplate.convertAndSend("/topic/orders", Map.of(
                "event", eventType,
                "data", order
        ));
    }

    public void publishPurchaseRequestEvent(Long userId, String eventType, Object payload) {
        messagingTemplate.convertAndSend("/queue/requests-" + userId, Map.of(
                "event", eventType,
                "data", payload
        ));
    }
}
