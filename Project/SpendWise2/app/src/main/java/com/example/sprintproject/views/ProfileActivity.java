package com.example.sprintproject.views;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.ProfileViewModel;

public class ProfileActivity extends AppCompatActivity {

    private ImageView profileImage;
    private TextView profileEmail, tvTotalExpenses, tvTotalBudgets;
    private Button btnUploadPicture;
    private ProfileViewModel viewModel;

    private static final int PICK_IMAGE = 2001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profileImage = findViewById(R.id.profile_image);
        profileEmail = findViewById(R.id.profile_email);
        tvTotalExpenses = findViewById(R.id.tv_total_expenses);
        tvTotalBudgets = findViewById(R.id.tv_total_budgets);
        btnUploadPicture = findViewById(R.id.btn_upload_picture);

        viewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        setupObservers();
        viewModel.loadUserData();

        btnUploadPicture.setOnClickListener(v -> pickImage());
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
    }

    private void setupObservers() {
        viewModel.getEmail().observe(this,
                email -> profileEmail.setText(email));

        viewModel.getExpenseCount().observe(this,
                count -> tvTotalExpenses.setText("Total expenses: " + count));

        viewModel.getBudgetCount().observe(this,
                count -> tvTotalBudgets.setText("Budgets created: " + count));

        viewModel.getProfileImage().observe(this, bitmap -> {
            if (bitmap != null) {
                profileImage.setImageBitmap(bitmap);
            }
        });

        viewModel.getUploadStatus().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(this, "Profile picture updated!", Toast.LENGTH_SHORT).show();
                viewModel.loadUserData();
            }
        });
    }

    private void pickImage() {
        Intent gallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(gallery, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            try {
                Uri imgUri = data.getData();
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imgUri);
                viewModel.uploadImage(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

