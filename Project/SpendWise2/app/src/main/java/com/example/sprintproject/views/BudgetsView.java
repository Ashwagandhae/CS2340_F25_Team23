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
import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.models.objects.Expense;
import com.example.sprintproject.viewmodels.BudgetsViewModel;
import com.example.sprintproject.views.adapters.BudgetsAdapter;
import com.example.sprintproject.views.adapters.GroupsAdapter;
import com.example.sprintproject.views.dialogs.BudgetDetailsDialog;
import com.example.sprintproject.views.dialogs.BudgetFormDialog;
import com.example.sprintproject.views.dialogs.TwoOfThreeDialog;

import java.util.List;

public class BudgetsView extends Fragment {
    private BudgetsViewModel viewModel;

    public BudgetsView() {
        /* empty constructor, only set variables onCreateView */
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

                @Override
                public void onTwoOfThreeClick(BudgetWithProgress budget) {
                    TwoOfThreeDialog dialog = new TwoOfThreeDialog(budget);
                    dialog.show(getParentFragmentManager(), "twoOfThreeDialog");
                }
            });

        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        viewModel.getBudgetsWithProgress().observe(getViewLifecycleOwner(), adapter::setBudgets);

        androidx.recyclerview.widget.RecyclerView groupsRv =
            view.findViewById(R.id.groupsRecyclerView);
        GroupsAdapter groupsAdapter = new GroupsAdapter();
        groupsRv.setAdapter(groupsAdapter);
        groupsRv.setLayoutManager(new LinearLayoutManager(getContext()));

        com.example.sprintproject.viewmodels.SavingsCirclesViewModel scVm =
            new ViewModelProvider(this)
                .get(com.example.sprintproject.viewmodels.SavingsCirclesViewModel.class);
        com.example.sprintproject.viewmodels.ExpenseLogViewModel expVm =
            new ViewModelProvider(requireActivity())
                .get(com.example.sprintproject.viewmodels.ExpenseLogViewModel.class);

        final java.util.List<AppDateManager.Group> latestGroups = new java.util.ArrayList<>();
        final java.util.List<Expense> latestExpenses = new java.util.ArrayList<>();

        java.util.function.Supplier<Void> recompute = () -> {
            java.util.List<com.example.sprintproject.models.GroupProgress> out =
                new java.util.ArrayList<>();
            for (AppDateManager.Group g : latestGroups) {
                double sum = 0.0;
                for (Expense e : latestExpenses) {
                    if (e != null && e.getGroupRef() != null && e.getGroupRef().equals(g.getId())) {
                        Double a = e.getAmount();
                        if (a != null) {
                            sum += a;
                        }
                    }
                }
                double fraction = 0.0;
                double goal = g.getGoalAmount();
                if (goal > 0.0) {
                    fraction = Math.min(1.0, sum / goal);
                }
                out.add(new com.example.sprintproject.models.GroupProgress(g, sum, fraction));
            }
            groupsAdapter.setGroups(out);
            return null;
        };

        scVm.getUserGroups().observe(getViewLifecycleOwner(), groups -> {
            latestGroups.clear();
            if (groups != null) {
                latestGroups.addAll(groups);
            }
            recompute.get();
        });

        expVm.getExpense().observe(getViewLifecycleOwner(), expenses -> {
            latestExpenses.clear();
            if (expenses != null) {
                latestExpenses.addAll(expenses);
            }
            recompute.get();
        });

        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    public BudgetsViewModel getViewModel() {
        return viewModel;
    }

}