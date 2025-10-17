package com.example.sprintproject.views;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.BudgetsViewModel;

public class BudgetsView extends Fragment {
    private BudgetsViewModel viewModel;

    public BudgetsView() {
    }

    @Override
    public View onCreateView(
        LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.budgets_fragment, container, false);
        viewModel = new ViewModelProvider(this).get(BudgetsViewModel.class);
        Button createBudgetButton = view.findViewById(R.id.addBudgetButton);
        createBudgetButton.setOnClickListener(v -> {
            BudgetFormDialog budgetCreateForm = new BudgetFormDialog();
            budgetCreateForm.show(getParentFragmentManager(), "budgetCreateForm");
        });
        view.setOnClickListener(v -> {
            String budgetId = "4Y4LKvNm05HpdRECNW3U"; // TODO: get real id of listed budget
            viewModel.getBudgetWithProgress(budgetId)
                .observe(getViewLifecycleOwner(), budgetWithProgress -> {
                    if (budgetWithProgress != null) {
                        BudgetDetailsDialog detailsDialog =
                            new BudgetDetailsDialog(budgetWithProgress);
                        detailsDialog.show(getParentFragmentManager(), "budgetDetailsDialog");
                    }
                });
        });


        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

}