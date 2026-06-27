package com.ravi.ai_reassignment_engine.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order {

    @Id
    @Column(nullable = false, updatable = false)
    private String id;

    @Column(nullable = false)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private Agent assignedAgent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Sprint 2 placeholders — zone-aware routing
    @Column
    private String pickupZone;

    @Column
    private String dropoffZone;

    // Sprint 2 placeholder — weight-based routing
    @Column
    private String weightClass;

    // Sprint 3 placeholder — SLA breach detection
    @Column
    private LocalDateTime slaDeadline;

    public Order(String id, String description, Agent assignedAgent) {
        this.id = id;
        this.description = description;
        this.assignedAgent = assignedAgent;
        this.status = OrderStatus.ASSIGNED;
        this.createdAt = LocalDateTime.now();
    }
}
