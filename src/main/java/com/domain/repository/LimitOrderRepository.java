package com.domain.repository;

import com.domain.model.entities.LimitOrder;
import com.domain.model.entities.User;
import com.domain.model.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LimitOrderRepository extends JpaRepository<LimitOrder, Long> {
    List<LimitOrder> findByUserOrderByCreatedAtDesc(User user);

    List<LimitOrder> findByStatus(OrderStatus status);
}
