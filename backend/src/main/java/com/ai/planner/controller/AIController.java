package com.ai.planner.controller;

import com.ai.planner.dto.ExplainRequest;
import com.ai.planner.dto.PlanRequest;
import com.ai.planner.service.AIOrchestratorService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@CrossOrigin
public class AIController {

    private final AIOrchestratorService service;

    public AIController(AIOrchestratorService service) {
        this.service = service;
    }

    @PostMapping("/plan")
    public String plan(@RequestBody PlanRequest req) {
        String response = service.generateStudyPlan(req.subject, req.hours, req.level);
        return response == null || response.isBlank() ? "{\"error\":\"No response from planner\"}" : response;
    }

    @PostMapping("/quiz")
    public String quiz(@RequestBody String topic) {
        String response = service.generateQuiz(topic);
        return response == null || response.isBlank() ? "{\"error\":\"No response from quiz generator\"}" : response;
    }

    @PostMapping("/explain")
    public String explain(@RequestBody ExplainRequest req) {
        String response = service.explainTopic(req.topic, req.level);
        return response == null || response.isBlank() ? "{\"error\":\"No response from explanation service\"}" : response;
    }
}