package com.example.sprintproject.views;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.GroupProgress;

import java.util.ArrayList;
import java.util.List;

public class GroupsAdapter extends RecyclerView.Adapter<GroupsAdapter.GVH> {

    private List<GroupProgress> groups = new ArrayList<>();

    public void setGroups(List<GroupProgress> list) {
        this.groups = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_group, parent, false);
        return new GVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GVH holder, int position) {
        GroupProgress gp = groups.get(position);
        holder.title.setText(gp.getGroup().getGroupName());
        holder.amount
                .setText(String.format("Goal: %.2f • Spent: %.2f", gp.getGroup().getGoalAmount(), gp.getExpenseSum()));

        double fraction = gp.getProgressFraction();
        if (fraction >= 1.0) {
            holder.status.setBackgroundColor(Color.GREEN);
        } else if (fraction > 0.0) {
            holder.status.setBackgroundColor(Color.YELLOW);
        } else {
            holder.status.setBackgroundColor(Color.RED);
        }

        // groupDot is static in layout; no extra wiring needed here
    }

    @Override
    public int getItemCount() {
        return groups != null ? groups.size() : 0;
    }

    static class GVH extends RecyclerView.ViewHolder {
        TextView title;
        TextView amount;
        View status;

        GVH(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.budgetTitle);
            amount = itemView.findViewById(R.id.budgetAmount);
            status = itemView.findViewById(R.id.statusIndicator);
        }
    }
}
