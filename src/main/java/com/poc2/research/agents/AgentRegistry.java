package com.poc2.research.agents;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class AgentRegistry {

    private final Map<String, BaseAgent> agents = new LinkedHashMap<>();

    public AgentRegistry(List<BaseAgent> agentBeans) {
        agentBeans.forEach(a -> agents.put(a.role(), a));
    }

    public BaseAgent get(String role) { return agents.get(role); }

    public boolean has(String role) { return agents.containsKey(role); }
}
