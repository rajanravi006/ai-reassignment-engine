package com.ravi.ai_reassignment_engine.repository;

import com.ravi.ai_reassignment_engine.domain.ReassignmentSuggestion;
import com.ravi.ai_reassignment_engine.domain.SuggestionStatus;
import com.ravi.ai_reassignment_engine.domain.TriggerReason;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SuggestionRepository extends JpaRepository<ReassignmentSuggestion, Long> {

    List<ReassignmentSuggestion> findByStatus(SuggestionStatus status);

    // Idempotency guard: skip creating if a PENDING AGENT_OFFLINE suggestion already exists for this order
    boolean existsByOrderIdAndTriggerReasonAndStatus(String orderId, TriggerReason triggerReason,
                                                      SuggestionStatus status);
}
