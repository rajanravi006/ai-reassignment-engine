package com.ravi.ai_reassignment_engine.routing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ravi.ai_reassignment_engine.domain.Agent;
import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.domain.TriggerReason;
import com.ravi.ai_reassignment_engine.llm.LLMGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component("ai")
@RequiredArgsConstructor
@Slf4j
public class AiRoutingStrategy implements RoutingStrategy {

    private final LLMGateway llmGateway;
    private final RuleBasedRoutingStrategy fallback;
    private final ObjectMapper objectMapper;

    @Override
    public RoutingRecommendation recommend(Order order, List<Agent> eligibleAgents, TriggerReason triggerReason) {
        try {
            String prompt = buildPrompt(order, eligibleAgents, triggerReason);
            String rawResponse = llmGateway.callLLM(prompt);
            return parseAndValidate(rawResponse, eligibleAgents, order);
        } catch (Exception e) {
            log.warn("AI routing failed for order {} ({}). Falling back to rule-based. Reason: {}",
                    order.getId(), triggerReason, e.getMessage());
            return fallback.recommend(order, eligibleAgents, triggerReason);
        }
    }

    private String buildPrompt(Order order, List<Agent> eligibleAgents, TriggerReason triggerReason) {
        String agentList = eligibleAgents.stream()
                .map(a -> String.format("  - ID: %s, Name: %s, Active Orders: %d/%d",
                        a.getId(), a.getName(), a.getCurrentOrderCount(), a.getMaxCapacity()))
                .collect(Collectors.joining("\n"));

        if (triggerReason == TriggerReason.INITIAL) {
            return buildInitialPrompt(order, agentList);
        } else {
            return buildReplanPrompt(order, agentList);
        }
    }

    private String buildInitialPrompt(Order order, String agentList) {
        return """
                You are a delivery routing assistant for ZipRun.
                An order needs a delivery agent assigned.

                ORDER:
                  - ID: %s
                  - Description: %s
                  - Pickup Zone: %s
                  - Dropoff Zone: %s

                AVAILABLE AGENTS:
                %s

                Select the best agent. Consider workload balance and current capacity.

                Respond ONLY with valid JSON (no extra text, no markdown):
                {"agentId": "AGT-XXX", "confidence": 0.85, "reasoning": "your explanation here"}
                """.formatted(
                order.getId(),
                order.getDescription(),
                order.getPickupZone() != null ? order.getPickupZone() : "not specified",
                order.getDropoffZone() != null ? order.getDropoffZone() : "not specified",
                agentList
        );
    }

    private String buildReplanPrompt(Order order, String agentList) {
        String previousAgentId = order.getAssignedAgent() != null
                ? order.getAssignedAgent().getId() : "unknown";
        String previousAgentName = order.getAssignedAgent() != null
                ? order.getAssignedAgent().getName() : "unknown";

        return """
                You are a delivery routing assistant for ZipRun handling an EMERGENCY RE-ASSIGNMENT.

                SITUATION: A delivery agent has gone OFFLINE unexpectedly.
                The order below was previously assigned to them and is now stranded.
                This is a RECOVERY scenario — prioritize reliability and immediate availability.
                The offline agent is NOT in the available agents list.

                STRANDED ORDER:
                  - ID: %s
                  - Description: %s
                  - Previously Assigned To: %s (%s)
                  - Pickup Zone: %s
                  - Dropoff Zone: %s

                AVAILABLE AGENTS (offline agent excluded):
                %s

                Select the best available agent for this recovery assignment.

                Respond ONLY with valid JSON (no extra text, no markdown):
                {"agentId": "AGT-XXX", "confidence": 0.85, "reasoning": "your explanation here"}
                """.formatted(
                order.getId(),
                order.getDescription(),
                previousAgentId,
                previousAgentName,
                order.getPickupZone() != null ? order.getPickupZone() : "not specified",
                order.getDropoffZone() != null ? order.getDropoffZone() : "not specified",
                agentList
        );
    }

    private RoutingRecommendation parseAndValidate(String rawResponse, List<Agent> eligibleAgents, Order order) {
        // Strip markdown code fences if the model wraps output in ```json ... ```
        String cleaned = rawResponse.strip();
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("(?s)^```[a-z]*\\n?", "").replaceAll("```$", "").strip();
        }

        Map<?, ?> parsed;
        try {
            parsed = objectMapper.readValue(cleaned, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("AI response is not valid JSON: " + cleaned, e);
        }

        String agentId = (String) parsed.get("agentId");
        if (agentId == null || agentId.isBlank()) {
            throw new RuntimeException("AI response missing agentId");
        }

        // Validate the returned agentId exists in our eligible agent list
        Agent recommended = eligibleAgents.stream()
                .filter(a -> a.getId().equals(agentId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "AI hallucinated agentId '" + agentId + "' not in eligible list"));

        double confidence = parsed.containsKey("confidence")
                ? ((Number) parsed.get("confidence")).doubleValue() : 0.5;
        String reasoning = parsed.containsKey("reasoning")
                ? (String) parsed.get("reasoning") : "AI recommendation";

        log.info("AI recommended agent {} for order {} with confidence {}",
                agentId, order.getId(), confidence);

        return new RoutingRecommendation(recommended, confidence, reasoning);
    }
}
