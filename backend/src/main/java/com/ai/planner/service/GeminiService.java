package com.ai.planner.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@Service
public class GeminiService {

    private final String apiKey;

    public GeminiService(@Value("${gemini.api.key:}") String apiKey) {
        this.apiKey = apiKey;
    }

    public String callGemini(String prompt) {
        if (apiKey == null || apiKey.isBlank()) {
            return "{\"error\":\"Gemini API key is not configured. Please set gemini.api.key in application.properties or environment variables.\"}";
        }

        try {
            URL url = new URL(
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey
            );

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            String body = "{"
                + "\"contents\":[{\"parts\":[{\"text\":\"" + escapeJson(prompt) + "\"}]}],"
                + "\"generationConfig\":{\"temperature\":0.7,\"responseMimeType\":\"application/json\"}"
                + "}";

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
                os.flush();
            }

            int status = conn.getResponseCode();
            InputStreamReader reader = status >= 400
                ? new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8)
                : new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8);

            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(reader)) {
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
            }

            if (status >= 400) {
                return "{\"error\":\"Gemini request failed with status \" + status + \": \" + response + \"\"}";
            }

            return parseGeminiResponse(response.toString());

        } catch (Exception e) {
            return "{\"error\":\"Gemini request failed: \" + e.getMessage() + \"\"}";
        }
    }

    String parseGeminiResponse(String response) {
        if (response == null || response.isBlank()) {
            return "{\"error\":\"Empty response from Gemini\"}";
        }

        String trimmed = response.trim();
        int textMarker = trimmed.indexOf("\"text\"");
        if (textMarker >= 0) {
            int colon = trimmed.indexOf(':', textMarker);
            int startQuote = trimmed.indexOf('"', colon + 1);
            if (startQuote >= 0) {
                StringBuilder result = new StringBuilder();
                for (int i = startQuote + 1; i < trimmed.length(); i++) {
                    char current = trimmed.charAt(i);
                    if (current == '\\' && i + 1 < trimmed.length()) {
                        char next = trimmed.charAt(i + 1);
                        switch (next) {
                            case '"' -> result.append('"');
                            case '\\' -> result.append('\\');
                            case 'n' -> result.append('\n');
                            case 'r' -> result.append('\r');
                            case 't' -> result.append('\t');
                            default -> result.append(next);
                        }
                        i++;
                    } else if (current == '"') {
                        return result.toString();
                    } else {
                        result.append(current);
                    }
                }
            }
        }

        return trimmed;
    }

    private String escapeJson(String input) {
        return input == null ? "" : input
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "");
    }
}