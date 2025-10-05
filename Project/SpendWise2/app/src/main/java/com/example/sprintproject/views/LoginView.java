package com.example.sprintproject.views;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.BR;
import com.example.sprintproject.R;
import com.example.sprintproject.databinding.ActivityLoginViewBinding;
import com.example.sprintproject.viewmodels.LoginViewModel;
import com.google.firebase.auth.FirebaseUser;


public class LoginView extends AppCompatActivity {

    private EditText useremail;
    private EditText userpassword;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLoginViewBinding binding = ActivityLoginViewBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());

        // create Viewmodel
        LoginViewModel viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        //bind viewmodel to the layout using data binding
        binding.setVariable(BR.viewModel,viewModel);  // binding the viewmodel to the variable name viewmodel

        // set the lifecycle owner to the activity
        binding.setLifecycleOwner(this);

        Button createAccountbutton = findViewById(R.id.CreateAccountbutton);

        useremail = findViewById(R.id.userEmailAddress);
        userpassword = findViewById(R.id.userPassword);

        Button loginButton = findViewById(R.id.loginButton);

        viewModel.getUserMutableLiveData().observe(this, firebaseUser -> {
            if (firebaseUser != null) {
                Intent intent = new Intent(LoginView.this, DashboardView.class);
                startActivity(intent);
            }
        });

        viewModel.getLoginFailedLiveData().observe(this, failed -> {
            if (Boolean.TRUE.equals(failed)) {
                Toast.makeText(this, "Login failed", Toast.LENGTH_SHORT).show();
            }
        });
        loginButton.setOnClickListener(view -> {
            String email = useremail.getText().toString();
            String password = userpassword.getText().toString();
            if (validateEmailandPassword(email,password)){
            viewModel.login(email,password);
            }
        });

        createAccountbutton.setOnClickListener(view -> {
            Intent intent = new Intent(LoginView.this, CreateAccountView.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


    }

    private boolean validateEmailandPassword(String email, String password) {
        if (email == null || email.trim().isEmpty()) {
            useremail.setError("Email is required");
            return false;
        }
        if (password == null || password.trim().isEmpty()) {
            userpassword.setError("Password is required");
            return false;
        } else if (password.length() < 6) { // Firebase min length for email/pass
            userpassword.setError("Password must be at least 6 characters");
            return false;
        } else {
            userpassword.setError(null);
        }
        return true;
    }
}