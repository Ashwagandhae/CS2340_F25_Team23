package com.example.sprintproject.views;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;


import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.CreateAccountViewModel;
import com.google.firebase.FirebaseApp;


public class CreateAccountView extends AppCompatActivity {


    private EditText emailInput;
    private EditText passwordInput;
    private Button createAccountButton;
    private CreateAccountViewModel viewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        FirebaseApp.initializeApp(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_account_view);


        emailInput = findViewById(R.id.userEmailAddress);
        passwordInput = findViewById(R.id.userPassword);
        createAccountButton = findViewById(R.id.CreateAccountButton);


        viewModel = new ViewModelProvider(this).get(CreateAccountViewModel.class);


        viewModel.getAccountStatus().observe(this, status -> {
            switch (status) {
                case "EmailEmpty":
                    emailInput.setError("Please Enter Email!");
                    emailInput.requestFocus();
                    break;
                case "PasswordInvalid":
                    passwordInput.setError("Please Enter Password with at least 6 characters!");
                    passwordInput.requestFocus();
                    break;
                case "Success":
                    Toast.makeText(this, "Account Creation Successful", Toast.LENGTH_LONG).show();
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        Intent intent = new Intent(this, ScreensView.class);
                        startActivity(intent);
                        finish();
                    }, 1000); // 1000 ms = 1 second delay
                    break;
                case "DatabaseError":
                    Toast.makeText(this, "Account Creation Failed", Toast.LENGTH_LONG).show();
                    break;
                default:
                    if (status.startsWith("AuthError:")) {
                        String errorMsg = status.substring("AuthError:".length());
                        Toast.makeText(this, "Account Creation Failed", Toast.LENGTH_LONG).show();
                        Toast.makeText(this, errorMsg, Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        });


        createAccountButton.setOnClickListener(this::createAccountButtonClicked);
    }


    public void createAccountButtonClicked(View v) {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        viewModel.createAccount(email, password);
    }
}
