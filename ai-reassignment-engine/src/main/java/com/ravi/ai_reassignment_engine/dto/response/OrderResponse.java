package com.ravi.ai_reassignment_engine.dto.response;

import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.domain.OrderStatus;

import java.time.LocalDateTime;

public record OrderResponse(
        String id,
        String description,
        String assignedAgentId,
        String assignedAgentName,
        OrderStatus status,
        LocalDateTime createdAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getDescription(),
                order.getAssignedAgent() != null ? order.getAssignedAgent().getId() : null,
                order.getAssignedAgent() != null ? order.getAssignedAgent().getName() : null,
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
