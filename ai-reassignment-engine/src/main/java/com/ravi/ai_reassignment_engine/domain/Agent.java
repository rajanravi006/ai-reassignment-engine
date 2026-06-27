package com.ravi.ai_reassignment_engine.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "agents")
@Getter
@Setter
@NoArgsConstructor
public class Agent {

    @Id
    @Column(nullable = false, updatable = false)
    private String id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AgentStatus status;

    @Column(nullable = false)
    private int currentOrderCount;

    // Sprint 2 placeholder — default capacity until zone/capacity sprint
    @Column(nullable = false)
    private int maxCapacity = 5;

    // Sprint 2 placeholder — zone-aware routing
    @Column
    private String currentZone;

    public Agent(String id, String name, AgentStatus status, int currentOrderCount) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.currentOrderCount = currentOrderCount;
        this.maxCapacity = 5;
    }
}
