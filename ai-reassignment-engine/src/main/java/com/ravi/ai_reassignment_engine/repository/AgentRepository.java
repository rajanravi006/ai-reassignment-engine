package com.ravi.ai_reassignment_engine.repository;

import com.ravi.ai_reassignment_engine.domain.Agent;
import com.ravi.ai_reassignment_engine.domain.AgentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AgentRepository extends JpaRepository<Agent, String> {

    List<Agent> findByStatus(AgentStatus status);

    List<Agent> findByStatusNot(AgentStatus status);
}
