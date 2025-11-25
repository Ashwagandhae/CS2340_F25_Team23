package com.example.sprintproject.views.dialogs;

import android.app.DatePickerDialog;
import android.icu.text.SimpleDateFormat;
import android.view.View;
import android.widget.AdapterView;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.models.objects.Budget;
import com.example.sprintproject.viewmodels.BudgetsViewModel;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class BudgetFormDialog extends FormDialog {

    private EditText nameInput;
    private EditText startDateInput;
    private EditText amountInput;
    private Spinner categoryInput;
    private Spinner frequencyInput;

    private Date calculatedStartDate;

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

        // Make the date field non-editable by keyboard and open a date picker on click
        startDateInput.setFocusable(false);
        startDateInput.setClickable(true);
        startDateInput.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            if (calculatedStartDate != null) {
                c.setTime(calculatedStartDate);
            }
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog picker =
                new DatePickerDialog(requireContext(), new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int selectedYear, int selectedMonth,
                                          int selectedDay) {
                        Calendar sel = Calendar.getInstance();
                        sel.set(Calendar.YEAR, selectedYear);
                        sel.set(Calendar.MONTH, selectedMonth);
                        sel.set(Calendar.DAY_OF_MONTH, selectedDay);
                        calculatedStartDate = sel.getTime();
                        String formatted = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(
                            calculatedStartDate);
                        startDateInput.setText(formatted);
                    }
                }, year, month, day);
            picker.show();
        });

        frequencyInput.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String freqStr = frequencyInput.getSelectedItem().toString();
                Budget.Frequency freqEnum = Budget.Frequency.fromString(freqStr);

                calculatedStartDate = AppDateManager.getInstance().getBudgetStartDate(freqEnum);
                String formattedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    .format(calculatedStartDate);
                startDateInput.setText(formattedDate);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    @Override
    protected boolean validateInputs() {
        String amountStr = amountInput.getText().toString().trim();
        boolean isFilled = !nameInput.getText().toString().trim().isEmpty()
            && !amountStr.isEmpty()
            && !categoryInput.getSelectedItem().toString().isEmpty()
            && !frequencyInput.getSelectedItem().toString().isEmpty()
            && calculatedStartDate != null;

        boolean isPositive = false;
        try {
            double amount = Double.parseDouble(amountStr);
            isPositive = amount > 0;
        } catch (NumberFormatException e) {
            isPositive = false;
        }

        if (!isFilled) {
            Toast.makeText(requireContext(), "Please fill in all fields",
                Toast.LENGTH_SHORT).show();
        } else if (!isPositive) {
            Toast.makeText(requireContext(), "Budget amount must be a positive number",
                Toast.LENGTH_SHORT).show();
        }

        return isFilled && isPositive;
    }

    @Override
    protected void onSave() {
        String name = nameInput.getText().toString().trim();
        double amount = Double.parseDouble(amountInput.getText().toString().trim());
        String category = categoryInput.getSelectedItem().toString();
        String frequency = frequencyInput.getSelectedItem().toString();

        BudgetsViewModel viewModel = new ViewModelProvider(requireActivity())
            .get(BudgetsViewModel.class);
        Budget budget = new Budget(name, amount, category, frequency, calculatedStartDate);
        viewModel.addBudget(budget).observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                dismiss();
            } else {
                Toast.makeText(requireContext(), "Failed to save budget",
                    Toast.LENGTH_SHORT).show();
            }
        });
    }
}