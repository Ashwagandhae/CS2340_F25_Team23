package com.example.sprintproject.adapters;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.ChatSession;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class SessionsAdapter extends RecyclerView.Adapter<SessionsAdapter.SessionViewHolder> {

    public interface OnSessionClick {
        void onClick(String sessionId);
    }

    private List<ChatSession> sessions;
    private final OnSessionClick listener;

    public SessionsAdapter(List<ChatSession> sessions, OnSessionClick listener) {
        this.sessions = sessions;
        this.listener = listener;
    }

    public void update(List<ChatSession> newSessions) {
        this.sessions = newSessions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_session, parent, false);
        return new SessionViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        ChatSession session = sessions.get(position);
        holder.bind(session);
    }

    @Override
    public int getItemCount() {
        return sessions != null ? sessions.size() : 0;
    }

    class SessionViewHolder extends RecyclerView.ViewHolder {

        TextView titleView, dateView, summaryView;

        SessionViewHolder(@NonNull View itemView) {
            super(itemView);
            titleView = itemView.findViewById(R.id.session_title);
            dateView = itemView.findViewById(R.id.session_date);
            summaryView = itemView.findViewById(R.id.session_summary);
        }

        void bind(ChatSession s) {
            String title = TextUtils.isEmpty(s.getTitle()) ? "Untitled Session" : s.getTitle();
            String summary = TextUtils.isEmpty(s.getSummary())
                    ? "A summary will appear after the conversation ends."
                    : s.getSummary();
            long timestamp = s.getUpdatedAt() > 0 ? s.getUpdatedAt() : s.getCreatedAt();
            if (timestamp == 0L) {
                timestamp = System.currentTimeMillis();
            }

            titleView.setText(title);
            summaryView.setText(summary);
            dateView.setText("Updated " + formatTimestamp(timestamp));

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClick(s.getSessionId());
            });
        }
    }

    private static String formatTimestamp(long ts) {
        return new SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
                .format(ts);
    }
}