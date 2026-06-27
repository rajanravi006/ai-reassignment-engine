package com.ravi.ai_reassignment_engine.routing;

import com.ravi.ai_reassignment_engine.domain.Agent;

public record RoutingRecommendation(
        Agent recommendedAgent,
        double confidence,
        String reasoning
) {}
