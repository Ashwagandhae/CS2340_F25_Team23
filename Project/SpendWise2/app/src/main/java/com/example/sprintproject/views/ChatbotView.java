package com.example.sprintproject.views;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.ChatbotViewModel;
import com.example.sprintproject.views.adapters.ChatAdapter;
import com.example.sprintproject.views.dialogs.SessionsDialog;

public class ChatbotView extends Fragment {

    private ChatbotViewModel viewModel;

    private RecyclerView recycler;
    private ChatAdapter adapter;

    private EditText input;
    private Button btnSend;
    private ImageButton btnSessions;
    private ImageButton btnRef;
    private ImageButton btnNew;
    private TextView loading;

    private LinearLayoutManager layoutManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.chatbot_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ChatbotViewModel.class);

        recycler = v.findViewById(R.id.chat_recycler);
        input = v.findViewById(R.id.chat_input);
        btnSend = v.findViewById(R.id.chat_send_button);
        btnSessions = v.findViewById(R.id.chat_sessions_button);
        btnRef = v.findViewById(R.id.chat_ref_button);
        btnNew = v.findViewById(R.id.chat_new_button);
        loading = v.findViewById(R.id.chat_loading);

        adapter = new ChatAdapter();
        layoutManager = new LinearLayoutManager(requireContext());
        layoutManager.setStackFromEnd(true);

        recycler.setLayoutManager(layoutManager);
        recycler.setAdapter(adapter);

        observeViewModel();
        setupButtons();
    }

    private void observeViewModel() {

        viewModel.getMessages().observe(getViewLifecycleOwner(), msgs -> {
            adapter.setMessages(msgs);
            scrollToBottom();
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(),
            isLoading -> loading.setVisibility(isLoading ? View.VISIBLE : View.GONE));

        viewModel.getError().observe(getViewLifecycleOwner(), err -> {
            if (err != null && !err.isEmpty()) {
                Toast.makeText(requireContext(), err, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getPendingDraft().observe(getViewLifecycleOwner(), draft -> {
            if (draft != null) {
                input.setText(draft);
                input.setSelection(input.getText().length());
                input.requestFocus();
            }
        });
    }

    private void setupButtons() {

        btnSend.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (TextUtils.isEmpty(text)) {
                return;
            }

            viewModel.sendMessage(text);
            input.setText("");
        });

        btnSessions.setOnClickListener(v -> {
            SessionsDialog dialog = new SessionsDialog(viewModel.getRepository());
            dialog.setListener(sessionId -> {
                viewModel.loadSession(sessionId);
                scrollToBottom();
            });
            dialog.show(getParentFragmentManager(), "sessions_dialog");
        });

        btnRef.setOnClickListener(v -> {
            // reuse SessionsDialog to pick a session to reference
            SessionsDialog dialog = new SessionsDialog(viewModel.getRepository());
            dialog.setListener(sessionId -> {
                String draft = input.getText().toString().trim();
                viewModel.referenceAndSend(sessionId, draft);
                // do not auto-send; viewModel will populate the input via LiveData
            });
            dialog.show(getParentFragmentManager(), "sessions_dialog_ref");
        });

        btnNew.setOnClickListener(v -> {
            viewModel.startNewSession();
            Toast.makeText(requireContext(), "New chat created", Toast.LENGTH_SHORT).show();
            scrollToBottom();
        });
    }

    private void scrollToBottom() {
        recycler.post(() -> {
            if (adapter.getItemCount() > 0) {
                recycler.scrollToPosition(adapter.getItemCount() - 1);
            }
        });
    }
}
