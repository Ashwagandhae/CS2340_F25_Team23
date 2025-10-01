package com.example.sprintproject.views;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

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

        // Delay for 2.5 seconds before launching Login screen
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(Splash.this, LoginView.class);
            startActivity(intent);
            finish(); // Prevents returning to splash on back press
        }, 2500); // 2500 milliseconds = 2.5 seconds
    }

}

