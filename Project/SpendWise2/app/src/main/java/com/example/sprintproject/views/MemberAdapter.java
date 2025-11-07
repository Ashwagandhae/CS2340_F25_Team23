package com.example.sprintproject.views;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.Membership;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.ViewHolder> {

    private final List<Membership> items = new ArrayList<>();

    public void setItems(List<Membership> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Membership m = items.get(position);
        holder.email.setText(m.getEmail());
        if (m.getStartDate() != null) {
            holder.start.setText(DateFormat.getDateInstance().format(m.getStartDate()));
        } else holder.start.setText("");
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView email, start;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            email = itemView.findViewById(R.id.text_member_email);
            start = itemView.findViewById(R.id.text_member_start);
        }
    }
}
