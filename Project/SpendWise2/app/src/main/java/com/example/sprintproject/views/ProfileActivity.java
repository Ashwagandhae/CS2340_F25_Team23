package com.example.sprintproject.views;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.FriendsViewModel;
import com.example.sprintproject.viewmodels.ProfileViewModel;
import com.example.sprintproject.views.adapters.FriendsAdapter;

import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 2001;
    private RecyclerView friendsRecycler;
    private FriendsAdapter friendsAdapter;
    private ImageView profileImage;
    private TextView profileEmail;
    private TextView tvTotalExpenses;
    private TextView tvTotalBudgets;
    private Button btnUploadPicture;
    private ProfileViewModel viewModel;
    private FriendsViewModel friendsVM;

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
        friendsVM = new ViewModelProvider(this).get(FriendsViewModel.class);

        EditText searchInput = findViewById(R.id.searchEmailInput);
        Button addFriendBtn = findViewById(R.id.btnAddFriend);

        friendsRecycler = findViewById(R.id.friendsRecycler);

        friendsRecycler.setLayoutManager(new LinearLayoutManager(this));
        friendsAdapter = new FriendsAdapter(new ArrayList<>(), friendUid -> {
            friendsVM.removeFriend(friendUid);
        });
        friendsRecycler.setAdapter(friendsAdapter);

        addFriendBtn.setOnClickListener(v -> {
            String email = searchInput.getText().toString().trim();
            if (!email.isEmpty()) {
                friendsVM.searchUserByEmail(email);
            }
        });

        friendsVM.getSearchedUid().observe(this, uid -> {
            if (uid == null) {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            } else {
                // Add friend
                friendsVM.addFriend(uid, searchInput.getText().toString().trim());
            }
        });

        friendsVM.getAddStatus().observe(this, ok -> {
            if (Boolean.TRUE.equals(ok)) {
                Toast.makeText(this, "Friend added!", Toast.LENGTH_SHORT).show();
            }
        });

        setupObservers();
        viewModel.loadUserData();

        btnUploadPicture.setOnClickListener(v -> pickImage());
        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        friendsVM.getSearchedUid().observe(this, uid -> {
            if (uid == null) {
                Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
            } else {
                String email = searchInput.getText().toString().trim();
                friendsVM.addFriend(uid, email);
            }
        });

        friendsVM.getAddStatus().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(this, "Friend added!", Toast.LENGTH_SHORT).show();
            }
        });

        friendsVM.getRemoveStatus().observe(this, success -> {
            if (Boolean.TRUE.equals(success)) {
                Toast.makeText(this, "Friend removed", Toast.LENGTH_SHORT).show();
            }
        });

        friendsVM.getFriendsList().observe(this, list -> {
            if (list != null) {
                friendsAdapter.updateList(list);
            }
        });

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
        Intent gallery =
            new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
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

