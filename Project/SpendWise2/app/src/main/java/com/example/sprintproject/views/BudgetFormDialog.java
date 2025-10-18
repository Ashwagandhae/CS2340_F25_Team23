package com.example.sprintproject.views;

import android.icu.text.SimpleDateFormat;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.Spinner;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.views.FormDialog;
import com.example.sprintproject.viewmodels.BudgetsViewModel;

import androidx.lifecycle.ViewModelProvider;

import java.util.Date;
import java.util.Locale;

public class BudgetFormDialog extends FormDialog {

    private EditText nameInput, amountInput, startDateInput;
    private Spinner categoryInput, frequencyInput;

    private Date calculatedStartDate; // Store the actual Date object

    @Override
    protected int getLayoutResourceId() {
        return R.layout.budget_create_dialog;
    }

    @Override
    protected int getSaveButtonId() {
        return R.id.Create;
    }

    @Override
    protected void bindViews(View view) {
        nameInput = view.findViewById(R.id.name);
        amountInput = view.findViewById(R.id.totalAmount);
        categoryInput = view.findViewById(R.id.category);
        frequencyInput = view.findViewById(R.id.frequency);
        startDateInput = view.findViewById(R.id.startDate);

        frequencyInput.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String freqStr = frequencyInput.getSelectedItem().toString();
                Budget.Frequency freqEnum = Budget.Frequency.fromString(freqStr);

                calculatedStartDate = AppDateManager.getInstance().getBudgetStartDate(freqEnum);
                String formattedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calculatedStartDate);
                startDateInput.setText(formattedDate);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    @Override
    protected boolean validateInputs() {
        boolean result = !nameInput.getText().toString().trim().isEmpty()
                && !amountInput.getText().toString().trim().isEmpty()
                && !categoryInput.getSelectedItem().toString().isEmpty()
                && !frequencyInput.getSelectedItem().toString().isEmpty()
                && calculatedStartDate != null;
        return result && (Integer.parseInt(amountInput.getText().toString()) >= 0);
    }

    @Override
    protected void onSave() {
        String name = nameInput.getText().toString().trim();
        double amount = Double.parseDouble(amountInput.getText().toString().trim());
        String category = categoryInput.getSelectedItem().toString();
        String frequency = frequencyInput.getSelectedItem().toString();

        BudgetsViewModel viewModel = new ViewModelProvider(requireActivity()).get(BudgetsViewModel.class);
        Budget budget = new Budget(name, amount, category, frequency, calculatedStartDate);
        viewModel.addBudget(budget);
    }
}