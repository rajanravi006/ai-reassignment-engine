package com.ravi.ai_reassignment_engine.dto.response;

import com.ravi.ai_reassignment_engine.domain.ReassignmentSuggestion;
import com.ravi.ai_reassignment_engine.domain.SuggestionStatus;
import com.ravi.ai_reassignment_engine.domain.TriggerReason;

import java.time.LocalDateTime;

public record SuggestionResponse(
        Long id,
        String orderId,
        String orderDescription,
        String recommendedAgentId,
        String recommendedAgentName,
        double confidence,
        String reasoning,
        SuggestionStatus status,
        TriggerReason triggerReason,
        LocalDateTime createdAt
) {
    public static SuggestionResponse from(ReassignmentSuggestion s) {
        return new SuggestionResponse(
                s.getId(),
                s.getOrder().getId(),
                s.getOrder().getDescription(),
                s.getRecommendedAgent() != null ? s.getRecommendedAgent().getId() : null,
                s.getRecommendedAgent() != null ? s.getRecommendedAgent().getName() : null,
                s.getConfidence(),
                s.getReasoning(),
                s.getStatus(),
                s.getTriggerReason(),
                s.getCreatedAt()
        );
    }
}
