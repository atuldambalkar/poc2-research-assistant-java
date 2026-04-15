package com.poc2.research.agents;

import com.poc2.research.model.AgentTask;
import com.poc2.research.model.SessionState;

/**
 * Contract for all agents in the multi-agent system.
 */
public interface BaseAgent {

    /** The role name — must match AgentTask.assignee values. */
    String role();

    /** Execute a task, mutating session state and returning output. */
    String execute(AgentTask task, SessionState session);
}
