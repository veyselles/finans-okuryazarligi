package com.domain.service;

import com.domain.model.dto.LimitOrder.LimitOrderRequest;
import com.domain.model.dto.LimitOrder.LimitOrderResponse;

import java.util.List;

public interface LimitOrderService {

    LimitOrderResponse createLimitOrder(LimitOrderRequest request);

    List<LimitOrderResponse> getUserOrders(Long userId);

    void cancelOrder(Long userId, Long orderId);

    void checkAndExecutePendingOrders();
}
