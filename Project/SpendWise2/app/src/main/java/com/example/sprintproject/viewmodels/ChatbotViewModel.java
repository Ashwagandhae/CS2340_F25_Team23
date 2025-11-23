package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.ChatbotModel;
import com.example.sprintproject.objects.ChatContextFormatter;
import com.example.sprintproject.models.BudgetsModel; // your class (package may differ)
import com.example.sprintproject.models.ExpenseLogModel; // your class (package may differ)
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.objects.ChatMessage;
import com.example.sprintproject.objects.Expense;

import java.util.List;

/**
 * ViewModel: observes budgets+expenses, updates ChatbotModel context,
 * provides LiveData for UI, and mediates calls to the model.
 */
public class ChatbotViewModel extends ViewModel {

    private final ChatbotModel model = new ChatbotModel();

    // LiveData to UI
    private final MediatorLiveData<List<ChatMessage>> messages = new MediatorLiveData<>();
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>(null);

    // Underlying app models (Firestore)
    private final BudgetsModel budgetsModel = new BudgetsModel();
    private final ExpenseLogModel expenseLogModel = ExpenseLogModel.getInstance();

    public ChatbotViewModel() {
        // Initialize messages with model conversation (empty)
        messages.setValue(model.getConversation());

        // Observe budgets and expenses and update model context accordingly
        LiveData<List<Budget>> budgetsLive = budgetsModel.getBudgets();
        LiveData<List<Expense>> expensesLive = expenseLogModel.getExpense();

        messages.addSource(budgetsLive, bList -> {
            model.setBudgets(bList);
            // push formatted context to logs (optional) and update model's conversations copy
            messages.setValue(model.getConversation());
        });

        messages.addSource(expensesLive, eList -> {
            model.setExpenses(eList);
            messages.setValue(model.getConversation());
        });
    }

    public LiveData<List<ChatMessage>> getMessages() {
        return messages;
    }

    public LiveData<Boolean> getLoading() { return loading; }

    public LiveData<String> getError() { return error; }

    /**
     * Called by UI to send a user message.
     */
    public void sendUserMessage(String userText) {
        if (userText == null || userText.trim().isEmpty()) {
            error.setValue("Cannot send empty message.");
            return;
        }

        // Add user message locally and notify UI immediately
        model.addUserMessage(userText);
        messages.setValue(model.getConversation());

        // Set loading and call model asynchronously
        loading.setValue(true);
        model.sendMessageToAIAsync(userText, new ChatbotModel.Callback() {
            @Override
            public void onSuccess(ChatMessage assistantMessage) {
                loading.postValue(false);
                messages.postValue(model.getConversation());
            }

            @Override
            public void onError(String errorMessage) {
                loading.postValue(false);
                error.postValue(errorMessage);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        // No extra resources to release in this simple implementation
    }
}
