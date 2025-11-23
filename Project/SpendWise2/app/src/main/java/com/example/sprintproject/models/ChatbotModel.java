package com.example.sprintproject.models;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.objects.ChatContextFormatter;
import com.example.sprintproject.objects.ChatMessage;
import com.example.sprintproject.objects.Expense;

/**
 * ChatbotModel: business logic + remote API calls.
 * - Holds conversation messages locally
 * - Accepts budgets & expenses to include as context
 * - Calls remote Groq/OpenAI-compatible endpoint asynchronously
 */
public class ChatbotModel {

    // ---- CONFIGURE ----
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String API_KEY = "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"; // move to secure storage for production
    private static final String MODEL_NAME = "llama-3.1-8b-instant";
    private static final int MAX_TOKENS = 500;
    private static final double TEMPERATURE = 0.6;
    // -------------------

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    private final List<ChatMessage> conversation = new ArrayList<>();

    // Context data supplied by ViewModel
    private List<Budget> currentBudgets = new ArrayList<>();
    private List<Expense> currentExpenses = new ArrayList<>();

    public interface Callback {
        void onSuccess(ChatMessage assistantMessage);
        void onError(String errorMessage);
    }

    public void setBudgets(List<Budget> budgets) {
        this.currentBudgets = budgets == null ? new ArrayList<>() : new ArrayList<>(budgets);
    }

    public void setExpenses(List<Expense> expenses) {
        this.currentExpenses = expenses == null ? new ArrayList<>() : new ArrayList<>(expenses);
    }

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
                now()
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
                now()
        );
        conversation.add(msg);
        return msg;
    }

    private long now() {
        return AppDateManager.getInstance().getSelectedDate().getTime();
    }

    /**
     * Sends userText to remote LLM, including the formatted budget/expense context.
     * The call is asynchronous and returns results via Callback.
     */
    public void sendMessageToAIAsync(String userText, Callback callback) {
        // Build messages array
        JSONArray messagesArray = new JSONArray();

        // Primary system instruction
        JSONObject systemMsg = new JSONObject();
        try {
            systemMsg.put("role", "system");
            systemMsg.put("content", "You are a helpful, concise financial budgeting assistant. " +
                    "When giving suggestions prefer actionable items and be mindful of user's budgets and recent spending.");
            messagesArray.put(systemMsg);

            // Inject formatted financial context (from ChatContextFormatter)
            String budgetsText = ChatContextFormatter.formatBudgets(currentBudgets);
            String expensesText = ChatContextFormatter.formatExpenses(currentExpenses);

            JSONObject contextMsg = new JSONObject();
            contextMsg.put("role", "system");
            contextMsg.put("content", "User financial context (do not invent numbers):\n\n"
                    + budgetsText + "\n" + expensesText);
            messagesArray.put(contextMsg);

            // Include conversation history for context (limited to last N to avoid huge payload)
            int start = Math.max(0, conversation.size() - 20);
            for (int i = start; i < conversation.size(); i++) {
                ChatMessage cm = conversation.get(i);
                JSONObject m = new JSONObject();
                m.put("role", cm.getRole() == ChatMessage.Role.USER ? "user" : "assistant");
                m.put("content", cm.getContent());
                messagesArray.put(m);
            }

            // Add the current user message
            JSONObject userObj = new JSONObject();
            userObj.put("role", "user");
            userObj.put("content", userText);
            messagesArray.put(userObj);

            // Build request JSON
            JSONObject requestJson = new JSONObject();
            requestJson.put("model", MODEL_NAME);
            requestJson.put("messages", messagesArray);
            requestJson.put("temperature", TEMPERATURE);
            requestJson.put("max_tokens", MAX_TOKENS);

            RequestBody body = RequestBody.create(
                    requestJson.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            // Async call
            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    // Network error
                    callback.onError("Network error: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        callback.onError("API error: HTTP " + response.code());
                        return;
                    }
                    String bodyStr = response.body() != null ? response.body().string() : "{}";
                    try {
                        JSONObject root = new JSONObject(bodyStr);
                        JSONArray choices = root.optJSONArray("choices");
                        if (choices == null || choices.length() == 0) {
                            callback.onError("No assistant response.");
                            return;
                        }
                        JSONObject first = choices.getJSONObject(0);
                        JSONObject messageObj = first.optJSONObject("message");
                        String assistantText = null;
                        if (messageObj != null) {
                            assistantText = messageObj.optString("content", null);
                        } else {
                            // Some provider shapes: choices[0].text
                            assistantText = first.optString("text", null);
                        }
                        if (assistantText == null) {
                            callback.onError("Empty assistant response.");
                            return;
                        }

                        ChatMessage assistantMsg = addAssistantMessage(assistantText.trim());
                        callback.onSuccess(assistantMsg);

                    } catch (Exception ex) {
                        callback.onError("Parse error: " + ex.getMessage());
                    } finally {
                        response.close();
                    }
                }
            });

        } catch (Exception e) {
            callback.onError("Error building request: " + e.getMessage());
        }
    }
}
