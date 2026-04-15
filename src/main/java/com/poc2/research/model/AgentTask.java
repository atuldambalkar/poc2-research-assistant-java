package com.poc2.research.model;

import lombok.*;
import java.time.Instant;
import java.util.UUID;

/**
 * A unit of work placed on the shared task queue.
 * Each task is claimed and executed by the appropriate agent.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AgentTask {
    @Builder.Default private String id = UUID.randomUUID().toString().substring(0, 8);
    private TaskType type;
    @Builder.Default private TaskStatus status = TaskStatus.PENDING;

    /** The agent role that should handle this task. */
    private String assignee;

    /** Input payload — prompt or question for the agent. */
    private String input;

    /** Output produced by the agent. */
    private String output;

    @Builder.Default private Instant createdAt = Instant.now();
    private Instant completedAt;
}
