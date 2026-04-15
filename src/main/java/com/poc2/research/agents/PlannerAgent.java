package com.poc2.research.agents;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.poc2.research.config.AnthropicClient;
import com.poc2.research.model.AgentTask;
import com.poc2.research.model.SessionState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The Planner agent analyzes a research topic and produces
 * a set of focused research questions for the Researcher.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PlannerAgent implements BaseAgent {

    private final AnthropicClient llm;
    private final ObjectMapper mapper = new ObjectMapper();

    private static final String SYSTEM = """
        You are a senior research planner. Given a broad topic, decompose it into
        3-5 specific, focused research questions that together would produce a
        comprehensive understanding of the topic.

        Consider multiple angles: technical, business, societal, and historical.

        Respond ONLY with a JSON array of question strings. No markdown, no preamble.
        """;

    @Override
    public String role() { return "planner"; }

    @Override
    public String execute(AgentTask task, SessionState session) {
        log.info("PLANNER: decomposing topic '{}'", task.getInput());

        String raw = llm.chat(SYSTEM, "Topic: " + task.getInput());

        List<String> questions;
        try {
            questions = mapper.readValue(raw, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("PLANNER: failed to parse LLM response, using fallback");
            questions = List.of(
                "What is " + task.getInput() + "?",
                "What are the key benefits and challenges?",
                "What are recent developments?"
            );
        }

        session.setResearchQuestions(questions);
        log.info("PLANNER: produced {} research questions", questions.size());
        return mapper.valueToTree(questions).toString();
    }
}
