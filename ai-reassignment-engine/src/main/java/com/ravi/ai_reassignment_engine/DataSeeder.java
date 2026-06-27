package com.ravi.ai_reassignment_engine;

import com.ravi.ai_reassignment_engine.domain.Agent;
import com.ravi.ai_reassignment_engine.domain.AgentStatus;
import com.ravi.ai_reassignment_engine.domain.Order;
import com.ravi.ai_reassignment_engine.repository.AgentRepository;
import com.ravi.ai_reassignment_engine.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final AgentRepository agentRepository;
    private final OrderRepository orderRepository;

    @Override
    public void run(String... args) {
        if (agentRepository.count() > 0) {
            log.info("Seed data already present, skipping.");
            return;
        }

        log.info("Seeding agents and orders...");

        Agent a1 = agentRepository.save(new Agent("AGT-001", "Priya Sharma",  AgentStatus.BUSY,      3));
        agentRepository.save(new Agent("AGT-002", "Rahul Verma",   AgentStatus.AVAILABLE, 0));
        Agent a3 = agentRepository.save(new Agent("AGT-003", "Ananya Iyer",   AgentStatus.BUSY,      2));
        agentRepository.save(new Agent("AGT-004", "Kiran Nair",    AgentStatus.AVAILABLE, 0));
        Agent a5 = agentRepository.save(new Agent("AGT-005", "Deepak Mehta",  AgentStatus.BUSY,      3));

        orderRepository.save(new Order("ORD-001", "Electronics – Koramangala to Indiranagar", a1));
        orderRepository.save(new Order("ORD-002", "Groceries – HSR Layout to BTM",            a1));
        orderRepository.save(new Order("ORD-003", "Pharma – Whitefield to Marathahalli",      a3));
        orderRepository.save(new Order("ORD-004", "Documents – MG Road to Jayanagar",         a5));
        orderRepository.save(new Order("ORD-005", "Food – Bellandur to Electronic City",      a5));
        orderRepository.save(new Order("ORD-006", "Apparel – Malleshwaram to Rajajinagar",    a5));
        orderRepository.save(new Order("ORD-007", "Books – Banashankari to JP Nagar",         a3));
        orderRepository.save(new Order("ORD-008", "Hardware – Peenya to Yeshwanthpur",        a1));

        log.info("Seeded 5 agents and 8 orders.");
    }
}
