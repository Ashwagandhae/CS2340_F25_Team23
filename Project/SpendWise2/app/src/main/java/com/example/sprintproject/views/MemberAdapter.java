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

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.VH> {
    private final List<Membership> members = new ArrayList<>();

    public void setMembers(List<Membership> m) {
        members.clear();
        if (m != null)
            members.addAll(m);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Membership mem = members.get(position);
        holder.email.setText(mem.getEmail() != null ? mem.getEmail() : "(no email)");
        DateFormat df = DateFormat.getDateInstance();
        String dates = "";
        if (mem.getStartDate() != null)
            dates += "Start: " + df.format(mem.getStartDate());
        if (mem.getEndDate() != null)
            dates += " — End: " + df.format(mem.getEndDate());
        holder.dates.setText(dates);
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView email, dates;

        VH(@NonNull View itemView) {
            super(itemView);
            email = itemView.findViewById(R.id.text_member_email);
            dates = itemView.findViewById(R.id.text_member_dates);
        }
    }
}
