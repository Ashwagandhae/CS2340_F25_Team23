package com.example.sprintproject.views;

import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.models.Expense;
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

    // list of groups fetched for the spinner (index 0 = no group)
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

        // Adapter for Spinner from enum Budget.Category
        ArrayAdapter<Budget.Category> catAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                Budget.Category.values());
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(catAdapter);

        // 2) Show an initial date in the box (today to start)
        dateEditText.setText(android.text.format.DateFormat.format("yyyy-MM-dd", chosenDate));

        // Setup group spinner with a default 'No group' option. We'll observe the
        // SavingsCirclesViewModel to get the list of groups the user created or
        // is a member of and display their titles.
        android.widget.ArrayAdapter<String> groupAdapter = new android.widget.ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, new java.util.ArrayList<>());
        groupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        groupSpinner.setAdapter(groupAdapter);
        // seed default option
        groupAdapter.add("No group");

        // Observe user's groups and populate spinner with group titles.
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
                    // Only include groups that are currently in their active window.
                    Date created = g.getCreatedAt();
                    if (created == null)
                        continue;

                    long createdMs = created.getTime();
                    long windowDays = 30; // default to monthly if unspecified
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
                    // otherwise skip group (not in active window)
                }
            }
            groupAdapter.notifyDataSetChanged();
        });

        dateEditText.setOnClickListener(v -> {
            com.google.android.material.datepicker.MaterialDatePicker<Long> picker = com.google.android.material.datepicker.MaterialDatePicker.Builder
                    .datePicker()
                    .setTitleText("Select expense date")
                    .setSelection(chosenDate.getTime()) // start at whatever is in chosenDate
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
        Budget.Category category = (Budget.Category) categorySpinner.getSelectedItem();
        String notes = notesEditText.getText().toString().trim();

        double amount = Double.parseDouble(amountS);

        Expense expense = new Expense(name, amount, category, notes, chosenDate, null);
        // Attach selected groupRef (null if 'No group' selected)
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
