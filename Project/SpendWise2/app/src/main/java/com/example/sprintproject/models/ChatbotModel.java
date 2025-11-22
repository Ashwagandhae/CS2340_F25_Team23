package com.example.sprintproject.models;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.example.sprintproject.objects.ChatMessage;

public class ChatbotModel {

    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String API_KEY = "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"; // Move to secure storage later

    private final OkHttpClient client = new OkHttpClient();

    private final List<ChatMessage> conversation = new ArrayList<>();

    /**
     * Returns a read-only copy of current chat messages.
     */
    public List<ChatMessage> getConversation() {
        return new ArrayList<>(conversation);
    }

    /**
     * Add user message locally (before sending to API)
     */
    public ChatMessage addUserMessage(String text) {
        ChatMessage msg = new ChatMessage(
                UUID.randomUUID().toString(),
                text,
                ChatMessage.Role.USER,
                System.currentTimeMillis()
        );
        conversation.add(msg);
        return msg;
    }

    /**
     * Add assistant message locally
     */
    private ChatMessage addAssistantMessage(String text) {
        ChatMessage msg = new ChatMessage(
                UUID.randomUUID().toString(),
                text,
                ChatMessage.Role.ASSISTANT,
                System.currentTimeMillis()
        );
        conversation.add(msg);
        return msg;
    }

    /**
     * Sends user's message + context to Groq and returns assistant message.
     */
    public ChatMessage sendMessageToAI(String userText) throws Exception {

        // Build messages array for API
        JSONArray messagesArray = new JSONArray();

        // System instruction
        JSONObject systemMsg = new JSONObject();
        systemMsg.put("role", "system");
        systemMsg.put("content", "You are a friendly financial budgeting assistant.");
        messagesArray.put(systemMsg);

        // Include conversation context
        for (ChatMessage msg : conversation) {
            JSONObject m = new JSONObject();
            m.put("role", msg.getRole() == ChatMessage.Role.USER ? "user" : "assistant");
            m.put("content", msg.getContent());
            messagesArray.put(m);
        }

        // Add current message
        JSONObject newMsg = new JSONObject();
        newMsg.put("role", "user");
        newMsg.put("content", userText);
        messagesArray.put(newMsg);

        // Create JSON body
        JSONObject requestBodyJson = new JSONObject();
        requestBodyJson.put("model", "llama-3.1-8b-instant");
        requestBodyJson.put("messages", messagesArray);
        requestBodyJson.put("temperature", 0.7);
        requestBodyJson.put("max_tokens", 500);

        RequestBody requestBody = RequestBody.create(
                requestBodyJson.toString(),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Content-Type", "application/json")
                .post(requestBody)
                .build();

        try (Response response = client.newCall(request).execute()) {

            if (!response.isSuccessful()) {
                return addAssistantMessage("⚠ API Error: " + response.code());
            }

            String body = response.body() != null ? response.body().string() : "";
            JSONObject json = new JSONObject(body);

            // Extract assistant reply
            String assistantText = json
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            return addAssistantMessage(assistantText);
        }
    }
}
