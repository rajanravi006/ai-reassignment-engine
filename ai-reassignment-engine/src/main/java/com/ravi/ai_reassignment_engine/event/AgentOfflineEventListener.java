package com.ravi.ai_reassignment_engine.event;

import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.domain.OrderStatus;
import com.ravi.ai_reassignment_engine.domain.TriggerReason;
import com.ravi.ai_reassignment_engine.repository.OrderRepository;
import com.ravi.ai_reassignment_engine.service.SuggestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AgentOfflineEventListener {

    private final OrderRepository orderRepository;
    private final SuggestionService suggestionService;

    @Async
    @EventListener
    public void handle(AgentOfflineEvent event) {
        String agentId = event.getAgentId();
        log.info("Processing AgentOfflineEvent for agent {}", agentId);

        List<Order> affectedOrders = orderRepository
                .findByAssignedAgentIdAndStatus(agentId, OrderStatus.ASSIGNED);

        if (affectedOrders.isEmpty()) {
            log.info("No ASSIGNED orders found for offline agent {}", agentId);
            return;
        }

        log.info("Found {} affected order(s) for offline agent {}", affectedOrders.size(), agentId);

        for (Order order : affectedOrders) {
            try {
                suggestionService.generateAndSave(order, TriggerReason.AGENT_OFFLINE);
            } catch (Exception e) {
                log.error("Failed to generate suggestion for order {} after agent {} went offline: {}",
                        order.getId(), agentId, e.getMessage(), e);
            }
        }
    }
}
