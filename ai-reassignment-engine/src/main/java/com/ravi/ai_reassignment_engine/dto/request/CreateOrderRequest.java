package com.ravi.ai_reassignment_engine.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
        @NotBlank String orderId,
        @NotBlank String description,
        @NotBlank String agentId
) {}
