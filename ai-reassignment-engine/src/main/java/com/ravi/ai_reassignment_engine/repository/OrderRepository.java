package com.ravi.ai_reassignment_engine.repository;

import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByAssignedAgentIdAndStatus(String agentId, OrderStatus status);
}
