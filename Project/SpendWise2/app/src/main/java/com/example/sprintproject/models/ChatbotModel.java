package com.example.sprintproject.models;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.objects.ChatContextFormatter;
import com.example.sprintproject.objects.ChatMessage;
import com.example.sprintproject.objects.ChatSession;
import com.example.sprintproject.objects.Expense;

/**
 * ChatbotModel:
 *  - Holds conversation in memory
 *  - Sends messages to Groq LLM
 *  - Saves messages + sessions to Firestore via ChatRepository
 *  - Supports loadSession() to replace full conversation
 */
public class ChatbotModel {

    // -----------------------------
    // Groq API configuration
    // -----------------------------
    private static final String API_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String API_KEY = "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";
    private static final String MODEL_NAME = "llama-3.1-8b-instant";
    private static final int MAX_TOKENS = 500;
    private static final double TEMPERATURE = 0.6;

    // -----------------------------
    // Network client
    // -----------------------------
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    // -----------------------------
    // Firestore repository
    // -----------------------------
    private final ChatRepository repo = new ChatRepository();
    private String currentSessionId = null;
    private String userId = null;

    // -----------------------------
    // Conversation storage
    // -----------------------------
    private final List<ChatMessage> conversation = new ArrayList<>();

    // Context (budgets + expenses)
    private List<Budget> currentBudgets = new ArrayList<>();
    private List<Expense> currentExpenses = new ArrayList<>();

    // -----------------------------
    // Callbacks
    // -----------------------------
    public interface Callback {
        void onSuccess(ChatMessage assistantMessage);
        void onError(String errorMessage);
    }

    public interface CallbackTitle {
        void onSuccess(String title, String summary);
        void onError(String err);
    }

    // -----------------------------
    // User ID + session config
    // -----------------------------
    public void setUserId(String userId) {
        this.userId = userId;
        repo.setUserId(userId);
    }

    public void setSessionId(String sessionId) {
        this.currentSessionId = sessionId;
    }

    // -----------------------------
    // Budget + expense context
    // -----------------------------

    public void setBudgets(List<Budget> budgets) {
        this.currentBudgets = budgets != null ? new ArrayList<>(budgets) : new ArrayList<>();
    }

    public void setExpenses(List<Expense> expenses) {
        this.currentExpenses = expenses != null ? new ArrayList<>(expenses) : new ArrayList<>();
    }


    // -----------------------------
    // Conversation access
    // -----------------------------
    public List<ChatMessage> getConversation() {
        return new ArrayList<>(conversation);
    }

    public void replaceConversation(List<ChatMessage> messages) {
        conversation.clear();
        if (messages != null) conversation.addAll(messages);
    }

    public void setConversation(List<ChatMessage> messages) {
        replaceConversation(messages);
    }

    private long now() {
        return System.currentTimeMillis();
    }

    // -----------------------------
    // Add messages
    // -----------------------------
    public ChatMessage addUserMessage(String text) {
        ChatMessage msg = new ChatMessage(
                UUID.randomUUID().toString(),
                text,
                ChatMessage.Role.USER,
                now()
        );
        conversation.add(msg);

        if (currentSessionId != null) {
            repo.saveMessage(currentSessionId, msg);
        }

        return msg;
    }

    public ChatMessage addAssistantMessage(String text) {
        ChatMessage msg = new ChatMessage(
                UUID.randomUUID().toString(),
                text,
                ChatMessage.Role.ASSISTANT,
                now()
        );
        conversation.add(msg);

        if (currentSessionId != null) {
            repo.saveMessage(currentSessionId, msg);
        }

        return msg;
    }

