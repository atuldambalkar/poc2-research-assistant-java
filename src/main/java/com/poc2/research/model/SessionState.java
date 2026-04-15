package com.poc2.research.model;

import lombok.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Shared state for a single research session.
 * All agents read from and write to this object.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class SessionState {
    private String sessionId;
    private String originalTopic;

    /** Research questions produced by the Planner. */
    @Builder.Default private List<String> researchQuestions = new ArrayList<>();

    /** Findings keyed by question. */
    @Builder.Default private Map<String, String> findings = new LinkedHashMap<>();

    /** Final report produced by the Writer. */
    private String finalReport;

    /** Full task history for observability. */
    @Builder.Default private List<AgentTask> taskHistory = new ArrayList<>();

    /** Current phase label. */
    @Builder.Default private String phase = "init";
}
