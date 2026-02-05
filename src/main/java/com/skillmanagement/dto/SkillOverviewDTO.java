package com.skillmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillOverviewDTO {
    private String jobSubfamily;
    private String jobRole;
    private String skillCluster;
    private String skillName;
    private Double currentProficiency;
    private Double targetProficiency;
    private Double gap;
    
    public Double getGapAbsolute() {
        if (gap == null) return 0.0;
        return Math.abs(gap);
    }
    
    public boolean hasGap() {
        return gap != null && gap < -0.2; // Negative gap = unter Target
    }
}