package com.ravi.ai_reassignment_engine.service;

import com.ravi.ai_reassignment_engine.domain.*;
import com.ravi.ai_reassignment_engine.dto.response.SuggestionResponse;
import com.ravi.ai_reassignment_engine.exception.SuggestionNotFoundException;
import com.ravi.ai_reassignment_engine.repository.AgentRepository;
import com.ravi.ai_reassignment_engine.repository.OrderRepository;
import com.ravi.ai_reassignment_engine.repository.SuggestionRepository;
import com.ravi.ai_reassignment_engine.routing.RoutingRecommendation;
import com.ravi.ai_reassignment_engine.routing.RoutingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SuggestionService {

    private final SuggestionRepository suggestionRepository;
    private final OrderRepository orderRepository;
    private final AgentRepository agentRepository;
    private final RoutingService routingService;

    @Transactional
    public SuggestionResponse generateAndSave(Order order, TriggerReason triggerReason) {
        // Idempotency guard: skip if a PENDING AGENT_OFFLINE suggestion already exists for this order
        if (triggerReason == TriggerReason.AGENT_OFFLINE &&
                suggestionRepository.existsByOrderIdAndTriggerReasonAndStatus(
                        order.getId(), TriggerReason.AGENT_OFFLINE, SuggestionStatus.PENDING)) {
            log.info("Skipping duplicate AGENT_OFFLINE suggestion for order {}", order.getId());
            return suggestionRepository
                    .findByStatus(SuggestionStatus.PENDING).stream()
                    .filter(s -> s.getOrder().getId().equals(order.getId()))
                    .findFirst()
                    .map(SuggestionResponse::from)
                    .orElseThrow();
        }

        RoutingRecommendation recommendation = routingService.recommend(order, triggerReason);

        var suggestion = new ReassignmentSuggestion(
                order,
                recommendation.recommendedAgent(),
                recommendation.confidence(),
                recommendation.reasoning(),
                triggerReason
        );
        suggestionRepository.save(suggestion);

        order.setStatus(OrderStatus.REASSIGNMENT_PENDING);
        orderRepository.save(order);

        log.info("Created suggestion {} for order {} (trigger: {}, agent: {})",
                suggestion.getId(), order.getId(), triggerReason,
                recommendation.recommendedAgent() != null ? recommendation.recommendedAgent().getId() : "NONE");

        return SuggestionResponse.from(suggestion);
    }

    @Transactional
    public SuggestionResponse acceptSuggestion(Long suggestionId) {
        var suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new SuggestionNotFoundException(suggestionId));

        if (suggestion.getStatus() != SuggestionStatus.PENDING) {
            throw new IllegalStateException("Suggestion " + suggestionId + " is not PENDING");
        }
        if (suggestion.getRecommendedAgent() == null) {
            throw new IllegalStateException("Cannot accept a suggestion with no recommended agent");
        }

        var order = suggestion.getOrder();
        var newAgent = suggestion.getRecommendedAgent();
        var previousAgent = order.getAssignedAgent();

        // Decrement previous agent workload
        if (previousAgent != null) {
            previousAgent.setCurrentOrderCount(
                    Math.max(0, previousAgent.getCurrentOrderCount() - 1));
            if (previousAgent.getCurrentOrderCount() == 0
                    && previousAgent.getStatus() == AgentStatus.BUSY) {
                previousAgent.setStatus(AgentStatus.AVAILABLE);
            }
            agentRepository.save(previousAgent);
        }

        // Assign and increment new agent workload
        newAgent.setCurrentOrderCount(newAgent.getCurrentOrderCount() + 1);
        if (newAgent.getStatus() == AgentStatus.AVAILABLE) {
            newAgent.setStatus(AgentStatus.BUSY);
        }
        agentRepository.save(newAgent);

        order.setAssignedAgent(newAgent);
        order.setStatus(OrderStatus.REASSIGNED);
        orderRepository.save(order);

        suggestion.setStatus(SuggestionStatus.ACCEPTED);
        suggestionRepository.save(suggestion);

        log.info("Suggestion {} accepted: order {} reassigned to agent {}",
                suggestionId, order.getId(), newAgent.getId());

        return SuggestionResponse.from(suggestion);
    }

    @Transactional
    public SuggestionResponse rejectSuggestion(Long suggestionId) {
        var suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new SuggestionNotFoundException(suggestionId));

        if (suggestion.getStatus() != SuggestionStatus.PENDING) {
            throw new IllegalStateException("Suggestion " + suggestionId + " is not PENDING");
        }

        suggestion.setStatus(SuggestionStatus.REJECTED);
        suggestionRepository.save(suggestion);

        log.info("Suggestion {} rejected. Order {} remains REASSIGNMENT_PENDING.",
                suggestionId, suggestion.getOrder().getId());

        return SuggestionResponse.from(suggestion);
    }

    public List<SuggestionResponse> findAll(SuggestionStatus status) {
        List<ReassignmentSuggestion> suggestions = (status != null)
                ? suggestionRepository.findByStatus(status)
                : suggestionRepository.findAll();
        return suggestions.stream().map(SuggestionResponse::from).toList();
    }
}
