package com.example.sprintproject.views;

import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sprintproject.R;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.sprintproject.models.Group;
import com.example.sprintproject.models.Expense;
import com.example.sprintproject.models.Membership;
import com.example.sprintproject.viewmodels.SavingsCirclesViewModel;

import java.util.List;

public class GroupDetailsDialogFragment extends DialogFragment {
    private static final String ARG_GROUP_ID = "group_id";

    public static GroupDetailsDialogFragment newInstance(String groupId) {
        GroupDetailsDialogFragment f = new GroupDetailsDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_GROUP_ID, groupId);
        f.setArguments(args);
        return f;
    }

    private SavingsCirclesViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.dialog_group_details, container, false);
        return v;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SavingsCirclesViewModel.class);

        String gid = getArguments() != null ? getArguments().getString(ARG_GROUP_ID) : null;
        if (gid == null)
            return;

        // wire members recycler
        androidx.recyclerview.widget.RecyclerView rv = view.findViewById(R.id.recycler_members);
        MemberAdapter memberAdapter = new MemberAdapter();
        rv.setAdapter(memberAdapter);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        // We'll query each member's expenses (users/{uid}/expenses) where groupRef ==
        // gid and compute a contribution sum (sum of amounts) per member. Store in a
        // map and provide to adapter.
        final java.util.Map<String, Double> contribMap = new java.util.HashMap<>();

        viewModel.getGroupMembers(gid).observe(getViewLifecycleOwner(), (List<Membership> members) -> {
            memberAdapter.setMembers(members);
            // reset map
            contribMap.clear();
            if (members == null || members.isEmpty()) {
                memberAdapter.setContributions(contribMap);
                return;
            }
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            final int[] pending = new int[] { members.size() };
            for (Membership m : members) {
                String uid = m.getUserId();
                if (uid == null) {
                    pending[0]--;
                    continue;
                }
                db.collection("users").document(uid).collection("expenses")
                        .whereEqualTo("groupRef", gid)
                        .get()
                        .addOnSuccessListener(snap -> {
                            double sum = 0.0;
                            if (snap != null) {
                                for (com.google.firebase.firestore.DocumentSnapshot ds : snap.getDocuments()) {
                                    Expense e = ds.toObject(Expense.class);
                                    if (e != null && e.getAmount() != null) {
                                        sum += e.getAmount();
                                    }
                                }
                            }
                            contribMap.put(uid, sum);
                            pending[0]--;
                            if (pending[0] == 0) {
                                memberAdapter.setContributions(contribMap);
                            }
                        })
                        .addOnFailureListener(e -> {
                            contribMap.put(uid, 0.0);
                            pending[0]--;
                            if (pending[0] == 0) {
                                memberAdapter.setContributions(contribMap);
                            }
                        });
            }
        });

        // Invite UI
        EditText inputEmail = view.findViewById(R.id.input_invite_email);
        Button btnInvite = view.findViewById(R.id.button_send_invite);
        Button btnDelete = view.findViewById(R.id.button_delete_group);

        // Hide invite and delete controls by default until we verify creator
        inputEmail.setVisibility(View.GONE);
        btnInvite.setVisibility(View.GONE);
        btnDelete.setVisibility(View.GONE);

        // Observe send result to provide user feedback
        viewModel.getSendInviteResult().observe(getViewLifecycleOwner(), success -> {
            if (success == null)
                return;
            if (success) {
                Toast.makeText(getContext(), "Invitation sent", Toast.LENGTH_SHORT).show();
                inputEmail.setText("");
            } else {
                Toast.makeText(getContext(), "Failed to send invitation", Toast.LENGTH_SHORT).show();
            }
        });

        // Observe delete result to provide user feedback and close dialog on success
        viewModel.getDeleteResult().observe(getViewLifecycleOwner(), success -> {
            if (success == null)
                return;
            if (success) {
                Toast.makeText(getContext(), "Group deleted", Toast.LENGTH_SHORT).show();
                dismiss();
            } else {
                Toast.makeText(getContext(), "Failed to delete group", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getGroupDetails(gid).observe(getViewLifecycleOwner(), (Group g) -> {
            if (g == null)
                return;
            android.widget.TextView tTitle = view.findViewById(R.id.text_group_title);
            android.widget.TextView tChallenge = view.findViewById(R.id.text_challenge_title);
            android.widget.TextView tGoal = view.findViewById(R.id.text_goal_amount);
            android.widget.TextView tFreq = view.findViewById(R.id.text_frequency);
            android.widget.TextView tNotes = view.findViewById(R.id.text_notes);
            android.widget.TextView tStart = view.findViewById(R.id.text_start_date);
            android.widget.TextView tEnd = view.findViewById(R.id.text_end_date);

            tTitle.setText(g.getGroupName());
            tChallenge.setText(g.getChallengeTitle() != null ? g.getChallengeTitle() : "");
            tGoal.setText(String.format("Goal: %.2f", g.getGoalAmount()));
            tFreq.setText(g.getFrequency() != null ? g.getFrequency() : "");
            tNotes.setText(g.getNotes() != null ? g.getNotes() : "");

            // Compute and show the group's active window (start = createdAt, end =
            // createdAt + window)
            java.util.Date created = g.getCreatedAt();
            if (created != null) {
                long createdMs = created.getTime();
                long windowDays = 30; // default monthly
                String freq = g.getFrequency();
                if (freq != null && freq.equalsIgnoreCase("WEEKLY")) {
                    windowDays = 7;
                } else if (freq != null && freq.equalsIgnoreCase("MONTHLY")) {
                    windowDays = 30;
                }
                java.util.Date startDate = created;
                java.util.Date endDate = new java.util.Date(createdMs + windowDays * 24L * 60L * 60L * 1000L);
                CharSequence sStart = android.text.format.DateFormat.format("yyyy-MM-dd", startDate);
                CharSequence sEnd = android.text.format.DateFormat.format("yyyy-MM-dd", endDate);
                if (tStart != null)
                    tStart.setText(String.format("Start: %s", sStart));
                if (tEnd != null)
                    tEnd.setText(String.format("End: %s", sEnd));
            } else {
                if (tStart != null)
                    tStart.setText("");
                if (tEnd != null)
                    tEnd.setText("");
            }

            // supply goal amount to member adapter so it can display "count | goal"
            try {
                memberAdapter.setGoalAmount(g.getGoalAmount());
            } catch (Exception ignored) {
            }

            // Show invite UI only if current user is the group's creator
            String currentEmail = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? FirebaseAuth.getInstance().getCurrentUser().getEmail()
                    : null;
            EditText input = view.findViewById(R.id.input_invite_email);
            Button inviteBtn = view.findViewById(R.id.button_send_invite);
            Button deleteBtn = view.findViewById(R.id.button_delete_group);
            if (currentEmail != null && currentEmail.equals(g.getCreatorEmail())) {
                input.setVisibility(View.VISIBLE);
                inviteBtn.setVisibility(View.VISIBLE);

                // Creator-only delete control
                deleteBtn.setVisibility(View.VISIBLE);
                deleteBtn.setOnClickListener(v2 -> {
                    // Call viewmodel to delete the group for everyone
                    viewModel.deleteGroup(gid);
                });

                inviteBtn.setOnClickListener(v -> {
                    String email = input.getText() != null ? input.getText().toString().trim() : "";
                    if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        Toast.makeText(getContext(), "Enter a valid email", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Call ViewModel to send invitation
                    viewModel.sendInvitation(gid, email);
                });
            } else {
                input.setVisibility(View.GONE);
                inviteBtn.setVisibility(View.GONE);
                // hide delete for non-creators
                view.findViewById(R.id.button_delete_group).setVisibility(View.GONE);
            }
        });
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog d = super.onCreateDialog(savedInstanceState);
        d.setCanceledOnTouchOutside(true);
        setCancelable(true);
        return d;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            // Make dialog width 90% of screen width for a wider appearance
            DisplayMetrics dm = new DisplayMetrics();
            if (getActivity() != null) {
                getActivity().getWindowManager().getDefaultDisplay().getMetrics(dm);
                int width = (int) (dm.widthPixels * 0.90);
                dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                // Also set the window background to colorBackground to avoid default white
                // edges
                dialog.getWindow()
                        .setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.colorBackground)));
            }
        }
    }
}
