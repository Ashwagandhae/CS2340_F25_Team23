package com.example.sprintproject.views;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

public abstract class FormDialog extends DialogFragment {

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(getLayoutResourceId(), null);

        bindViews(view);
        setupSaveButton(view);

        builder.setView(view);
        return builder.create();
    }

    private void setupSaveButton(View view) {
        Button saveButton = view.findViewById(getSaveButtonId());
        saveButton.setOnClickListener(v -> {
            if (validateInputs()) {
                onSave();
                dismiss();
            } else {
                Toast.makeText(requireContext(),
                        "Please fill in all fields", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Abstract methods for subclasses to implement
    protected abstract int getLayoutResourceId();
    protected abstract int getSaveButtonId();
    protected abstract void bindViews(View view);
    protected abstract boolean validateInputs();
    protected abstract void onSave();

}