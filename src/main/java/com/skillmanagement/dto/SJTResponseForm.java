package com.skillmanagement.dto;

import lombok.Data;

import java.util.Map;

@Data
public class SJTResponseForm {
    private Long sessionId;
    private Map<Integer, String> answers; // itemId -> selected option (A/B/C/D)
    private Map<Integer, Integer> confidences; // itemId -> confidence (0-100)
}