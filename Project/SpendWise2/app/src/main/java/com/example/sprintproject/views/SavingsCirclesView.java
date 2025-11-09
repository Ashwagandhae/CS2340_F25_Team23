package com.example.sprintproject.views;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.adapters.GroupAdapter;
import com.example.sprintproject.adapters.InvitationAdapter;
import com.example.sprintproject.dialogs.GroupDetailsDialogFragment;
import com.example.sprintproject.objects.Invitation;
import com.example.sprintproject.viewmodels.SavingsCirclesViewModel;

public class SavingsCirclesView extends Fragment {
    private SavingsCirclesViewModel viewModel;

    public SavingsCirclesView() {
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.savings_circles_fragment, container, false);
        viewModel = new ViewModelProvider(this).get(SavingsCirclesViewModel.class);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Open CreateGroupActivity when user taps the create button
        View createBtn = view.findViewById(R.id.button_create_group);
        if (createBtn != null) {
            createBtn.setOnClickListener(v -> {
                startActivity(new android.content.Intent(getContext(), CreateGroupActivity.class));
            });
        }

        androidx.recyclerview.widget.RecyclerView rv = view.findViewById(R.id.groups_recycler_view);
        if (rv != null) {
            final GroupAdapter adapter = new GroupAdapter();
            rv.setAdapter(adapter);
            rv.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));

            adapter.setOnItemClickListener(group -> {
                // open dialog
                String gid = group.getId();
                if (gid != null) {
                    GroupDetailsDialogFragment dialog = GroupDetailsDialogFragment.newInstance(gid);
                    dialog.show(getParentFragmentManager(), "group_details");
                }
            });

            viewModel.getUserGroups().observe(getViewLifecycleOwner(), groups -> {
                adapter.setGroups(groups);
            });
        }

        // Invitations list
        androidx.recyclerview.widget.RecyclerView invRv = view.findViewById(R.id.invitations_recycler_view);
        final android.view.View invEmpty = view.findViewById(R.id.invitations_empty);
        if (invRv != null) {
            final InvitationAdapter invAdapter = new InvitationAdapter();
            invRv.setAdapter(invAdapter);
            invRv.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));

            invAdapter.setListener(new InvitationAdapter.Listener() {
                @Override
                public void onAccept(Invitation invitation) {
                    // call ViewModel to accept (requires groupId and invitation id)
                    viewModel.acceptInvitation(invitation.getGroupId(), invitation.getId());
                }

                @Override
                public void onDecline(Invitation invitation) {
                    viewModel.declineInvitation(invitation.getGroupId(), invitation.getId());
                }
            });

            viewModel.getInvitations().observe(getViewLifecycleOwner(), invitations -> {
                boolean empty = (invitations == null || invitations.isEmpty());
                if (invEmpty != null)
                    invEmpty.setVisibility(empty ? android.view.View.VISIBLE : android.view.View.GONE);
                invRv.setVisibility(empty ? android.view.View.GONE : android.view.View.VISIBLE);
                invAdapter.setInvitations(invitations);
            });
        }
    }

}