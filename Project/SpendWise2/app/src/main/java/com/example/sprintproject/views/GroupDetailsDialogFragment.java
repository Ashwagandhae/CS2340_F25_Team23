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
import com.example.sprintproject.models.Group;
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

        viewModel.getGroupMembers(gid).observe(getViewLifecycleOwner(), (List<Membership> members) -> {
            memberAdapter.setMembers(members);
        });

        // Invite UI
        EditText inputEmail = view.findViewById(R.id.input_invite_email);
        Button btnInvite = view.findViewById(R.id.button_send_invite);

        // Hide invite controls by default until we verify creator
        inputEmail.setVisibility(View.GONE);
        btnInvite.setVisibility(View.GONE);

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

        viewModel.getGroupDetails(gid).observe(getViewLifecycleOwner(), (Group g) -> {
            if (g == null)
                return;
            android.widget.TextView tTitle = view.findViewById(R.id.text_group_title);
            android.widget.TextView tChallenge = view.findViewById(R.id.text_challenge_title);
            android.widget.TextView tGoal = view.findViewById(R.id.text_goal_amount);
            android.widget.TextView tFreq = view.findViewById(R.id.text_frequency);
            android.widget.TextView tNotes = view.findViewById(R.id.text_notes);

            tTitle.setText(g.getGroupName());
            tChallenge.setText(g.getChallengeTitle() != null ? g.getChallengeTitle() : "");
            tGoal.setText(String.format("Goal: %.2f", g.getGoalAmount()));
            tFreq.setText(g.getFrequency() != null ? g.getFrequency() : "");
            tNotes.setText(g.getNotes() != null ? g.getNotes() : "");

            // Show invite UI only if current user is the group's creator
            String currentEmail = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? FirebaseAuth.getInstance().getCurrentUser().getEmail()
                    : null;
            EditText input = view.findViewById(R.id.input_invite_email);
            Button inviteBtn = view.findViewById(R.id.button_send_invite);
            if (currentEmail != null && currentEmail.equals(g.getCreatorEmail())) {
                input.setVisibility(View.VISIBLE);
                inviteBtn.setVisibility(View.VISIBLE);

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
