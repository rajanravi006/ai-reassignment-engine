package com.ravi.ai_reassignment_engine.service;

import com.ravi.ai_reassignment_engine.domain.AgentStatus;
import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.domain.OrderStatus;
import com.ravi.ai_reassignment_engine.dto.request.CreateOrderRequest;
import com.ravi.ai_reassignment_engine.dto.response.OrderResponse;
import com.ravi.ai_reassignment_engine.exception.AgentNotFoundException;
import com.ravi.ai_reassignment_engine.exception.OrderNotFoundException;
import com.ravi.ai_reassignment_engine.repository.AgentRepository;
import com.ravi.ai_reassignment_engine.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final AgentRepository agentRepository;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        var agent = agentRepository.findById(request.agentId())
                .orElseThrow(() -> new AgentNotFoundException(request.agentId()));

        if (agent.getStatus() == AgentStatus.OFFLINE) {
            throw new IllegalStateException("Cannot assign order to an OFFLINE agent: " + request.agentId());
        }

        if (orderRepository.existsById(request.orderId())) {
            throw new IllegalStateException("Order already exists: " + request.orderId());
        }

        var order = new Order(request.orderId(), request.description(), agent);
        orderRepository.save(order);

        agent.setCurrentOrderCount(agent.getCurrentOrderCount() + 1);
        if (agent.getStatus() == AgentStatus.AVAILABLE) {
            agent.setStatus(AgentStatus.BUSY);
        }
        agentRepository.save(agent);

        return OrderResponse.from(order);
    }

    public List<OrderResponse> findAll(OrderStatus status) {
        List<Order> orders = (status != null)
                ? orderRepository.findByStatus(status)
                : orderRepository.findAll();
        return orders.stream().map(OrderResponse::from).toList();
    }

    public Order findById(String orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }
}
