package com.sit305.a81c;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ChatbotResponder {
    private static final String API_KEY_PLACEHOLDER = "YOUR_API_KEY_HERE";
    private static final String OPENAI_URL = "https://api.openai.com/v1/chat/completions";
    private static final String MODEL = "gpt-4o-mini";

    public String getReply(String username, String userMessage) {
        if (BuildConfig.LLM_API_KEY == null
                || BuildConfig.LLM_API_KEY.trim().isEmpty()
                || API_KEY_PLACEHOLDER.equals(BuildConfig.LLM_API_KEY)) {
            return getMockReply(username, userMessage);
        }

        try {
            return callRealLlmApi(username, userMessage);
        } catch (Exception e) {
            return "API request failed: " + e.getMessage();
        }
    }

    private String getMockReply(String username, String userMessage) {
        String lower = userMessage.toLowerCase();
        if (lower.contains("hello") || lower.contains("hi")) {
            return "Hi " + username + "! How can I help with your study today?";
        }
        if (lower.contains("sit305") || lower.contains("task")) {
            return "For SIT305 Task 8.1, make sure your app shows login, chat messages, timestamps, and saved chat history.";
        }
        if (lower.contains("?")) {
            return "Good question. A real LLM API can replace this mock response method later.";
        }
        return "I received: \"" + userMessage + "\". This is a mock chatbot reply for the coursework demo.";
    }

    private String callRealLlmApi(String username, String userMessage) throws Exception {
        URL url = new URL(OPENAI_URL);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Authorization", "Bearer " + BuildConfig.LLM_API_KEY);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(30000);
        connection.setDoOutput(true);

        JSONObject body = new JSONObject();
        body.put("model", MODEL);
        body.put("temperature", 0.7);

        JSONArray messages = new JSONArray();
        messages.put(new JSONObject()
                .put("role", "system")
                .put("content", "You are a helpful LLM chatbot for a university Android coursework demo. Keep replies concise and friendly."));
        messages.put(new JSONObject()
                .put("role", "user")
                .put("content", "Username: " + username + "\nMessage: " + userMessage));
        body.put("messages", messages);

        byte[] requestBytes = body.toString().getBytes(StandardCharsets.UTF_8);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(requestBytes);
        }

        int responseCode = connection.getResponseCode();
        InputStream responseStream = responseCode >= 200 && responseCode < 300
                ? connection.getInputStream()
                : connection.getErrorStream();
        String responseText = readStream(responseStream);
        connection.disconnect();

        if (responseCode < 200 || responseCode >= 300) {
            throw new Exception("HTTP " + responseCode + ": " + responseText);
        }

        JSONObject responseJson = new JSONObject(responseText);
        return responseJson
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getString("content")
                .trim();
    }

    private String readStream(InputStream inputStream) throws Exception {
        if (inputStream == null) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }
}
