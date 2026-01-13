package com.skillmanagement.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "response_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "session_id", nullable = false)
    private AssessmentSession session;

    @Enumerated(EnumType.STRING)
    private ModuleType moduleType;

    private Integer itemId;

    @Column(length = 1000)
    private String answer; // JSON oder einfacher String

    private Integer confidence; // 0-100, nullable

    private LocalDateTime answeredAt;

    @PrePersist
    protected void onCreate() {
        answeredAt = LocalDateTime.now();
    }
}