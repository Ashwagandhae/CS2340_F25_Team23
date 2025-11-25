package com.example.sprintproject.views.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.Membership;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.VH> {
    private final List<Membership> members = new ArrayList<>();
    // map userId -> contribution sum (amount)
    private final Map<String, Double> contributions = new HashMap<>();
    private double goalAmount = 0.0;
    private String ownerEmail = null;

    public void setMembers(List<Membership> m) {
        members.clear();
        if (m != null) {
            members.addAll(m);
        }
        notifyDataSetChanged();
    }

    public void setContributions(Map<String, Double> contribs) {
        contributions.clear();
        if (contribs != null) {
            contributions.putAll(contribs);
        }
        notifyDataSetChanged();
    }

    public void setGoalAmount(double goal) {
        this.goalAmount = goal;
        notifyDataSetChanged();
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v =
            LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Membership mem = members.get(position);
        holder.email.setText(mem.getEmail() != null ? mem.getEmail() : "(no email)");
        DateFormat df = DateFormat.getDateInstance();
        String dates = "";
        if (mem.getStartDate() != null) {
            dates += "Start: " + df.format(mem.getStartDate());
        }
        if (mem.getEndDate() != null) {
            dates += " — End: " + df.format(mem.getEndDate());
        }
        holder.dates.setText(dates);
        double sum = 0.0;
        if (mem.getUserId() != null && contributions.containsKey(mem.getUserId())) {
            Double c = contributions.get(mem.getUserId());
            if (c != null) {
                sum = c;
            }
        }
        holder.contrib.setText(String.format(Locale.US, "%.2f | %.2f", sum, goalAmount));

        // Color the contribution text green if member has reached or exceeded the goal
        if (goalAmount > 0.0 && sum >= goalAmount) {
            holder.contrib.setTextColor(
                ContextCompat.getColor(holder.itemView.getContext(), R.color.colorSuccess));
        } else {
            holder.contrib
                .setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    R.color.colorTextSecondary));
        }

        // Show owner dot if this member matches the group's creator email
        if (holder.ownerDot != null) {
            if (ownerEmail != null && mem.getEmail() != null
                &&
                ownerEmail.equalsIgnoreCase(mem.getEmail())) {
                holder.ownerDot.setVisibility(View.VISIBLE);
            } else {
                holder.ownerDot.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        private TextView email;
        private TextView dates;
        private TextView contrib;
        private View ownerDot;

        VH(@NonNull View itemView) {
            super(itemView);
            email = itemView.findViewById(R.id.text_member_email);
            dates = itemView.findViewById(R.id.text_member_dates);
            contrib = itemView.findViewById(R.id.text_member_contrib);
            ownerDot = itemView.findViewById(R.id.view_owner_dot);
        }
    }
}
