package com.poc2.research.agents;

import com.poc2.research.config.AnthropicClient;
import com.poc2.research.model.AgentTask;
import com.poc2.research.model.SessionState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * The Researcher agent takes a single research question and
 * produces structured findings using web search + RAG.
 *
 * In this starter, the LLM simulates the research. Replace the
 * execute body with real search API calls + vector store retrieval.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ResearcherAgent implements BaseAgent {

    private final AnthropicClient llm;

    private static final String SYSTEM = """
        You are an expert research analyst. Given a specific research question,
        produce a thorough, factual answer with key data points, examples, and
        source attributions where possible.

        Structure your response as:
        ## Key Findings
        - Finding 1
        - Finding 2

        ## Details
        (2-3 paragraphs of analysis)

        ## Sources
        - [Source name](url) — brief note

        Use only information you are confident about. Flag uncertainty explicitly.
        """;

    @Override
    public String role() { return "researcher"; }

    @Override
    public String execute(AgentTask task, SessionState session) {
        String question = task.getInput();
        log.info("RESEARCHER: investigating '{}'", question);

        // ── Step 1: Web search (stub — replace with real search API) ───────
        String searchContext = simulateWebSearch(question);

        // ── Step 2: RAG retrieval (stub — replace with vector store) ───────
        String ragContext = simulateRAGRetrieval(question);

        // ── Step 3: Synthesize with LLM ────────────────────────────────────
        String prompt = """
            Research question: %s

            Web search results:
            %s

            Internal knowledge base results:
            %s

            Synthesize a comprehensive answer from these sources.
            """.formatted(question, searchContext, ragContext);

        String findings = llm.chat(SYSTEM, prompt);

        // Store findings in shared session state
        session.getFindings().put(question, findings);
        log.info("RESEARCHER: completed findings for '{}'", question);
        return findings;
    }

    // ── Stubs — replace with real implementations ──────────────────────────

    private String simulateWebSearch(String query) {
        // TODO: Replace with Tavily, Serper, or Google Search API
        return """
            [Search Result 1] Title: Overview of %s
            Snippet: Recent studies show significant developments in this area...

            [Search Result 2] Title: %s — Industry Analysis 2025
            Snippet: Market analysts predict continued growth driven by...

            [Search Result 3] Title: Expert perspectives on %s
            Snippet: Leading researchers emphasize the importance of...
            """.formatted(query, query, query);
    }

    private String simulateRAGRetrieval(String query) {
        // TODO: Replace with Pinecone, Weaviate, pgvector retrieval
        return """
            [Internal Doc] company-research-notes.pdf — Section 3.2:
            "Our internal analysis suggests that %s represents a key strategic area.
            Q3 findings indicate a 23%% improvement in relevant metrics."
            """.formatted(query);
    }
}