    // -----------------------------
    // Send to LLM
    // -----------------------------
    public void sendMessageToAIAsync(String userText, Callback callback) {

        try {
            JSONArray messagesArray = new JSONArray();

            // System instruction
            JSONObject sys = new JSONObject();
            sys.put("role", "system");
            sys.put("content",
                    "You are a helpful budgeting assistant. " +
                            "Be short, actionable, and use the user's actual financial data.");
            messagesArray.put(sys);

            // Inject budget + expense context
            String budgetsText = ChatContextFormatter.formatBudgets(currentBudgets);
            String expensesText = ChatContextFormatter.formatExpenses(currentExpenses);

            JSONObject ctx = new JSONObject();
            ctx.put("role", "system");
            ctx.put("content",
                    "User Financial Context:\n\n" + budgetsText + "\n" + expensesText);
            messagesArray.put(ctx);

            // Add last 20 messages for context
            int start = Math.max(0, conversation.size() - 20);
            for (int i = start; i < conversation.size(); i++) {
                ChatMessage cm = conversation.get(i);
                JSONObject msg = new JSONObject();
                msg.put("role",
                        cm.getRoleEnum() == ChatMessage.Role.USER ? "user" : "assistant");
                msg.put("content", cm.getContent());
                messagesArray.put(msg);
            }

            // Add the user message
            JSONObject userObj = new JSONObject();
            userObj.put("role", "user");
            userObj.put("content", userText);
            messagesArray.put(userObj);

            // Request JSON
            JSONObject requestJson = new JSONObject();
            requestJson.put("model", MODEL_NAME);
            requestJson.put("messages", messagesArray);
            requestJson.put("temperature", TEMPERATURE);
            requestJson.put("max_tokens", MAX_TOKENS);

            // Send request
            RequestBody body = RequestBody.create(
                    requestJson.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError("Network error: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String bodyStr = response.body() != null ? response.body().string() : "";

                    if (!response.isSuccessful()) {
                        callback.onError("API error: " + response.code() + " — " + bodyStr);
                        return;
                    }

                    try {
                        JSONObject root = new JSONObject(bodyStr);
                        JSONArray choices = root.optJSONArray("choices");
                        String assistantText = null;

                        if (choices != null && choices.length() > 0) {
                            JSONObject first = choices.getJSONObject(0);
                            JSONObject msgObj = first.optJSONObject("message");

                            if (msgObj != null) assistantText = msgObj.optString("content", null);
                            if (assistantText == null) assistantText = first.optString("text", null);
                        }

                        if (assistantText == null) {
                            callback.onError("Empty assistant response");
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

        } catch (Exception ex) {
            callback.onError("Request build error: " + ex.getMessage());
        }
    }




    // -----------------------------
    // Title + Summary generation
    // -----------------------------
    public void generateTitleAndSummaryAsync(List<ChatMessage> convo, CallbackTitle cb) {

        try {
            JSONArray messagesArray = new JSONArray();

            JSONObject sys = new JSONObject();
            sys.put("role", "system");
            sys.put("content",
                    "Return ONLY JSON like {\"title\":\"...\",\"summary\":\"...\"}." +
                            "Title = 3–6 words. Summary = 1 sentence.");
            messagesArray.put(sys);

            int start = Math.max(0, convo.size() - 10);
            for (int i = start; i < convo.size(); i++) {
                ChatMessage cm = convo.get(i);
                JSONObject o = new JSONObject();
                o.put("role", cm.getRoleEnum() == ChatMessage.Role.USER ? "user" : "assistant");
                o.put("content", cm.getContent());
                messagesArray.put(o);
            }

            JSONObject user = new JSONObject();
            user.put("role", "user");
            user.put("content", "Output JSON now.");
            messagesArray.put(user);

            JSONObject requestJson = new JSONObject();
            requestJson.put("model", MODEL_NAME);
            requestJson.put("messages", messagesArray);
            requestJson.put("temperature", 0.2);
            requestJson.put("max_tokens", 100);

            RequestBody body = RequestBody.create(requestJson.toString(), MediaType.parse("application/json"));

            Request request = new Request.Builder()
                    .url(API_URL)
                    .addHeader("Authorization", "Bearer " + API_KEY)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    cb.onError("Network error: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String raw = response.body() != null ? response.body().string() : "";

                    if (!response.isSuccessful()) {
                        cb.onError("API error: " + response.code() + " — " + raw);
                        return;
                    }

                    try {
                        JSONObject root = new JSONObject(raw);
                        JSONArray choices = root.optJSONArray("choices");

                        String assistantText = null;

                        if (choices != null && choices.length() > 0) {
                            JSONObject first = choices.getJSONObject(0);
                            JSONObject msgObj = first.optJSONObject("message");
                            if (msgObj != null) assistantText = msgObj.optString("content", null);
                            if (assistantText == null) assistantText = first.optString("text", null);
                        }

                        if (assistantText == null) {
                            cb.onError("No JSON returned.");
                            return;
                        }

                        String title = null, summary = null;

                        try {
                            JSONObject parsed = new JSONObject(assistantText.trim());
                            title = parsed.optString("title", null);
                            summary = parsed.optString("summary", null);
                        } catch (Exception ignored) {
                            // fallback: title: .. summary: ..
                            for (String line : assistantText.split("\n")) {
                                if (line.toLowerCase().startsWith("title:"))
                                    title = line.substring(line.indexOf(":") + 1).trim();
                                if (line.toLowerCase().startsWith("summary:"))
                                    summary = line.substring(line.indexOf(":") + 1).trim();
                            }
                        }

                        if (title == null) title = "Conversation";
                        if (summary == null) summary = "";

                        cb.onSuccess(title, summary);

                    } catch (Exception ex) {
                        cb.onError("Parse error: " + ex.getMessage());
                    } finally {
                        response.close();
                    }
                }
            });

        } catch (Exception ex) {
            cb.onError("Build error: " + ex.getMessage());
        }
    }


    // -----------------------------
    // Save entire conversation
    // -----------------------------
    public void saveConversationToFirestore(
            String sessionId,
            String title,
            String summary,
            List<ChatMessage> messages,
            ChatRepository.ResultCallback<Void> cb
    ) {
        long now = System.currentTimeMillis();

        ChatSession s = new ChatSession(sessionId, title, summary, now, now);

        repo.saveSession(s, new ChatRepository.ResultCallback<Void>() {
            @Override
            public void onSuccess(Void r) {

                if (messages == null || messages.isEmpty()) {
                    cb.onSuccess(null);
                    return;
                }

                final int[] remaining = {messages.size()};
                final String[] err = {null};

                for (ChatMessage m : messages) {
                    repo.saveMessage(sessionId, m, new ChatRepository.ResultCallback<Void>() {
                        @Override
                        public void onSuccess(Void ignored) {
                            remaining[0]--;
                            if (remaining[0] == 0) {
                                if (err[0] == null) cb.onSuccess(null);
                                else cb.onFailure(err[0]);
                            }
                        }

                        @Override
                        public void onFailure(String e) {
                            if (err[0] == null) err[0] = e;
                            remaining[0]--;
                            if (remaining[0] == 0) {
                                cb.onFailure(err[0]);
                            }
                        }
                    });
                }
            }

            @Override
            public void onFailure(String e) {
                cb.onFailure(e);
            }
        });
    }

}
