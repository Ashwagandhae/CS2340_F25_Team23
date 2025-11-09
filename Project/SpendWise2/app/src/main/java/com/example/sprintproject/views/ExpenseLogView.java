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
import com.example.sprintproject.adapters.ExpenseLogAdapter;
import com.example.sprintproject.dialogs.ExpenseFormDialog;
import com.example.sprintproject.viewmodels.ExpenseLogViewModel;

public class ExpenseLogView extends Fragment {
    private ExpenseLogViewModel viewModel;
    private ExpenseLogAdapter adapter;
    private RecyclerView recyclerView;

    public ExpenseLogView() {
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.expense_log_fragment, container, false);
        Button createExpenseButton = view.findViewById(R.id.addExpenseButton);
        createExpenseButton.setOnClickListener(v -> {
            ExpenseFormDialog expenseCreateForm = new ExpenseFormDialog();
            expenseCreateForm.show(getParentFragmentManager(), "expenseCreateForm");
        });

        // RecyclerView
        recyclerView = view.findViewById(R.id.expenseLogRecycler); // ID trong XML của bạn
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ExpenseLogAdapter();
        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(ExpenseLogViewModel.class);

        viewModel.getExpense().observe(getViewLifecycleOwner(), items -> {
            if (adapter != null) {
                adapter.submitList(items);

                if (items != null && !items.isEmpty() && recyclerView != null) {
                    if (!recyclerView.canScrollVertically(-1)) {
                        recyclerView.scrollToPosition(0);
                    }
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        recyclerView.setAdapter(null);
        recyclerView = null;
        adapter = null;
    }
}