package com.ai.planner.service;

import org.springframework.stereotype.Service;
import java.net.*;
import java.io.*;

@Service
public class AIService {

    private final String API_KEY = "YOUR_GEMINI_API_KEY";

    public String generatePlan(String prompt) {
        try {
            URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY);

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String body = "{\"contents\":[{\"parts\":[{\"text\":\"" + prompt + "\"}]}]}";

            OutputStream os = conn.getOutputStream();
            os.write(body.getBytes());
            os.flush();

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));

            String line;
            StringBuilder sb = new StringBuilder();

            while ((line = br.readLine()) != null) {
                sb.append(line);
            }

            return sb.toString();

        } catch (Exception e) {
            return "Error";
        }
    }
}