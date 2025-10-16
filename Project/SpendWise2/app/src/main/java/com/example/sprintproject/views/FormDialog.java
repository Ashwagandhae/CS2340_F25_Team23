package com.example.sprintproject.views;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.example.sprintproject.R;

public class FormDialog extends DialogFragment {
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.budget_create_dialog, null);

        EditText nameInput = view.findViewById(R.id.name);
        EditText amountInput = view.findViewById(R.id.totalAmount);
        Spinner categoryInput = view.findViewById(R.id.category);
        Spinner frequencyInput = view.findViewById(R.id.frequency);
        EditText startDateInput = view.findViewById(R.id.startdate);
        Button saveButton = view.findViewById(R.id.save);

        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String amountStr = amountInput.getText().toString().trim();
            String category = categoryInput.getSelectedItem().toString();
            String frequency = frequencyInput.getSelectedItem().toString();
            String startDate = startDateInput.getText().toString().trim();
            if (!name.isEmpty() && !amountStr.isEmpty() && !category.isEmpty() && !frequency.isEmpty() && !startDate.isEmpty()) {
                double amount = Double.parseDouble(amountStr);
                //TODO: Pass data to view model
                dismiss();
            } else {
                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setView(view);
        return builder.create();
    }
}
