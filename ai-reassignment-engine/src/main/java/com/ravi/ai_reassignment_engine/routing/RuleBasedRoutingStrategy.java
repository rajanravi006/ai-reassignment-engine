package com.ravi.ai_reassignment_engine.routing;

import com.ravi.ai_reassignment_engine.domain.Agent;
import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.domain.TriggerReason;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component("rule")
public class RuleBasedRoutingStrategy implements RoutingStrategy {

    @Override
    public RoutingRecommendation recommend(Order order, List<Agent> eligibleAgents, TriggerReason triggerReason) {
        Agent agent = eligibleAgents.stream()
                .min(Comparator.comparingInt(Agent::getCurrentOrderCount))
                .orElseThrow(() -> new IllegalStateException("No eligible agents provided"));

        String reasoning = String.format(
                "Agent %s (%s) selected by rule-based strategy: fewest active orders (%d/%d).",
                agent.getId(), agent.getName(), agent.getCurrentOrderCount(), agent.getMaxCapacity()
        );

        return new RoutingRecommendation(agent, 1.0, reasoning);
    }
}
