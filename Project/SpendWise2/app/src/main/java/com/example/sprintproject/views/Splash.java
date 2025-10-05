package com.example.sprintproject.views;


import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sprintproject.R;

public class Splash extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash);

        TextView splashText = findViewById(R.id.splashText);
        splashText.setText(Html.fromHtml(
                "<font color='#F57C00'>Spend</font> <font color='#FFD166'>Wise</font>",
                Html.FROM_HTML_MODE_LEGACY
        ));

        Button startButton = findViewById(R.id.start_base_button);
        Button quitButton = findViewById(R.id.quit_base_button);

        startButton.setOnClickListener(v -> {
            Intent intent = new Intent(Splash.this, LoginView.class);
            startActivity(intent);
            finish(); // Prevents returning to splash on back press
        });

        quitButton.setOnClickListener(v -> {
            finishAffinity(); // Closes all activities and exits the app cleanly
            System.exit(0);   // Optional: ensures process termination (use sparingly)
        });

    }

}

