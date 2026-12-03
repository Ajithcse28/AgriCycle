package com.agricycle.controller;

import com.agricycle.dto.ApiResponse;
import com.agricycle.dto.OrderResponse;
import com.agricycle.entity.Transaction;
import com.agricycle.entity.User;
import com.agricycle.repository.TransactionRepository;
import com.agricycle.repository.UserRepository;
import com.agricycle.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @GetMapping("/api/orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrders(Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Orders retrieved", orderService.getOrders(user.getId())));
    }

    @GetMapping("/api/orders/{id}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id, Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Order retrieved", orderService.getOrderById(id, user.getId())));
    }

    @PutMapping("/api/orders/{id}/confirm-delivery")
    public ResponseEntity<ApiResponse<OrderResponse>> confirmDelivery(@PathVariable Long id, Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Delivery confirmed and order completed",
                orderService.confirmDelivery(id, user.getId())));
    }

    @PutMapping("/api/orders/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable Long id, Authentication auth) {
        User user = getCurrentUser(auth);
        return ResponseEntity.ok(ApiResponse.success("Order cancelled", orderService.cancelOrder(id, user.getId())));
    }

    @GetMapping("/api/transactions")
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMyTransactions(Authentication auth) {
        User user = getCurrentUser(auth);
        List<Map<String, Object>> txns = transactionRepository
                .findByPayerIdOrPayeeIdOrderByCreatedAtDesc(user.getId(), user.getId())
                .stream()
                .map(this::toTxnMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved", txns));
    }

    private Map<String, Object> toTxnMap(Transaction t) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", t.getId());
        map.put("orderId", t.getOrder().getId());
        map.put("payerName", t.getPayer().getFullName());
        map.put("payeeName", t.getPayee().getFullName());
        map.put("amount", t.getAmount());
        map.put("transactionType", t.getTransactionType());
        map.put("transactionRef", t.getTransactionRef());
        map.put("status", t.getStatus());
        map.put("createdAt", t.getCreatedAt());
        return map;
    }

    private User getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
