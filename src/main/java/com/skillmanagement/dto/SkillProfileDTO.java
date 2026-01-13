package com.skillmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillProfileDTO {
    private Long skillId;
    private String skillName;
    private String category;
    private Double level;
    private Double uncertaintyLower;
    private Double uncertaintyUpper;
    private Double confidenceIndex;
    private String explanation;
}