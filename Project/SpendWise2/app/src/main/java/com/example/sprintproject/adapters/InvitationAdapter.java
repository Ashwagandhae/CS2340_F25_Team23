package com.example.sprintproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Invitation;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter showing invitations with accept/decline actions.
 */
public class InvitationAdapter extends RecyclerView.Adapter<InvitationAdapter.VH> {

    private List<Invitation> invitations = new ArrayList<>();
    private Listener listener;

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void setInvitations(List<Invitation> list) {
        this.invitations = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_invitation, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Invitation inv = invitations.get(position);

        // show inviter email (sender)
        holder.sender.setText(inv.getInviterEmail() != null ? inv.getInviterEmail() : "");

        // show placeholder while fetching group title
        holder.groupName.setText("Loading...");
        holder.groupName.setTag(inv.getGroupId());

        if (inv.getGroupId() != null) {
            FirebaseFirestore.getInstance().collection("groups").document(inv.getGroupId()).get()
                .addOnSuccessListener(doc -> {
                    AppDateManager.Group g = doc.toObject(AppDateManager.Group.class);
                    String tag = (String) holder.groupName.getTag();
                    if (tag != null && tag.equals(inv.getGroupId())) {
                        if (g != null && g.getGroupName() != null && !g.getGroupName().isEmpty()) {
                            holder.groupName.setText(g.getGroupName());
                        } else {
                            holder.groupName.setText("(no title)");
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // fallback to id
                    holder.groupName.setText(inv.getGroupId());
                });
        } else {
            holder.groupName.setText("(no group)");
        }

        holder.btnAccept.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAccept(inv);
            }
        });

        holder.btnDecline.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDecline(inv);
            }
        });
    }

    @Override
    public int getItemCount() {
        return invitations.size();
    }

    public interface Listener {
        void onAccept(Invitation invitation);

        void onDecline(Invitation invitation);
    }

    static class VH extends RecyclerView.ViewHolder {
        private TextView groupName;
        private TextView sender;
        private Button btnAccept;
        private Button btnDecline;

        VH(@NonNull View itemView) {
            super(itemView);
            groupName = itemView.findViewById(R.id.text_invitation_group);
            sender = itemView.findViewById(R.id.text_invitation_sender);
            btnAccept = itemView.findViewById(R.id.button_accept);
            btnDecline = itemView.findViewById(R.id.button_decline);
        }
    }
}
