package com.skillmanagement.dto;

import lombok.Data;

import java.util.Map;

@Data
public class ForcedChoiceResponseForm {
    private Long sessionId;
    private Map<Integer, String> mostAnswers;  // itemId -> selected option (A/B/C/D) for "most"
    private Map<Integer, String> leastAnswers; // itemId -> selected option (A/B/C/D) for "least"
}