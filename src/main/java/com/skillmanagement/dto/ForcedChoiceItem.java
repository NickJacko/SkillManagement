package com.skillmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForcedChoiceItem {
    private Integer id;
    private String mostPrompt;
    private List<ForcedChoiceOption> options;
    private String leastPrompt;
    private String skillArea;
}