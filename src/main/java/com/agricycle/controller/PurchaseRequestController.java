package com.agricycle.controller;

import com.agricycle.dto.ApiResponse;
import com.agricycle.dto.PurchaseRequestDTO;
import com.agricycle.entity.User;
import com.agricycle.repository.UserRepository;
import com.agricycle.service.PurchaseRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase-requests")
@RequiredArgsConstructor
public class PurchaseRequestController {

    private final PurchaseRequestService purchaseRequestService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> createRequest(
            @Valid @RequestBody PurchaseRequestDTO request,
            Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Purchase request submitted",
                purchaseRequestService.createRequest(request, user.getId())));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyRequests(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Sent purchase requests retrieved",
                purchaseRequestService.getMyRequests(user.getId())));
    }

    @GetMapping("/received")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getReceivedRequests(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Received purchase requests retrieved",
                purchaseRequestService.getReceivedRequests(user.getId())));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<ApiResponse<Map<String, Object>>> acceptRequest(@PathVariable Long id, Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Purchase request accepted and order created",
                purchaseRequestService.acceptRequest(id, user.getId())));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Map<String, Object>>> rejectRequest(@PathVariable Long id, Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Purchase request rejected",
                purchaseRequestService.rejectRequest(id, user.getId())));
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
