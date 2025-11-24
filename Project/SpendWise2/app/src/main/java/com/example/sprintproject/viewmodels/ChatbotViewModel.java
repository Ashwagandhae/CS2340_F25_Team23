package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.models.ChatbotModel;
import com.example.sprintproject.models.ChatRepository;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.objects.ChatMessage;
import com.example.sprintproject.objects.ChatSession;
import com.example.sprintproject.objects.Expense;
import com.example.sprintproject.objects.UserBudgetsLiveData;
import com.example.sprintproject.objects.UserExpensesLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ChatbotViewModel extends ViewModel {

    private final ChatbotModel model = new ChatbotModel();
    private final ChatRepository repo = new ChatRepository();

    private String userId = null;
    private String currentSessionId = null;

    private final MutableLiveData<List<ChatMessage>> messagesLive = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);

    private LiveData<List<Budget>> budgetsLiveData;
    private LiveData<List<Expense>> expensesLiveData;

    public LiveData<List<ChatMessage>> getMessages() {
        return messagesLive;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public ChatRepository getRepository() {
        return repo;
    }

    // -----------------------------------------
    // Setup UserID + attach data observers
    // -----------------------------------------
    public void setUserId(String userId) {
        this.userId = userId;
        model.setUserId(userId);
        repo.setUserId(userId);

        attachBudgetObserver();
        attachExpenseObserver();
    }

    private void attachBudgetObserver() {
        budgetsLiveData = UserBudgetsLiveData.get(userId);
        budgetsLiveData.observeForever(budgets -> {
            if (budgets != null) {
                model.setBudgets(budgets);
            }
        });
    }

    private void attachExpenseObserver() {
        expensesLiveData = UserExpensesLiveData.get(userId);
        expensesLiveData.observeForever(expenses -> {
            if (expenses != null) {
                model.setExpenses(expenses);
            }
        });
    }

    // -----------------------------------------
    // Session Handling
    // -----------------------------------------
    public void startNewSession() {
        currentSessionId = UUID.randomUUID().toString();
        model.setSessionId(currentSessionId);

        messagesLive.setValue(new ArrayList<>());
        model.replaceConversation(new ArrayList<>());
        // Note: Do NOT create a Firestore session document here. We create it
        // after the first message is sent so there is content to base a title on.
    }

    public void loadSession(String sessionId) {
        this.currentSessionId = sessionId;
        model.setSessionId(sessionId);

        loading.setValue(true);

        repo.loadSessionMessages(sessionId, new ChatRepository.ResultCallback<List<ChatMessage>>() {
            @Override
            public void onSuccess(List<ChatMessage> msgs) {
                loading.postValue(false);
                if (msgs == null)
                    msgs = new ArrayList<>();
                model.setConversation(msgs);
                messagesLive.postValue(new ArrayList<>(msgs));
                // session metadata is checked on-demand when generating titles
            }

            @Override
            public void onFailure(String err) {
                loading.postValue(false);
                error.postValue("Failed to load session: " + err);
            }
        });
    }

    // -----------------------------------------
    // Sending a message
    // -----------------------------------------
    public void sendMessage(String userText) {
        if (currentSessionId == null) {
            startNewSession();
        }

        model.addUserMessage(userText);
        updateLiveMessages();
        // persist session metadata (create or update) after first message
        persistSessionMetadata();
        loading.setValue(true);

        model.sendMessageToAIAsync(userText, new ChatbotModel.Callback() {
            @Override
            public void onSuccess(ChatMessage assistantMessage) {
                loading.postValue(false);
                updateLiveMessages();
                // persist session metadata after assistant reply as well
                persistSessionMetadata();
                // Ensure we attempt title generation after the user has sent their first
                // message.
                generateTitleSummaryIfNeeded();
            }

            @Override
            public void onError(String errMsg) {
                loading.postValue(false);
                error.postValue(errMsg);
            }
        });
    }

    private void persistSessionMetadata() {
        if (currentSessionId == null)
            return;
        final long now = System.currentTimeMillis();

        // Read existing session metadata (if any) to avoid overwriting title/createdAt
        repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
            @Override
            public void onSuccess(ChatSession existing) {
                if (existing == null) {
                    // create new session metadata (createdAt == updatedAt == now)
                    ChatSession s = new ChatSession(currentSessionId, "", "", now, now);
                    repo.saveSession(s, new com.example.sprintproject.models.ChatRepository.ResultCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            /* no-op */ }

                        @Override
                        public void onFailure(String err) {
                            /* ignore */ }
                    });
                } else {
                    // preserve title/summary/createdAt, update updatedAt
                    String title = existing.getTitle();
                    String summary = existing.getSummary();
                    long created = existing.getCreatedAt() > 0 ? existing.getCreatedAt() : now;
                    ChatSession s = new ChatSession(currentSessionId, title, summary, created, now);
                    repo.saveSession(s, new com.example.sprintproject.models.ChatRepository.ResultCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            /* no-op */ }

                        @Override
                        public void onFailure(String err) {
                            /* ignore */ }
                    });

                    if (title != null && !title.isEmpty()) {
                    }
                }
            }

            @Override
            public void onFailure(String err) {
                // fallback: try to create session metadata
                ChatSession s = new ChatSession(currentSessionId, "", "", now, now);
                repo.saveSession(s, new com.example.sprintproject.models.ChatRepository.ResultCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        /* no-op */ }

                    @Override
                    public void onFailure(String err) {
                        /* ignore */ }
                });
            }
        });
    }

    private void updateLiveMessages() {
        messagesLive.postValue(model.getConversation());
    }

    // -----------------------------------------
    // Title + Summary generation
    // -----------------------------------------
    private void generateTitleSummaryIfNeeded() {
        // Check Firestore session doc first to see if a title already exists.
        if (currentSessionId == null)
            return;

        repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
            @Override
            public void onSuccess(ChatSession existing) {
                if (existing != null && existing.getTitle() != null && !existing.getTitle().isEmpty()) {
                    return;
                }

                // Find first user message to base the title on
                List<ChatMessage> convo = model.getConversation();
                ChatMessage firstUser = null;
                for (ChatMessage m : convo) {
                    if (m.getRoleEnum() == ChatMessage.Role.USER) {
                        firstUser = m;
                        break;
                    }
                }

                if (firstUser == null)
                    return; // nothing to base a title on yet

                List<ChatMessage> seed = new ArrayList<>();
                seed.add(firstUser);
                doGenerateTitleFromSeed(seed);
            }

            @Override
            public void onFailure(String err) {
                // If we can't read session doc, still attempt generation based on local convo
                List<ChatMessage> convo = model.getConversation();
                ChatMessage firstUser = null;
                for (ChatMessage m : convo) {
                    if (m.getRoleEnum() == ChatMessage.Role.USER) {
                        firstUser = m;
                        break;
                    }
                }
                if (firstUser == null)
                    return;
                List<ChatMessage> seed = new ArrayList<>();
                seed.add(firstUser);
                doGenerateTitleFromSeed(seed);
            }
        });
    }

    private void doGenerateTitleFromSeed(List<ChatMessage> seed) {
        model.generateTitleAndSummaryAsync(seed, new ChatbotModel.CallbackTitle() {
            @Override
            public void onSuccess(String title, String summary) {
                if (title == null || title.trim().isEmpty())
                    return;

                // preserve createdAt if existing, update updatedAt
                repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
                    @Override
                    public void onSuccess(ChatSession existing) {
                        long now = System.currentTimeMillis();
                        long created = (existing != null && existing.getCreatedAt() > 0) ? existing.getCreatedAt()
                                : now;
                        ChatSession session = new ChatSession(currentSessionId, title, summary == null ? "" : summary,
                                created, now);

                        repo.saveSession(session, new ChatRepository.ResultCallback<Void>() {
                            @Override
                            public void onSuccess(Void r) {
                            }

                            @Override
                            public void onFailure(String e) {
                                // leave to retry later
                            }
                        });
                    }

                    @Override
                    public void onFailure(String err) {
                        long now = System.currentTimeMillis();
                        ChatSession session = new ChatSession(currentSessionId, title, summary == null ? "" : summary,
                                now, now);
                        repo.saveSession(session, new ChatRepository.ResultCallback<Void>() {
                            @Override
                            public void onSuccess(Void r) {
                            }

                            @Override
                            public void onFailure(String e) {
                            }
                        });
                    }
                });
            }

            @Override
            public void onError(String err) {
                // generation failed — we'll try again on next message
            }
        });
    }
}
