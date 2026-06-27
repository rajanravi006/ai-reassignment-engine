package com.ravi.ai_reassignment_engine.routing;

import com.ravi.ai_reassignment_engine.domain.Agent;
import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.domain.TriggerReason;

import java.util.List;

public interface RoutingStrategy {
    RoutingRecommendation recommend(Order order, List<Agent> eligibleAgents, TriggerReason triggerReason);
}
