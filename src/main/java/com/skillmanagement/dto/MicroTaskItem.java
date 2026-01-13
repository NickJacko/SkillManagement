package com.skillmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MicroTaskItem {
    private Integer id;
    private String question;
    private List<MicroTaskOption> options;
    private String correctAnswer;
    private String skillArea;
}