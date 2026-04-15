package com.poc2.research.controller;

import com.poc2.research.model.ResearchRequest;
import com.poc2.research.model.ResearchResponse;
import com.poc2.research.service.SupervisorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ResearchController {

    private final SupervisorService supervisor;

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/research")
    public ResearchResponse research(@RequestBody ResearchRequest request) {
        return supervisor.research(request.getTopic());
    }

    @GetMapping("/sessions/{sessionId}")
    public ResponseEntity<ResearchResponse> getSession(@PathVariable String sessionId) {
        return supervisor.getSession(sessionId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
