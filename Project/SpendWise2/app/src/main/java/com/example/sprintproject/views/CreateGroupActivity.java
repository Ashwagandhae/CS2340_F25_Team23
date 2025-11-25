package com.example.sprintproject.views;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.models.GroupFactory;
import com.example.sprintproject.models.objects.AppDateManager;
import com.example.sprintproject.viewmodels.SavingsCirclesViewModel;

public class CreateGroupActivity extends AppCompatActivity {

    private EditText inputGroupName;
    private EditText inputChallengeTitle;
    private EditText inputGoalAmount;
    private Spinner spinnerFrequency;
    private EditText inputNotes;
    private Button buttonSubmit;

    private SavingsCirclesViewModel viewModel;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        inputGroupName = findViewById(R.id.input_group_name);
        inputChallengeTitle = findViewById(R.id.input_challenge_title);
        inputGoalAmount = findViewById(R.id.input_goal_amount);
        spinnerFrequency = findViewById(R.id.spinner_frequency);
        inputNotes = findViewById(R.id.input_notes);
        buttonSubmit = findViewById(R.id.button_submit_group);

        viewModel = new ViewModelProvider(this).get(SavingsCirclesViewModel.class);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
            R.array.frequencies, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequency.setAdapter(adapter);

        viewModel.getCreateResult().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(this, "Group created", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to create group", Toast.LENGTH_SHORT).show();
            }
        });

        buttonSubmit.setOnClickListener(v -> submitForm());
    }

    private void submitForm() {
        String name = inputGroupName.getText().toString().trim();
        String title = inputChallengeTitle.getText().toString().trim();
        String goalStr = inputGoalAmount.getText().toString().trim();
        String frequency = spinnerFrequency.getSelectedItem() != null
            ? spinnerFrequency.getSelectedItem().toString()
            : "MONTHLY";
        String notes = inputNotes.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            inputGroupName.setError("Required");
            return;
        }

        if (TextUtils.isEmpty(title)) {
            inputChallengeTitle.setError("Required");
            return;
        }

        double goal = 0.0;
        try {
            goal = Double.parseDouble(goalStr);
            if (goal < 0) {
                throw new NumberFormatException("negative");
            }
        } catch (NumberFormatException ex) {
            inputGoalAmount.setError("Enter non-negative number");
            return;
        }

        // Validate frequency
        if (!(frequency.equalsIgnoreCase("WEEKLY") || frequency.equalsIgnoreCase("MONTHLY"))) {
            Toast.makeText(this, "Invalid frequency", Toast.LENGTH_SHORT).show();
            return;
        }

        GroupFactory gf = new GroupFactory();
        AppDateManager.Group group = gf.create(name, title, goal, frequency.toUpperCase(), notes);
        viewModel.createGroup(group);
    }
}
