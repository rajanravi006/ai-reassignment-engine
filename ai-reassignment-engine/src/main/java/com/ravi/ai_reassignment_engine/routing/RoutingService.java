package com.ravi.ai_reassignment_engine.routing;

import com.ravi.ai_reassignment_engine.domain.Agent;
import com.ravi.ai_reassignment_engine.domain.AgentStatus;
import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.domain.TriggerReason;
import com.ravi.ai_reassignment_engine.repository.AgentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoutingService {

    private final AgentRepository agentRepository;
    private final Map<String, RoutingStrategy> strategies;

    @Value("${routing.strategy}")
    private String activeStrategy;

    public RoutingRecommendation recommend(Order order, TriggerReason triggerReason) {
        // AVAILABLE and BUSY agents are both eligible — BUSY just means they have orders,
        // not that they're full. Only OFFLINE agents are excluded.
        List<Agent> eligible = agentRepository.findByStatusNot(AgentStatus.OFFLINE).stream()
                .filter(a -> a.getCurrentOrderCount() < a.getMaxCapacity())
                .toList();

        if (eligible.isEmpty()) {
            log.warn("No eligible agents found for order {}", order.getId());
            return new RoutingRecommendation(null, 0.0,
                    "No eligible delivery agent available. All agents are offline or at full capacity.");
        }

        RoutingStrategy strategy = strategies.get(activeStrategy.toLowerCase());
        if (strategy == null) {
            log.error("Unknown routing strategy '{}', falling back to rule-based.", activeStrategy);
            strategy = strategies.get("rule");
        }

        log.info("Routing order {} using strategy '{}' (trigger: {})",
                order.getId(), activeStrategy, triggerReason);
        return strategy.recommend(order, eligible, triggerReason);
    }
}
