package com.ai.planner.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GeminiServiceTest {

    @Test
    void shouldExtractTextFromGeminiResponse() {
        GeminiService service = new GeminiService("test-key");

        String response = service.parseGeminiResponse("""
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "{\\"days\\":[{\\"day\\":1}]}" }
                    ]
                  }
                }
              ]
            }
            """);

        assertThat(response).isEqualTo("{\"days\":[{\"day\":1}]}");
    }
}
