package com.example.sprintproject.views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.Group;

import java.util.ArrayList;
import java.util.List;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.ViewHolder> {

    private final List<Group> groups = new ArrayList<>();
    private OnItemClickListener listener;

    public void setGroups(List<Group> newGroups) {
        groups.clear();
        if (newGroups != null) {
            groups.addAll(newGroups);
        }
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    public interface OnItemClickListener {
        void onItemClick(Group group);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v =
            LayoutInflater.from(parent.getContext()).inflate(R.layout.item_group, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Group g = groups.get(position);
        holder.title.setText(g.getGroupName() != null ? g.getGroupName() : "(no title)");
        // display the group's goal amount so the item shows correct values
        if (holder.amount != null) {
            holder.amount.setText(String.format("Goal: %.2f", g.getGoalAmount()));
        }
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(g);
            }
        });
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView amount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            // item_group.xml uses `budgetTitle` for the title text
            title = itemView.findViewById(R.id.budgetTitle);
            amount = itemView.findViewById(R.id.budgetAmount);
            if (title == null) {
                // fallback to old id if present
                title = itemView.findViewById(R.id.text_group_title);
            }
        }
    }
}
