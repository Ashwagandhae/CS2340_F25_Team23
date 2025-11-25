package com.example.sprintproject.views.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.objects.AppDateManager;

import java.util.ArrayList;
import java.util.List;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.ViewHolder> {

    private final List<AppDateManager.Group> groups = new ArrayList<>();
    private OnItemClickListener listener;

    public void setGroups(List<AppDateManager.Group> newGroups) {
        groups.clear();
        if (newGroups != null) {
            groups.addAll(newGroups);
        }
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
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
        AppDateManager.Group g = groups.get(position);
        holder.title.setText(g.getGroupName() != null ? g.getGroupName() : "(no title)");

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

    public interface OnItemClickListener {
        void onItemClick(AppDateManager.Group group);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView title;
        private TextView amount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(R.id.budgetTitle);
            amount = itemView.findViewById(R.id.budgetAmount);
            if (title == null) {

                title = itemView.findViewById(R.id.text_group_title);
            }
        }
    }
}
