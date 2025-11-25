package com.example.sprintproject.views.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;

import java.util.List;
import java.util.Map;

public class FriendsAdapter extends RecyclerView.Adapter<FriendsAdapter.FriendViewHolder> {

    private List<Map<String, Object>> friends;
    private OnRemoveFriendClick listener;

    public FriendsAdapter(List<Map<String, Object>> friends, OnRemoveFriendClick listener) {
        this.friends = friends;
        this.listener = listener;
    }

    public void updateList(List<Map<String, Object>> newList) {
        this.friends = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FriendViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.friend_list_item, parent, false);
        return new FriendViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull FriendViewHolder holder, int position) {
        Map<String, Object> friend = friends.get(position);
        String email = (String) friend.get("email");
        String uid = (String) friend.get("uid");

        holder.friendEmail.setText(email);

        holder.removeBtn.setOnClickListener(v ->
            listener.onRemove(uid)
        );
    }

    @Override
    public int getItemCount() {
        return friends != null ? friends.size() : 0;
    }

    public interface OnRemoveFriendClick {
        void onRemove(String friendUid);
    }

    static class FriendViewHolder extends RecyclerView.ViewHolder {
        private TextView friendEmail;
        private Button removeBtn;

        public FriendViewHolder(@NonNull View itemView) {
            super(itemView);
            friendEmail = itemView.findViewById(R.id.friendEmail);
            removeBtn = itemView.findViewById(R.id.removeFriendBtn);
        }
    }
}
