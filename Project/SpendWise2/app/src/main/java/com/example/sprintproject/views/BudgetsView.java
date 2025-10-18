package com.example.sprintproject.views;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.BudgetWithProgress;
import com.example.sprintproject.viewmodels.BudgetsViewModel;

import java.util.List;

public class BudgetsView extends Fragment {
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
        BudgetsAdapter adapter = new BudgetsAdapter(
                List.of(),
                new BudgetsAdapter.OnBudgetClickListener() {
                    @Override
                    public void onBudgetClick(BudgetWithProgress budget) {
                        BudgetDetailsDialog detailsDialog = new BudgetDetailsDialog(budget);
                        detailsDialog.show(getParentFragmentManager(), "budgetDetailsDialog");
                    }

                    @Override
                    public void onBudgetDelete(String budgetId) {
                        viewModel.deleteBudget(budgetId)
                                .observe(getViewLifecycleOwner(), success -> {
                                    if (Boolean.FALSE.equals(success)) {
                                        Toast.makeText(getContext(),
                                                "Failed to delete budget",
                                                Toast.LENGTH_SHORT).show();

                                    }
                                });
                    }
                }

                @Override
                public void onBudgetDelete(String budgetId) {
                    viewModel.deleteBudget(budgetId).observe(getViewLifecycleOwner(), success -> {
                        if (Boolean.TRUE.equals(success)) {
                            // If using snapshot listener, no need to manually refresh
                        } else {
                            Toast.makeText(getContext(), "Failed to delete budget",
                                Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        );


        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Observe budgets with progress
        // Sort newest first (assuming Budget has creation date)
        viewModel.getBudgetsWithProgress().observe(getViewLifecycleOwner(), adapter::setBudgets);

        return view;
    }


    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }


}