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

    public void startNewSession() {
        currentSessionId = UUID.randomUUID().toString();
        model.setSessionId(currentSessionId);

        messagesLive.setValue(new ArrayList<>());
        model.replaceConversation(new ArrayList<>());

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

            }

            @Override
            public void onFailure(String err) {
                loading.postValue(false);
                error.postValue("Failed to load session: " + err);
            }
        });
    }

    public void sendMessage(String userText) {
        if (currentSessionId == null) {
            startNewSession();
        }

        model.addUserMessage(userText);
        updateLiveMessages();

        persistSessionMetadata();
        loading.setValue(true);

        model.sendMessageToAIAsync(userText, new ChatbotModel.Callback() {
            @Override
            public void onSuccess(ChatMessage assistantMessage) {
                loading.postValue(false);
                updateLiveMessages();

                persistSessionMetadata();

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

        repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
            @Override
            public void onSuccess(ChatSession existing) {
                if (existing == null) {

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

    private void generateTitleSummaryIfNeeded() {

        if (currentSessionId == null)
            return;

        repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
            @Override
            public void onSuccess(ChatSession existing) {
                if (existing != null && existing.getTitle() != null && !existing.getTitle().isEmpty()) {
                    return;
                }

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

            @Override
            public void onFailure(String err) {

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

            }
        });
    }
}
