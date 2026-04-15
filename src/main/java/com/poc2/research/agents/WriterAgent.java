package com.poc2.research.agents;

import com.poc2.research.config.AnthropicClient;
import com.poc2.research.model.AgentTask;
import com.poc2.research.model.SessionState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * The Writer agent takes all research findings and produces
 * a polished, structured final report.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class WriterAgent implements BaseAgent {

    private final AnthropicClient llm;

    private static final String SYSTEM = """
        You are a senior technical writer. Given a set of research findings
        organized by question, produce a polished, comprehensive report.

        Report structure:
        # [Topic Title]

        ## Executive Summary
        (3-4 sentence overview)

        ## Key Findings
        (Synthesized from all research questions)

        ## Detailed Analysis
        (Organized thematically, not by question)

        ## Recommendations
        (Actionable next steps)

        ## Sources
        (Consolidated from all findings)

        Write in a professional but accessible tone. Use concrete data
        points and examples. Avoid filler and generic statements.
        """;

    @Override
    public String role() { return "writer"; }

    @Override
    public String execute(AgentTask task, SessionState session) {
        log.info("WRITER: synthesizing report for '{}'", session.getOriginalTopic());

        // Build a findings digest for the LLM
        var sb = new StringBuilder();
        sb.append("Topic: ").append(session.getOriginalTopic()).append("\n\n");
        int i = 1;
        for (Map.Entry<String, String> entry : session.getFindings().entrySet()) {
            sb.append("--- Research Question ").append(i++).append(" ---\n");
            sb.append("Q: ").append(entry.getKey()).append("\n");
            sb.append("Findings:\n").append(entry.getValue()).append("\n\n");
        }

        String report = llm.chat(SYSTEM, sb.toString());

        session.setFinalReport(report);
        log.info("WRITER: report complete ({} chars)", report.length());
        return report;
    }
}
