package com.poc2.research.model;

public enum TaskType {
    /** Planner decomposes the topic into research questions. */
    PLAN,
    /** Researcher gathers information for a specific question. */
    RESEARCH,
    /** Writer synthesizes findings into a final report. */
    WRITE,
    /** Supervisor reviews output and decides next step. */
    REVIEW
}
