package com.example.sprintproject.views;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sprintproject.R;

public class ProfileActivity extends AppCompatActivity {

    private ImageView profileImage;
    private TextView profileEmail;
    private TextView tvTotalExpenses;
    private TextView tvTotalBudgets;
    private TextView tvFriendsCount;
    private Button btnUploadPicture;
    private Button btnEditProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profileImage = findViewById(R.id.profile_image);
        profileEmail = findViewById(R.id.profile_email);
        tvTotalExpenses = findViewById(R.id.tv_total_expenses);
        tvTotalBudgets = findViewById(R.id.tv_total_budgets);
        //tvFriendsCount = findViewById(R.id.tv_friends_count);
        btnUploadPicture = findViewById(R.id.btn_upload_picture);
        btnEditProfile = findViewById(R.id.btn_edit_profile);

        // UI-only skeleton: populate placeholders. Database and navigation logic will be implemented later.
    }
}
