package com.ravi.ai_reassignment_engine.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "reassignment_suggestions")
@Getter
@Setter
@NoArgsConstructor
public class ReassignmentSuggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Nullable — null means no eligible agent was found
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommended_agent_id")
    private Agent recommendedAgent;

    @Column(nullable = false)
    private double confidence;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reasoning;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SuggestionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TriggerReason triggerReason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public ReassignmentSuggestion(Order order, Agent recommendedAgent, double confidence,
                                   String reasoning, TriggerReason triggerReason) {
        this.order = order;
        this.recommendedAgent = recommendedAgent;
        this.confidence = confidence;
        this.reasoning = reasoning;
        this.triggerReason = triggerReason;
        this.status = SuggestionStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }
}
