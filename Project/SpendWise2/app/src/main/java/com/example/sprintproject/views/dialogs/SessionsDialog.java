package com.example.sprintproject.views.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.ChatRepository;
import com.example.sprintproject.models.objects.ChatSession;
import com.example.sprintproject.views.adapters.SessionsAdapter;

import java.util.ArrayList;
import java.util.List;

public class SessionsDialog extends DialogFragment {

    private Listener listener;
    private ChatRepository repo;
    private RecyclerView recycler;
    private SessionsAdapter adapter;
    private ProgressBar progress;
    private TextView emptyState;
    private ImageButton closeButton;

    public SessionsDialog(ChatRepository repo) {
        this.repo = repo;
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.dialog_sessions, container, false);
        recycler = v.findViewById(R.id.sessions_recycler);
        progress = v.findViewById(R.id.sessions_progress);
        emptyState = v.findViewById(R.id.sessions_empty);
        closeButton = v.findViewById(R.id.sessions_close);

        adapter = new SessionsAdapter(new ArrayList<>(), sessionId -> {
            if (listener != null) {
                listener.onSessionSelected(sessionId);
            }
            dismiss();
        });

        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);

        closeButton.setOnClickListener(view -> dismiss());

        loadSessions();
        return v;
    }

    private void loadSessions() {
        progress.setVisibility(View.VISIBLE);
        recycler.setVisibility(View.GONE);
        emptyState.setVisibility(View.GONE);

        repo.listSessions(new ChatRepository.ResultCallback<List<ChatSession>>() {
            @Override
            public void onSuccess(List<ChatSession> result) {
                progress.setVisibility(View.GONE);
                List<ChatSession> sessions = result == null ? new ArrayList<>() : result;
                adapter.update(sessions);

                boolean hasSessions = sessions.size() > 0;
                recycler.setVisibility(hasSessions ? View.VISIBLE : View.GONE);
                emptyState.setVisibility(hasSessions ? View.GONE : View.VISIBLE);
            }

            @Override
            public void onFailure(String err) {
                progress.setVisibility(View.GONE);
                recycler.setVisibility(View.GONE);
                emptyState.setVisibility(View.VISIBLE);
            }
        });
    }

    public interface Listener {
        void onSessionSelected(String sessionId);
    }
}