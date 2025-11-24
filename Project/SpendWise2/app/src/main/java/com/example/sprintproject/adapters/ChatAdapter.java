package com.example.sprintproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_USER = 1;
    private static final int TYPE_ASSISTANT = 2;

    private List<ChatMessage> messages = new ArrayList<>();

    // Replace entire list
    public void setMessages(List<ChatMessage> msgs) {
        this.messages = msgs != null ? msgs : new ArrayList<>();
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage msg = messages.get(position);

        // Firestore-safe: use enum, not string
        return msg.getRoleEnum() == ChatMessage.Role.USER
                ? TYPE_USER
                : TYPE_ASSISTANT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        if (viewType == TYPE_USER) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_user, parent, false);
            return new UserViewHolder(v);
        } else {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_chat_assistant, parent, false);
            return new AssistantViewHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecyclerView.ViewHolder holder,
            int position
    ) {
        ChatMessage msg = messages.get(position);

        if (holder instanceof UserViewHolder) {
            ((UserViewHolder) holder).bind(msg);
        } else if (holder instanceof AssistantViewHolder) {
            ((AssistantViewHolder) holder).bind(msg);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    // -------------------
    // ViewHolder: USER
    // -------------------
    static class UserViewHolder extends RecyclerView.ViewHolder {
        private final TextView content;
        private final TextView timestamp;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            content = itemView.findViewById(R.id.chat_text);
            timestamp = itemView.findViewById(R.id.chat_timestamp);
        }

        void bind(ChatMessage msg) {
            content.setText(msg.getContent());
            timestamp.setText(formatTimestamp(msg.getTimestamp()));
        }
    }

    // -----------------------
    // ViewHolder: ASSISTANT
    // -----------------------
    static class AssistantViewHolder extends RecyclerView.ViewHolder {
        private final TextView content;
        private final TextView timestamp;

        AssistantViewHolder(@NonNull View itemView) {
            super(itemView);
            content = itemView.findViewById(R.id.chat_text);
            timestamp = itemView.findViewById(R.id.chat_timestamp);
        }

        void bind(ChatMessage msg) {
            content.setText(msg.getContent());
            timestamp.setText(formatTimestamp(msg.getTimestamp()));
        }
    }

    // ---------------------
    // Timestamp formatter
    // ---------------------
    private static String formatTimestamp(long ts) {
        return new SimpleDateFormat("h:mm a", Locale.getDefault())
                .format(new Date(ts));
    }
}
