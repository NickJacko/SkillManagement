package com.skillmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SJTItem {
    private Integer id;
    private String scenario;
    private List<SJTOption> options;
    private String correctAnswer; // Nur für Scoring, nicht ans Frontend
}