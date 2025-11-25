package com.example.sprintproject.views.dialogs;

import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.models.BudgetsModel;
import com.example.sprintproject.models.InAppNotificationManager;
import com.example.sprintproject.models.Notifiable;
import com.example.sprintproject.models.NotificationData;
import com.example.sprintproject.models.NotificationWrapper;
import com.example.sprintproject.models.UrgencyDecorator;
import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.models.objects.Budget;
import com.example.sprintproject.models.objects.Expense;
import com.example.sprintproject.viewmodels.ExpenseLogViewModel;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ExpenseFormDialog extends FormDialog {
    private EditText nameEditText;
    private EditText amountEditText;
    private Spinner categorySpinner;
    private EditText notesEditText;

    private EditText dateEditText;
    private Spinner groupSpinner;

    private Spinner budgetSpinner;
    private ArrayAdapter<String> budgetAdapter;
    private List<Budget> availableBudgets = new ArrayList<>();
    private BudgetsModel budgetsModel;

    private java.util.List<AppDateManager.Group> availableGroups = new java.util.ArrayList<>();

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

        budgetSpinner = view.findViewById(R.id.budget_spinner);

        budgetAdapter = new ArrayAdapter<>(
            requireContext(),
            android.R.layout.simple_spinner_item,
            new ArrayList<>());
        budgetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        budgetSpinner.setAdapter(budgetAdapter);

        budgetsModel = new BudgetsModel();

        budgetsModel.getBudgets().observe(requireActivity(), budgets -> {
            availableBudgets.clear();
            if (budgets != null) {
                availableBudgets.addAll(budgets);
            }
            updateBudgetsForSelectedCategory();
        });

        categorySpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view1,
                                           int position, long id) {
                    updateBudgetsForSelectedCategory();
                }

                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    /* ignore this event */
                }
            });

        dateEditText.setText(android.text.format.DateFormat.format("yyyy-MM-dd", chosenDate));

        android.widget.ArrayAdapter<String> groupAdapter = new android.widget.ArrayAdapter<>(
            requireContext(), android.R.layout.simple_spinner_item, new java.util.ArrayList<>());
        groupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        groupSpinner.setAdapter(groupAdapter);

        groupAdapter.add("No group");

        categorySpinner.setOnItemSelectedListener(
            new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view1,
                                           int position, long id) {
                    updateBudgetsForSelectedCategory();
                }

                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {
                }
            });

        com.example.sprintproject.viewmodels.SavingsCirclesViewModel scVm =
            new androidx.lifecycle.ViewModelProvider(
                requireActivity()).get(
                com.example.sprintproject.viewmodels.SavingsCirclesViewModel.class);
        scVm.getUserGroups().observe(requireActivity(), groups -> {
            groupAdapter.clear();
            groupAdapter.add("No group");
            availableGroups.clear();
            if (groups != null) {
                Date now = AppDateManager.getInstance().getSelectedDate();
                for (AppDateManager.Group g : groups) {

                    Date created = g.getCreatedAt();
                    if (created == null) {
                        continue;
                    }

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
            com.google.android.material.datepicker.MaterialDatePicker<Long> picker =
                com.google.android.material.datepicker.MaterialDatePicker.Builder
                    .datePicker()
                    .setTitleText("Select expense date")
                    .setSelection(chosenDate.getTime())
                    .build();

            picker.addOnPositiveButtonClickListener(selection -> {
                Date picked = new Date(selection);
                Date today = AppDateManager.getInstance().getSelectedDate();
                if (picked.after(today)) {
                    Toast.makeText(requireContext(),
                            "Date cannot be in future relative to app date",
                            Toast.LENGTH_SHORT)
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

        // Prevent future-dated expenses relative to the app's selected date
        Date appToday = AppDateManager.getInstance().getSelectedDate();
        if (chosenDate.after(appToday)) {
            Toast.makeText(requireContext(), "Expense date cannot be after the app date",
                Toast.LENGTH_SHORT).show();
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
        int selectedPos = budgetSpinner.getSelectedItemPosition();
        if (selectedPos >= 0 && selectedPos < budgetAdapter.getCount()) {
            String selectedName = budgetAdapter.getItem(selectedPos);
            if (selectedName != null && !selectedName.equals("No budget")) {
                for (Budget b : availableBudgets) {
                    if (selectedName.equals(b.getTitle())) {
                        expense.setBudgetRef(b.getFirestoreId());
                        break;
                    }
                }
            }
        }

        int sel = groupSpinner.getSelectedItemPosition();
        if (sel > 0 && sel - 1 < availableGroups.size()) {
            String gid = availableGroups.get(sel - 1).getId();
            expense.setGroupRef(gid);
        } else {
            expense.setGroupRef(null);
        }
        ExpenseLogViewModel viewModel =
            new ViewModelProvider(requireActivity()).get(ExpenseLogViewModel.class);

        viewModel.addExpense(expense).observe(requireActivity(), success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show();

                final String budgetRef = expense.getBudgetRef();
                if (budgetRef != null && !budgetRef.isEmpty()) {
                    BudgetsModel bm = new BudgetsModel();
                    bm.getBudgetWithProgress(budgetRef).observe(requireActivity(), bwp -> {
                        if (bwp == null) {
                            return;
                        }
                        if (bwp.getBudget() == null) {
                            return;
                        }

                        double total = bwp.getBudget().getTotalAmount();
                        double spent = bwp.getTotalSpent();
                        if (total <= 0) {
                            return;
                        }

                        double fraction = spent / total;
                        if (fraction >= 0.8) {
                            int percent = (int) Math.round(fraction * 100.0);
                            String title = "Budget warning";
                            String message = "You've reached " + percent + "% of your "
                                + bwp.getBudget().getTitle() + " budget";

                            NotificationData nd = new NotificationData(
                                budgetRef + "-budget-warning",
                                title,
                                message,
                                NotificationData.Type.BUDGET_WARNING,
                                null,
                                null);

                            // Wrap notification and apply urgency decorator when threshold exceeded
                            Notifiable notif = new NotificationWrapper(
                                nd);
                            if (fraction >= 0.8) {
                                notif = new UrgencyDecorator(notif);
                            }

                            InAppNotificationManager.getInstance()
                                .enqueue(requireContext(), notif);
                        }
                    });
                }
            } else {
                Toast.makeText(requireContext(), "Failed to save expense", Toast.LENGTH_SHORT)
                    .show();
            }
        });
    }

    private void updateBudgetsForSelectedCategory() {
        if (budgetAdapter == null || categorySpinner == null) {
            return;
        }

        budgetAdapter.clear();
        Budget.Category selectedCategory = (Budget.Category) categorySpinner.getSelectedItem();
        if (selectedCategory == null) {
            return;
        }

        Date now = AppDateManager.getInstance().getSelectedDate();

        for (Budget b : availableBudgets) {
            if (!b.isActive()
                || !b.getCategory().toString().equalsIgnoreCase(selectedCategory.toString())
                || b.getCreatedAt() == null) {
                continue;
            }

            // Determine active window from frequency
            long windowMs = 30L * 24L * 60L * 60L * 1000L; // default = monthly
            String freq = b.getFrequency().toString();
            if ("WEEKLY".equalsIgnoreCase(freq)) {
                windowMs = 7L * 24L * 60L * 60L * 1000L;
            }

            Date createdAt = b.getCreatedAt();

            long endMs = createdAt.getTime() + windowMs;

            // Only show if current date is within valid window
            if (now.getTime() >= createdAt.getTime() && now.getTime() <= endMs) {
                budgetAdapter.add(b.getTitle() != null ? b.getTitle() : b.getFirestoreId());
            }
        }

        if (budgetAdapter.isEmpty()) {
            budgetAdapter.add("No budget");
        }

        budgetAdapter.notifyDataSetChanged();
    }

}
