package com.example.sprintproject.views;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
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

            viewModel.getUserGroups().observe(getViewLifecycleOwner(), groups -> {
                adapter.setGroups(groups);
            });

            adapter.setOnItemClickListener(group -> {
                if (group == null || group.getId() == null) return;
                android.content.Intent i = new android.content.Intent(getContext(), GroupDetailsActivity.class);
                i.putExtra(GroupDetailsActivity.EXTRA_GROUP_ID, group.getId());
                startActivity(i);
            });
        }
    }

}