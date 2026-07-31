package com.domain.controller;

import com.domain.model.dto.LimitOrder.LimitOrderRequest;
import com.domain.model.dto.LimitOrder.LimitOrderResponse;
import com.domain.service.LimitOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/limit-orders")
@RequiredArgsConstructor
public class LimitOrderController {

    private final LimitOrderService limitOrderService;

    // POST /api/limit-orders
    @PostMapping
    public ResponseEntity<LimitOrderResponse> createOrder(@RequestBody LimitOrderRequest request) {
        return ResponseEntity.ok(limitOrderService.createLimitOrder(request));
    }

    // GET /api/limit-orders?userId=
    @GetMapping
    public ResponseEntity<List<LimitOrderResponse>> getUserOrders(@RequestParam Long userId) {
        return ResponseEntity.ok(limitOrderService.getUserOrders(userId));
    }

    // DELETE /api/limit-orders/{id}?userId=
    @DeleteMapping("/{id}")
    public ResponseEntity<String> cancelOrder(@PathVariable Long id, @RequestParam Long userId) {
        limitOrderService.cancelOrder(userId, id);
        return ResponseEntity.ok("Limit order cancelled");
    }
}
