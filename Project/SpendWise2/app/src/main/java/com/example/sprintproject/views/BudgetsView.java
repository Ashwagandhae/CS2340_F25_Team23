package com.example.sprintproject.views;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.BudgetsViewModel;

import java.util.List;

public class            BudgetsView extends Fragment {
    private BudgetsViewModel viewModel;

    public BudgetsView() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.budgets_fragment, container, false);
        viewModel = new ViewModelProvider(this).get(BudgetsViewModel.class);

        Button createBudgetButton = view.findViewById(R.id.addBudgetButton);
        createBudgetButton.setOnClickListener(v -> {
            BudgetFormDialog budgetCreateForm = new BudgetFormDialog();
            budgetCreateForm.show(getParentFragmentManager(), "budgetCreateForm");
        });

        RecyclerView recyclerView = view.findViewById(R.id.budgetsRecyclerView);
        BudgetsAdapter adapter = new BudgetsAdapter(List.of(), budget -> {
            BudgetDetailsDialog detailsDialog = new BudgetDetailsDialog(budget);
            detailsDialog.show(getParentFragmentManager(), "budgetDetailsDialog");
        });
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Observe budgets with progress
        viewModel.getBudgetsWithProgress().observe(getViewLifecycleOwner(), budgets -> {
            // Sort newest first (assuming Budget has creation date)
            budgets.sort(
                (b1, b2) -> b2.getBudget().getStartDate().compareTo(b1.getBudget().getStartDate()));
            adapter.setBudgets(budgets);
        });

        return view;
    }


    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

}