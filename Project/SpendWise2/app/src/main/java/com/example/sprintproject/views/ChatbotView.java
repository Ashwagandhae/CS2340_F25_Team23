package com.example.sprintproject.views;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.ChatMessage;
import com.example.sprintproject.viewmodels.ChatbotViewModel;

public class ChatbotView extends Fragment {

    private ChatbotViewModel viewModel;

    private LinearLayout chatContainer;
    private EditText inputField;
    private Button sendButton;
    private TextView loadingText;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.chatbot_fragment, container, false);

        viewModel = new ViewModelProvider(this).get(ChatbotViewModel.class);

        chatContainer = view.findViewById(R.id.chat_container);
        inputField = view.findViewById(R.id.chat_input);
        sendButton = view.findViewById(R.id.chat_send_button);
        loadingText = view.findViewById(R.id.chat_loading);

        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Observe messages
        viewModel.getMessages().observe(getViewLifecycleOwner(), messages -> {
            chatContainer.removeAllViews();
            for (ChatMessage msg : messages) {
                TextView tv = new TextView(requireContext());
                tv.setText((msg.getRole() == ChatMessage.Role.USER ? "You: " : "Evil Sonic: ") + msg.getContent());
                tv.setTextColor(getResources().getColor(R.color.colorTextPrimary));
                chatContainer.addView(tv);
            }
        });

        // Loading indicator
        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading -> {
            loadingText.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        });

        // Send button
        sendButton.setOnClickListener(v -> {
            String text = inputField.getText().toString();
            if (!TextUtils.isEmpty(text)) {
                viewModel.sendUserMessage(text);
                inputField.setText("");
            }
        });
    }
}
