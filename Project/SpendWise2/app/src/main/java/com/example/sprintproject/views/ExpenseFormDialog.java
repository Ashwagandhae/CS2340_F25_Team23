package com.example.sprintproject.views;

import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.models.Expense;
import com.example.sprintproject.viewmodels.ExpenseLogViewModel;

import java.util.Date;
import java.util.Locale;

public class ExpenseFormDialog extends FormDialog {
    private EditText nameEditText;
    private EditText amountEditText;
    private Spinner categorySpinner;
    private EditText notesEditText;

    private EditText dateEditText;

    private Date chosenDate = new Date();

    @Override
    protected int getLayoutResourceId() {
        return R.layout.activity_expense_form;
    }

    @Override
    protected int getSaveButtonId() {
        return R.id.saveExpense;
    }

    @Override
    protected void bindViews(View view) {
        nameEditText = view.findViewById(R.id.name);
        amountEditText = view.findViewById(R.id.totalAmount);
        categorySpinner = view.findViewById(R.id.category);
        notesEditText = view.findViewById(R.id.noteEditText);
        dateEditText = view.findViewById(R.id.expensedate);

        // 2) Show an initial date in the box (today to start)
        dateEditText.setText(android.text.format.DateFormat.format("yyyy-MM-dd", chosenDate));

        dateEditText.setOnClickListener(v -> {
            com.google.android.material.datepicker.MaterialDatePicker<Long> picker =
                com.google.android.material.datepicker.MaterialDatePicker.Builder
                    .datePicker()
                    .setTitleText("Select expense date")
                    .setSelection(chosenDate.getTime())  // start at whatever is in chosenDate
                    .build();

            picker.addOnPositiveButtonClickListener(selection -> {
                Date picked = new Date(selection);
                Date today = new Date();
                if (picked.after(today)) {
                    Toast.makeText(requireContext(), "Date cannot be in future", Toast.LENGTH_SHORT)
                        .show();
                    return;
                }
                chosenDate = picked;
                dateEditText.setText(
                    android.text.format.DateFormat.format("yyyy-MM-dd", chosenDate));
            });
            picker.show(getParentFragmentManager(), "expense_date_picker");
        });

    }

    @Override
    protected boolean validateInputs() {
        if (TextUtils.isEmpty(nameEditText.getText()) ||
            TextUtils.isEmpty(amountEditText.getEditableText())
        ) {
            Toast.makeText(requireContext(), "Please fill all required fields", Toast.LENGTH_SHORT)
                .show();
            return false;
        }
        try {
            double amount = Double.parseDouble(amountEditText.getText().toString());
            if (amount <= 0) {
                Toast.makeText(requireContext(), "Amount must be greater than zero",
                    Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            // This catches cases where the user enters text like "abc" in the amount field.
            Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT)
                .show();
            return false;
        }
        if (chosenDate == null) {
            Toast.makeText(requireContext(), "Please choose a date", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    @Override
    protected void onSave() {
        String name = nameEditText.getText().toString().trim();
        String amountS = amountEditText.getText().toString().trim();
        String category =
            categorySpinner.getSelectedItem().toString().trim().toUpperCase(Locale.ROOT);
        String notes = notesEditText.getText().toString().trim();

        double amount = Double.parseDouble(amountS);

        Expense expense = new Expense(name, amount, category, notes, chosenDate, null);
        ExpenseLogViewModel viewModel =
            new ViewModelProvider(requireActivity()).get(ExpenseLogViewModel.class);

        viewModel.findBudgetRefForExpense(expense)
            .observe(this, budgetRef -> {  // <-- fragment itself as LifecycleOwner
                if (!isAdded()) {
                    return;     // still check if fragment is attached
                }

                if (budgetRef == null) {
                    Toast.makeText(getContext(),
                        "No matching active budget found for category " + expense.getCategory(),
                        Toast.LENGTH_SHORT).show();
                    return;
                }

                expense.setBudgetRef(budgetRef);

                viewModel.addExpense(expense)
                    .observe(this, success -> {  // <-- use fragment itself again
                        if (!isAdded()) {
                            return;
                        }

                        if (Boolean.TRUE.equals(success)) {
                            Toast.makeText(getContext(), "Expense saved", Toast.LENGTH_SHORT)
                                .show();
                            dismiss();
                        } else {
                            Toast.makeText(getContext(), "Failed to save expense",
                                    Toast.LENGTH_SHORT)
                                .show();
                        }
                    });
            });

    }


}

