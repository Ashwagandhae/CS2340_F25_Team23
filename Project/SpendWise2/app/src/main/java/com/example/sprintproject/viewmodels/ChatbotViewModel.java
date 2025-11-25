package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.ChatRepository;
import com.example.sprintproject.models.ChatbotModel;
import com.example.sprintproject.models.objects.Budget;
import com.example.sprintproject.models.objects.ChatMessage;
import com.example.sprintproject.models.objects.ChatSession;
import com.example.sprintproject.models.objects.Expense;
import com.example.sprintproject.models.objects.UserBudgetsLiveData;
import com.example.sprintproject.models.objects.UserExpensesLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ChatbotViewModel extends ViewModel {

    private final ChatbotModel model = new ChatbotModel();
    private final ChatRepository repo = new ChatRepository();
    private final MutableLiveData<List<ChatMessage>> messagesLive =
        new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);
    private final MutableLiveData<String> pendingDraft = new MutableLiveData<>(null);
    private final MutableLiveData<String> pendingReferencedId = new MutableLiveData<>(null);
    private String userId = null;
    private String currentSessionId = null;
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
                if (msgs == null) {
                    msgs = new ArrayList<>();
                }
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
        String refId = pendingReferencedId.getValue();
        // clear pending draft/ref after grabbing
        pendingDraft.postValue(null);
        pendingReferencedId.postValue(null);
        sendMessage(userText, refId);
    }

    // Overload: send message and optionally attach a referenced session id
    public void sendMessage(String userText, String referencedSessionId) {
        if (currentSessionId == null) {
            startNewSession();
        }

        if (referencedSessionId == null) {
            model.addUserMessage(userText);
        } else {
            model.addUserMessage(userText, referencedSessionId);
        }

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
        if (currentSessionId == null) {
            return;
        }
        final long now = System.currentTimeMillis();

        repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
            @Override
            public void onSuccess(ChatSession existing) {
                if (existing == null) {

                    ChatSession s = new ChatSession(currentSessionId, "", "", now, now);
                    repo.saveSession(s,
                        new com.example.sprintproject.models.ChatRepository.ResultCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                /* no-op */
                            }

                            @Override
                            public void onFailure(String err) {
                                /* ignore */
                            }
                        });
                } else {

                    String title = existing.getTitle();
                    String summary = existing.getSummary();
                    long created = existing.getCreatedAt() > 0 ? existing.getCreatedAt() : now;
                    ChatSession s = new ChatSession(currentSessionId, title, summary, created, now);
                    repo.saveSession(s,
                        new com.example.sprintproject.models.ChatRepository.ResultCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                /* no-op */
                            }

                            @Override
                            public void onFailure(String err) {
                                /* ignore */
                            }
                        });


                }
            }

            @Override
            public void onFailure(String err) {

                ChatSession s = new ChatSession(currentSessionId, "", "", now, now);
                repo.saveSession(s,
                    new com.example.sprintproject.models.ChatRepository.ResultCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            /* no-op */
                        }

                        @Override
                        public void onFailure(String err) {
                            /* ignore */
                        }
                    });
            }
        });
    }

    private void updateLiveMessages() {
        messagesLive.postValue(model.getConversation());
    }

    private void generateTitleSummaryIfNeeded() {

        if (currentSessionId == null) {
            return;
        }

        repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
            @Override
            public void onSuccess(ChatSession existing) {
                if (existing != null && existing.getTitle() != null
                    && !existing.getTitle().isEmpty()) {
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

                if (firstUser == null) {
                    return;
                }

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
                if (firstUser == null) {
                    return;
                }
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
                if (title == null || title.trim().isEmpty()) {
                    return;
                }

                repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
                    @Override
                    public void onSuccess(ChatSession existing) {
                        long now = System.currentTimeMillis();
                        long created = (existing != null && existing.getCreatedAt() > 0)
                            ? existing.getCreatedAt()
                            : now;
                        ChatSession session =
                            new ChatSession(currentSessionId, title, summary == null ? "" : summary,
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
                        ChatSession session =
                            new ChatSession(currentSessionId, title, summary == null ? "" : summary,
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

    // -----------------------------------------
    // Reference another chat: insert its summary as assistant message
    // and record the referenced session id in the current session metadata
    // -----------------------------------------
    public void referenceSession(String referencedSessionId) {
        if (referencedSessionId == null) {
            return;
        }

        // ensure we have a current session
        if (currentSessionId == null) {
            startNewSession();
            // persist metadata so the session exists
            persistSessionMetadata();
        }

        // load referenced session metadata
        repo.getSession(referencedSessionId, new ChatRepository.ResultCallback<ChatSession>() {
            @Override
            public void onSuccess(ChatSession ref) {
                if (ref == null) {
                    return;
                }

                String title = ref.getTitle() == null ? "" : ref.getTitle();
                String summary = ref.getSummary() == null ? "" : ref.getSummary();

                String text =
                    "I want you to consider this referenced chat:\n" + title + "\n" + summary
                        + "\n\n";

                // Instead of inserting an assistant message, prepend the referenced
                // summary to the user's outgoing message and send it. We will
                // record the referencedSessionId on the session metadata as well.

                // Fetch existing session metadata so we can persist the referenced id
                repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
                    @Override
                    public void onSuccess(ChatSession existing) {
                        long now = System.currentTimeMillis();
                        long created = (existing != null && existing.getCreatedAt() > 0)
                            ? existing.getCreatedAt()
                            : now;
                        ChatSession s = new ChatSession(currentSessionId,
                            existing != null ? existing.getTitle() : "",
                            existing != null ? existing.getSummary() : "",
                            created,
                            now);
                        s.setReferencedSessionId(referencedSessionId);

                        repo.saveSession(s, new ChatRepository.ResultCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                            }

                            @Override
                            public void onFailure(String err) {
                            }
                        });

                        // Now send the user's message prefixed with the referenced summary.
                        // To keep the UI/flow simple, we'll automatically send; the
                        // SessionsDialog or view should call referenceSession when the
                        // user intends to reference and send immediately.
                        // We need the user's current input text; attempt to fetch the
                        // latest user draft from model if available (fallback to empty).
                        String draft = "";
                        // there's no direct draft storage; assume view will have provided text
                        // For now send only the referenced summary as a user-initiated message
                        // so the AI has context.
                        String userText = text + "";
                        sendMessage(userText, referencedSessionId);
                    }

                    @Override
                    public void onFailure(String err) {
                        // fallback: create metadata with referenced id
                        long now = System.currentTimeMillis();
                        ChatSession s = new ChatSession(currentSessionId, "", "", now, now);
                        s.setReferencedSessionId(referencedSessionId);
                        repo.saveSession(s, new ChatRepository.ResultCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                            }

                            @Override
                            public void onFailure(String err) {
                            }
                        });
                        // send placeholder prefixed message
                        String userText = text + "";
                        sendMessage(userText, referencedSessionId);
                    }
                });
            }

            @Override
            public void onFailure(String err) {
                // nothing to do if we can't fetch referenced session
            }
        });
    }

    // Reference a session and immediately send the current draft text prefixed
    // with the referenced session's title and summary.
    public void referenceAndSend(String referencedSessionId, String draftText) {
        if (referencedSessionId == null) {
            return;
        }

        if (currentSessionId == null) {
            startNewSession();
            persistSessionMetadata();
        }

        repo.getSession(referencedSessionId, new ChatRepository.ResultCallback<ChatSession>() {
            @Override
            public void onSuccess(ChatSession ref) {
                if (ref == null) {
                    return;
                }

                String title = ref.getTitle() == null ? "" : ref.getTitle();
                String summary = ref.getSummary() == null ? "" : ref.getSummary();

                String prefix =
                    "I want you to consider this referenced chat:\n" + title + "\n" + summary
                        +
                        "\n\n";
                String userText = prefix + (draftText == null ? "" : draftText);

                // persist referencedSessionId on current session metadata
                repo.getSession(currentSessionId, new ChatRepository.ResultCallback<ChatSession>() {
                    @Override
                    public void onSuccess(ChatSession existing) {
                        long now = System.currentTimeMillis();
                        long created = (existing != null && existing.getCreatedAt() > 0)
                            ?
                            existing.getCreatedAt()
                            : now;
                        ChatSession s = new ChatSession(currentSessionId,
                            existing != null ? existing.getTitle() : "",
                            existing != null ? existing.getSummary() : "",
                            created,
                            now);
                        s.setReferencedSessionId(referencedSessionId);

                        repo.saveSession(s, new ChatRepository.ResultCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                // set pending draft so the view can populate input;
                                // do not auto-send
                                pendingReferencedId.postValue(referencedSessionId);
                                pendingDraft.postValue(userText);
                            }

                            @Override
                            public void onFailure(String err) {
                                // still populate the draft even if metadata save failed
                                pendingReferencedId.postValue(referencedSessionId);
                                pendingDraft.postValue(userText);
                            }
                        });
                    }

                    @Override
                    public void onFailure(String err) {
                        long now = System.currentTimeMillis();
                        ChatSession s = new ChatSession(currentSessionId, "", "", now, now);
                        s.setReferencedSessionId(referencedSessionId);
                        repo.saveSession(s, new ChatRepository.ResultCallback<Void>() {
                            @Override
                            public void onSuccess(Void result) {
                                pendingReferencedId.postValue(referencedSessionId);
                                pendingDraft.postValue(userText);
                            }

                            @Override
                            public void onFailure(String err) {
                                pendingDraft.postValue(userText);
                            }
                        });
                    }
                });
            }

            @Override
            public void onFailure(String err) {
                // Can't fetch referenced session; just populate draft unchanged
                pendingReferencedId.postValue(null);
                pendingDraft.postValue(draftText == null ? "" : draftText);
            }
        });
    }

    public LiveData<String> getPendingDraft() {
        return pendingDraft;
    }
}
