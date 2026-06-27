package com.ravi.ai_reassignment_engine.service;

import com.ravi.ai_reassignment_engine.domain.AgentStatus;
import com.ravi.ai_reassignment_engine.dto.request.UpdateAgentStatusRequest;
import com.ravi.ai_reassignment_engine.dto.response.AgentResponse;
import com.ravi.ai_reassignment_engine.event.AgentOfflineEvent;
import com.ravi.ai_reassignment_engine.exception.AgentNotFoundException;
import com.ravi.ai_reassignment_engine.repository.AgentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AgentService {

    private final AgentRepository agentRepository;
    private final ApplicationEventPublisher eventPublisher;

    public List<AgentResponse> findAll() {
        return agentRepository.findAll().stream()
                .map(AgentResponse::from)
                .toList();
    }

    @Transactional
    public AgentResponse updateStatus(String agentId, UpdateAgentStatusRequest request) {
        var agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new AgentNotFoundException(agentId));

        AgentStatus previous = agent.getStatus();
        agent.setStatus(request.status());
        agentRepository.save(agent);

        if (request.status() == AgentStatus.OFFLINE && previous != AgentStatus.OFFLINE) {
            log.info("Agent {} went OFFLINE (reason: {}). Publishing event.", agentId, request.reason());
            eventPublisher.publishEvent(new AgentOfflineEvent(this, agentId));
        }

        return AgentResponse.from(agent);
    }
}
