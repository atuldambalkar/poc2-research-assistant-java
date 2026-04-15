package com.poc2.research.model;

import lombok.*;
import java.util.List;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ResearchResponse {
    private String sessionId;
    private String topic;
    private String phase;
    private List<String> researchQuestions;
    private Map<String, String> findings;
    private String finalReport;
    private List<AgentTask> taskHistory;
}
