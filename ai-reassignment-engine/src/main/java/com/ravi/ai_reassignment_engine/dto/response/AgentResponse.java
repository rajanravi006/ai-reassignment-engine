package com.ravi.ai_reassignment_engine.dto.response;

import com.ravi.ai_reassignment_engine.domain.Agent;
import com.ravi.ai_reassignment_engine.domain.AgentStatus;

public record AgentResponse(
        String id,
        String name,
        AgentStatus status,
        int currentOrderCount,
        int maxCapacity,
        String currentZone
) {
    public static AgentResponse from(Agent agent) {
        return new AgentResponse(
                agent.getId(),
                agent.getName(),
                agent.getStatus(),
                agent.getCurrentOrderCount(),
                agent.getMaxCapacity(),
                agent.getCurrentZone()
        );
    }
}
