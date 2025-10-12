package com.example.sprintproject.views;

import android.content.Intent;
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
import com.example.sprintproject.adapter.ExpenseLogAdapter;
import com.example.sprintproject.viewmodels.ExpenseLogViewModel;

public class ExpenseLogView extends Fragment {
    private ExpenseLogViewModel viewModel;
    private ExpenseLogAdapter adapter;

    public ExpenseLogView() {
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.expense_log_fragment, container, false);
        viewModel = new ViewModelProvider(this).get(ExpenseLogViewModel.class);
        Button plusButton = view.findViewById(R.id.addExpenseButton);
        plusButton.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), ExpenseFormActivity.class);
            startActivity(intent);
        });
        return view;

    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        RecyclerView rv = view.findViewById(R.id.expenseLogRecycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ExpenseLogAdapter();
        rv.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ExpenseLogViewModel.class);
        viewModel.expenses().observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items); // boom, UI tự cập nhật
        });
    }

}