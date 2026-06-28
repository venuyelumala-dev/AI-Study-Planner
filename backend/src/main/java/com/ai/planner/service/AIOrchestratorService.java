package com.ai.planner.service;

import org.springframework.stereotype.Service;

@Service
public class AIOrchestratorService {

    private final GeminiService geminiService;

    public AIOrchestratorService(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    public String generateStudyPlan(String subject, String hours, String level) {
        String prompt = """
            You are an expert academic planner.
            Create a practical 7-day study plan for the subject: %s.
            Daily study time: %s hours.
            Student level: %s.
            Return valid JSON only with this structure:
            {
              "title": "string",
              "overview": "string",
              "days": [
                {
                  "day": 1,
                  "focus": "string",
                  "tasks": ["string"],
                  "revision": ["string"],
                  "quiz": ["string"]
                }
              ]
            }
            Keep the plan realistic, structured, and motivating.
            """.formatted(subject, hours, level);

        return geminiService.callGemini(prompt);
    }

    public String generateQuiz(String topic) {
        String prompt = """
            Generate 8 multiple-choice questions about: %s.
            Return valid JSON only with this structure:
            {
              "topic": "string",
              "questions": [
                {
                  "question": "string",
                  "options": ["string", "string", "string", "string"],
                  "answer": "string",
                  "explanation": "string"
                }
              ]
            }
            """.formatted(topic);

        return geminiService.callGemini(prompt);
    }

    public String explainTopic(String topic, String level) {
        String prompt = """
            Explain the topic: %s.
            Target level: %s.
            Return valid JSON only with this structure:
            {
              "topic": "string",
              "summary": "string",
              "keyPoints": ["string"],
              "example": "string"
            }
            """.formatted(topic, level);

        return geminiService.callGemini(prompt);
    }
}