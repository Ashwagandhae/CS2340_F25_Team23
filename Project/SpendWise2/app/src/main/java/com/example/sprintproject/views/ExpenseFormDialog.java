package com.example.sprintproject.views;

import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.objects.Expense;
import com.example.sprintproject.objects.AppDateManager;
import com.example.sprintproject.objects.Budget;
import com.example.sprintproject.viewmodels.ExpenseLogViewModel;

import java.util.Date;

public class ExpenseFormDialog extends FormDialog {
    private EditText nameEditText;
    private EditText amountEditText;
    private Spinner categorySpinner;
    private EditText notesEditText;

    private EditText dateEditText;
    private Spinner groupSpinner;

    private java.util.List<com.example.sprintproject.models.Group> availableGroups = new java.util.ArrayList<>();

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
        groupSpinner = view.findViewById(R.id.group_spinner);
        notesEditText = view.findViewById(R.id.noteEditText);
        dateEditText = view.findViewById(R.id.expensedate);

        ArrayAdapter<Budget.Category> catAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                Budget.Category.values());
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(catAdapter);

        dateEditText.setText(android.text.format.DateFormat.format("yyyy-MM-dd", chosenDate));

        android.widget.ArrayAdapter<String> groupAdapter = new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, new java.util.ArrayList<>());
        groupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        groupSpinner.setAdapter(groupAdapter);

        groupAdapter.add("No group");

        com.example.sprintproject.viewmodels.SavingsCirclesViewModel scVm = new androidx.lifecycle.ViewModelProvider(
                requireActivity()).get(
                        com.example.sprintproject.viewmodels.SavingsCirclesViewModel.class);
        scVm.getUserGroups().observe(requireActivity(), groups -> {
            groupAdapter.clear();
            groupAdapter.add("No group");
            availableGroups.clear();
            if (groups != null) {
                Date now = AppDateManager.getInstance().getSelectedDate();
                for (com.example.sprintproject.models.Group g : groups) {

                    Date created = g.getCreatedAt();
                    if (created == null)
                        continue;

                    long createdMs = created.getTime();
                    long windowDays = 30;
                    String freq = g.getFrequency();
                    if (freq != null && freq.equalsIgnoreCase("WEEKLY")) {
                        windowDays = 7;
                    } else if (freq != null && freq.equalsIgnoreCase("MONTHLY")) {
                        windowDays = 30;
                    }

                    long windowEndMs = createdMs + windowDays * 24L * 60L * 60L * 1000L;
                    if (now.getTime() >= createdMs && now.getTime() <= windowEndMs) {
                        groupAdapter.add(g.getGroupName() != null ? g.getGroupName() : g.getId());
                        availableGroups.add(g);
                    }

                }
            }
            groupAdapter.notifyDataSetChanged();
        });

        dateEditText.setOnClickListener(v -> {
            com.google.android.material.datepicker.MaterialDatePicker<Long> picker = com.google.android.material.datepicker.MaterialDatePicker.Builder
                    .datePicker()
                    .setTitleText("Select expense date")
                    .setSelection(chosenDate.getTime())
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
        if (TextUtils.isEmpty(nameEditText.getText())
                || TextUtils.isEmpty(amountEditText.getEditableText())) {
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
        Budget.Category category = (Budget.Category) categorySpinner.getSelectedItem();
        String notes = notesEditText.getText().toString().trim();

        double amount = Double.parseDouble(amountS);

        Expense expense = new Expense(name, amount, category, notes, chosenDate, null);

        int sel = groupSpinner.getSelectedItemPosition();
        if (sel > 0 && sel - 1 < availableGroups.size()) {
            String gid = availableGroups.get(sel - 1).getId();
            expense.setGroupRef(gid);
        } else {
            expense.setGroupRef(null);
        }
        ExpenseLogViewModel viewModel = new ViewModelProvider(requireActivity()).get(ExpenseLogViewModel.class);

        viewModel.addExpense(expense);
        Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show();
    }

}
