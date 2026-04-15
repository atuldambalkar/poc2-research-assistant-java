package com.poc2.research.service;

import com.poc2.research.agents.AgentRegistry;
import com.poc2.research.agents.BaseAgent;
import com.poc2.research.model.*;
import com.poc2.research.queue.TaskQueue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * The Supervisor orchestrates the multi-agent research pipeline.
 *
 * Flow:
 *   1. Submit PLAN task → Planner decomposes topic
 *   2. For each research question → submit RESEARCH task → Researcher gathers info
 *   3. Submit WRITE task → Writer synthesizes final report
 *   4. Return completed session state
 *
 * The supervisor pattern means no agent talks to another directly;
 * all communication flows through the task queue + shared session state.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SupervisorService {

    private final TaskQueue queue;
    private final AgentRegistry agents;

    @Value("${agent.max-iterations:10}") private int maxIterations;

    // In-memory session store
    private final Map<String, SessionState> sessions = new LinkedHashMap<>();

    /**
     * Run the full research pipeline for a given topic.
     */
    public ResearchResponse research(String topic) {
        var sessionId = UUID.randomUUID().toString().substring(0, 12);
        var session = SessionState.builder()
                .sessionId(sessionId)
                .originalTopic(topic)
                .build();

        log.info("═══ SESSION {} START: '{}' ═══", sessionId, topic);

        // ── Phase 1: Planning ──────────────────────────────────────────────
        session.setPhase("planning");
        submitAndExecute(session, AgentTask.builder()
                .type(TaskType.PLAN)
                .assignee("planner")
                .input(topic)
                .build());

        // ── Phase 2: Research (one task per question) ──────────────────────
        session.setPhase("researching");
        for (String question : session.getResearchQuestions()) {
            submitAndExecute(session, AgentTask.builder()
                    .type(TaskType.RESEARCH)
                    .assignee("researcher")
                    .input(question)
                    .build());
        }

        // ── Phase 3: Writing ───────────────────────────────────────────────
        session.setPhase("writing");
        submitAndExecute(session, AgentTask.builder()
                .type(TaskType.WRITE)
                .assignee("writer")
                .input("Produce the final report")
                .build());

        session.setPhase("completed");
        sessions.put(sessionId, session);
        log.info("═══ SESSION {} COMPLETE ═══", sessionId);

        return toResponse(session);
    }

    public Optional<ResearchResponse> getSession(String sessionId) {
        return Optional.ofNullable(sessions.get(sessionId)).map(this::toResponse);
    }

    // ── Internal helpers ───────────────────────────────────────────────────

    private void submitAndExecute(SessionState session, AgentTask task) {
        queue.submit(task);

        // Claim and execute immediately (synchronous for PoC;
        // swap for async workers consuming from the queue in production)
        var claimed = queue.claim(task.getAssignee());
        if (claimed.isEmpty()) {
            log.error("Failed to claim task {} for {}", task.getId(), task.getAssignee());
            return;
        }

        var t = claimed.get();
        BaseAgent agent = agents.get(t.getAssignee());
        if (agent == null) {
            log.error("No agent registered for role '{}'", t.getAssignee());
            return;
        }

        try {
            String output = agent.execute(t, session);
            queue.complete(t, output);
        } catch (Exception e) {
            log.error("Agent '{}' failed on task {}: {}", t.getAssignee(), t.getId(), e.getMessage());
            t.setStatus(TaskStatus.FAILED);
            t.setOutput("Error: " + e.getMessage());
        }

        session.getTaskHistory().add(t);
    }

    private ResearchResponse toResponse(SessionState s) {
        return ResearchResponse.builder()
                .sessionId(s.getSessionId())
                .topic(s.getOriginalTopic())
                .phase(s.getPhase())
                .researchQuestions(s.getResearchQuestions())
                .findings(s.getFindings())
                .finalReport(s.getFinalReport())
                .taskHistory(s.getTaskHistory())
                .build();
    }
}
