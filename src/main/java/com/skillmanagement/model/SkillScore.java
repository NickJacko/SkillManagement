package com.skillmanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "skill_scores")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "session_id", nullable = false)
    private AssessmentSession session;

    @ManyToOne
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    // Raw Score (0.0 - 1.0)
    @Column(nullable = false)
    private Double rawScore;

    // Kalibriertes Level (1.0 - 5.0)
    @Column(nullable = false)
    private Double calibratedLevel;

    // Unsicherheitsbereich
    private Double uncertaintyLower;
    private Double uncertaintyUpper;

    // Confidence Index (0.0 - 1.0)
    private Double confidenceIndex;

    // Erklärung (JSON oder Text)
    @Column(length = 2000)
    private String explanation;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}