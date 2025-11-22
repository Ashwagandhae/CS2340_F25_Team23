package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.objects.ChatMessage;
import com.example.sprintproject.models.ChatbotModel;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatbotViewModel extends ViewModel {

    private final ChatbotModel model = new ChatbotModel();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final MutableLiveData<List<ChatMessage>> messagesLiveData =
            new MutableLiveData<>();

    private final MutableLiveData<Boolean> loadingLiveData =
            new MutableLiveData<>(false);

    private final MutableLiveData<String> errorLiveData =
            new MutableLiveData<>(null);

    public LiveData<List<ChatMessage>> getMessages() { return messagesLiveData; }
    public LiveData<Boolean> getLoading() { return loadingLiveData; }
    public LiveData<String> getError() { return errorLiveData; }

    public void sendUserMessage(String text) {
        // Add user message locally
        model.addUserMessage(text);
        messagesLiveData.setValue(model.getConversation());

        // Send to AI
        loadingLiveData.setValue(true);
        executor.execute(() -> {
            try {
                ChatMessage aiResponse = model.sendMessageToAI(text);
                messagesLiveData.postValue(model.getConversation());
            } catch (Exception e) {
                errorLiveData.postValue("Error: " + e.getMessage());
            } finally {
                loadingLiveData.postValue(false);
            }
        });
    }
}
