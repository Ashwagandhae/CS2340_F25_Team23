package com.example.sprintproject.views;

import android.content.Intent;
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
        Button plusButton = view.findViewById(R.id.addBudgetButton);
        plusButton.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), BudgetFormActivity.class);
            startActivity(intent);
        });
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

}