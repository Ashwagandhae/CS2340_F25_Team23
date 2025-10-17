package com.example.sprintproject.views;

import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;

import com.example.sprintproject.R;
import com.example.sprintproject.views.FormDialog;
import com.example.sprintproject.viewmodels.BudgetsViewModel;
import androidx.lifecycle.ViewModelProvider;

public class BudgetFormDialog extends FormDialog {

    private EditText nameInput, amountInput, startDateInput;
    private Spinner categoryInput, frequencyInput;

    @Override
    protected int getLayoutResourceId() {
        return R.layout.budget_create_dialog;
    }

    @Override
    protected int getSaveButtonId() {
        return R.id.save;
    }

    @Override
    protected void bindViews(View view) {
        nameInput = view.findViewById(R.id.name);
        amountInput = view.findViewById(R.id.totalAmount);
        categoryInput = view.findViewById(R.id.category);
        frequencyInput = view.findViewById(R.id.frequency);
        startDateInput = view.findViewById(R.id.startDate);
    }

    @Override
    protected boolean validateInputs() {
        return !nameInput.getText().toString().trim().isEmpty()
                && !amountInput.getText().toString().trim().isEmpty()
                && !categoryInput.getSelectedItem().toString().isEmpty()
                && !frequencyInput.getSelectedItem().toString().isEmpty()
                && !startDateInput.getText().toString().trim().isEmpty();
    }

    @Override
    protected void onSave() {
        String name = nameInput.getText().toString().trim();
        double amount = Double.parseDouble(amountInput.getText().toString().trim());
        String category = categoryInput.getSelectedItem().toString();
        String frequency = frequencyInput.getSelectedItem().toString();
        String startDate = startDateInput.getText().toString().trim();


        BudgetsViewModel viewModel = new ViewModelProvider(requireActivity()).get(BudgetsViewModel.class);
        viewModel.addBudget(name, amount, category, frequency, startDate);

    }
}