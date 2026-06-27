package com.ravi.ai_reassignment_engine.dto.request;

import com.ravi.ai_reassignment_engine.domain.AgentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAgentStatusRequest(
        @NotNull AgentStatus status,
        String reason
) {}
