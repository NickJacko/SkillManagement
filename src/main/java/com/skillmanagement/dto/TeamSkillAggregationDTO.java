package com.skillmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TeamSkillAggregationDTO {
    private Long skillId;
    private String skillName;
    private String category;
    private Double avgLevel;
    private Double minLevel;
    private Double maxLevel;
    private Integer memberCount;
    private Double targetLevel;

    public Double getGap() {
        return targetLevel - avgLevel;
    }

    public boolean hasGap() {
        return getGap() > 0.2; // Signifikanter Gap ab 0.2 Punkten
    }
}