package com.example.sprintproject.views.dialogs;

import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sprintproject.R;
import com.example.sprintproject.models.Membership;
import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.models.objects.Expense;
import com.example.sprintproject.viewmodels.SavingsCirclesViewModel;
import com.example.sprintproject.views.adapters.MemberAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class GroupDetailsDialogFragment extends DialogFragment {
    private static final String ARG_GROUP_ID = "group_id";
    private SavingsCirclesViewModel viewModel;

    public static GroupDetailsDialogFragment newInstance(String groupId) {
        GroupDetailsDialogFragment f = new GroupDetailsDialogFragment();
        Bundle args = new Bundle();
        args.putString(ARG_GROUP_ID, groupId);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_group_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SavingsCirclesViewModel.class);

        String gid = getArguments() != null ? getArguments().getString(ARG_GROUP_ID) : null;
        if (gid == null) {
            return;
        }

        androidx.recyclerview.widget.RecyclerView rv = view.findViewById(R.id.recycler_members);
        MemberAdapter memberAdapter = new MemberAdapter();
        rv.setAdapter(memberAdapter);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        final java.util.Map<String, Double> contribMap = new java.util.HashMap<>();

        viewModel.getGroupMembers(gid)
            .observe(getViewLifecycleOwner(), (List<Membership> members) -> {
                final java.util.List<Membership> displayMembers = new java.util.ArrayList<>();
                if (members != null) {
                    displayMembers.addAll(members);
                }

                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("groups").document(gid).get()
                    .addOnSuccessListener(groupDoc -> {
                        AppDateManager.Group group = groupDoc.toObject(AppDateManager.Group.class);
                        String creatorEmail = group != null ? group.getCreatorEmail() : null;

                        if (creatorEmail != null) {
                            boolean found = false;
                            for (Membership mm : displayMembers) {
                                if (creatorEmail.equals(mm.getEmail())) {
                                    found = true;
                                    break;
                                }
                            }
                            if (!found) {
                                db.collection("users").whereEqualTo("email", creatorEmail).get()
                                    .addOnSuccessListener(qs -> {
                                        String creatorUid = null;
                                        if (qs != null && !qs.isEmpty()) {
                                            creatorUid = qs.getDocuments().get(0).getId();
                                        }
                                        Membership creatorMem = new Membership();
                                        creatorMem.setEmail(creatorEmail);
                                        creatorMem.setUserId(creatorUid);
                                        if (group != null) {
                                            creatorMem.setStartDate(group.getCreatedAt());
                                        }
                                        displayMembers.add(0, creatorMem);
                                        memberAdapter.setMembers(displayMembers);
                                        computeContributionsForMembers(displayMembers, contribMap,
                                            memberAdapter, gid);
                                    })
                                    .addOnFailureListener(e -> {
                                        Membership creatorMem = new Membership();
                                        creatorMem.setEmail(creatorEmail);
                                        creatorMem.setUserId(null);
                                        if (group != null) {
                                            creatorMem.setStartDate(group.getCreatedAt());
                                        }
                                        displayMembers.add(0, creatorMem);
                                        memberAdapter.setMembers(displayMembers);
                                        computeContributionsForMembers(displayMembers, contribMap,
                                            memberAdapter, gid);
                                    });
                            } else {
                                memberAdapter.setMembers(displayMembers);
                                computeContributionsForMembers(displayMembers, contribMap,
                                    memberAdapter, gid);
                            }
                        } else {
                            memberAdapter.setMembers(displayMembers);
                            computeContributionsForMembers(displayMembers, contribMap,
                                memberAdapter, gid);
                        }
                    })
                    .addOnFailureListener(e -> {
                        memberAdapter.setMembers(displayMembers);
                        computeContributionsForMembers(displayMembers, contribMap, memberAdapter,
                            gid);
                    });
            });

        EditText inputEmail = view.findViewById(R.id.input_invite_email);
        Button btnInvite = view.findViewById(R.id.button_send_invite);
        Button btnDelete = view.findViewById(R.id.button_delete_group);

        inputEmail.setVisibility(View.GONE);
        btnInvite.setVisibility(View.GONE);
        btnDelete.setVisibility(View.GONE);

        viewModel.getSendInviteResult().observe(getViewLifecycleOwner(), success -> {
            if (success == null) {
                return;
            }
            if (success) {
                Toast.makeText(getContext(), "Invitation sent", Toast.LENGTH_SHORT).show();
                inputEmail.setText("");
            } else {
                Toast.makeText(getContext(), "User not found, verify recipient email",
                        Toast.LENGTH_SHORT)
                    .show();
            }
        });

        viewModel.getDeleteResult().observe(getViewLifecycleOwner(), success -> {
            if (success == null) {
                return;
            }
            if (success) {
                Toast.makeText(getContext(), "Group deleted", Toast.LENGTH_SHORT).show();
                dismiss();
            } else {
                Toast.makeText(getContext(), "Failed to delete group", Toast.LENGTH_SHORT).show();
            }
        });

        onViewExtension(gid, view, memberAdapter);

    }

    private void onViewExtension(String gid, View view, MemberAdapter memberAdapter) {
        viewModel.getGroupDetails(gid)
            .observe(getViewLifecycleOwner(), (AppDateManager.Group g) -> {
                if (g == null) {
                    return;
                }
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

                java.util.Date created = g.getCreatedAt();
                if (created != null) {
                    long createdMs = created.getTime();
                    long windowDays = 30;
                    String freq = g.getFrequency();
                    if (freq != null && freq.equalsIgnoreCase("WEEKLY")) {
                        windowDays = 7;
                    } else if (freq != null && freq.equalsIgnoreCase("MONTHLY")) {
                        windowDays = 30;
                    }
                    java.util.Date startDate = created;
                    java.util.Date endDate =
                        new java.util.Date(createdMs + windowDays * 24L * 60L * 60L * 1000L);
                    CharSequence sStart =
                        android.text.format.DateFormat.format("yyyy-MM-dd", startDate);
                    CharSequence sEnd =
                        android.text.format.DateFormat.format("yyyy-MM-dd", endDate);
                    if (tStart != null) {
                        tStart.setText(String.format("Start: %s", sStart));
                    }
                    if (tEnd != null) {
                        tEnd.setText(String.format("End: %s", sEnd));
                    }
                } else {
                    if (tStart != null) {
                        tStart.setText("");
                    }
                    if (tEnd != null) {
                        tEnd.setText("");
                    }
                }

                try {
                    memberAdapter.setGoalAmount(g.getGoalAmount());
                } catch (Exception ignored) {
                }

                try {
                    memberAdapter.setOwnerEmail(g.getCreatorEmail());
                } catch (Exception ignored) {
                }

                String currentEmail = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? FirebaseAuth.getInstance().getCurrentUser().getEmail()
                    : null;
                EditText input = view.findViewById(R.id.input_invite_email);
                Button inviteBtn = view.findViewById(R.id.button_send_invite);
                Button deleteBtn = view.findViewById(R.id.button_delete_group);
                if (currentEmail != null && currentEmail.equals(g.getCreatorEmail())) {
                    input.setVisibility(View.VISIBLE);
                    inviteBtn.setVisibility(View.VISIBLE);

                    deleteBtn.setVisibility(View.VISIBLE);
                    deleteBtn.setOnClickListener(v2 -> viewModel.deleteGroup(gid));

                    inviteBtn.setOnClickListener(v -> {
                        String email =
                            input.getText() != null ? input.getText().toString().trim() : "";
                        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            Toast.makeText(getContext(), "Enter a valid email", Toast.LENGTH_SHORT)
                                .show();
                            return;
                        }
                        viewModel.sendInvitation(gid, email);
                    });
                } else {
                    input.setVisibility(View.GONE);
                    inviteBtn.setVisibility(View.GONE);
                    view.findViewById(R.id.button_delete_group).setVisibility(View.GONE);
                }
            });
    }

    private void computeContributionsForMembers(java.util.List<Membership> members,
                                                java.util.Map<String, Double> contribMap,
                                                MemberAdapter memberAdapter,
                                                String gid) {
        contribMap.clear();
        if (members == null || members.isEmpty()) {
            memberAdapter.setContributions(contribMap);
            return;
        }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        final java.util.concurrent.atomic.AtomicInteger pending =
            new java.util.concurrent.atomic.AtomicInteger(
                members.size());
        for (Membership m : members) {
            fetchContributionForMember(m, gid, contribMap, memberAdapter, db, pending);
        }
    }

    private void fetchContributionForMember(Membership m,
                                            String gid,
                                            java.util.Map<String, Double> contribMap,
                                            MemberAdapter memberAdapter,
                                            FirebaseFirestore db,
                                            java.util.concurrent.atomic.AtomicInteger pending) {
        String uid = m.getUserId();
        if (uid == null) {
            contribMap.put(uid, 0.0);
            if (pending.decrementAndGet() == 0) {
                memberAdapter.setContributions(contribMap);
            }
            return;
        }

        db.collection("users").document(uid).collection("expenses")
            .whereEqualTo("groupRef", gid)
            .get()
            .addOnSuccessListener(snap -> {
                double sum = 0.0;
                if (snap != null) {
                    for (DocumentSnapshot ds : snap.getDocuments()) {
                        Expense e = ds.toObject(Expense.class);
                        if (e != null && e.getAmount() != null) {
                            sum += e.getAmount();
                        }
                    }
                }
                contribMap.put(uid, sum);
                if (pending.decrementAndGet() == 0) {
                    memberAdapter.setContributions(contribMap);
                }
            })
            .addOnFailureListener(e -> {
                contribMap.put(uid, 0.0);
                if (pending.decrementAndGet() == 0) {
                    memberAdapter.setContributions(contribMap);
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
            DisplayMetrics dm = new DisplayMetrics();
            if (getActivity() != null) {
                getActivity().getWindowManager().getDefaultDisplay().getMetrics(dm);
                int width = (int) (dm.widthPixels * 0.90);
                dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
                dialog.getWindow().setBackgroundDrawable(
                    new ColorDrawable(getResources().getColor(R.color.colorBackground)));
            }
        }
    }
}