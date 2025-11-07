package com.example.sprintproject.views;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.models.Group;
import com.example.sprintproject.models.Membership;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class GroupDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_GROUP_ID = "extra_group_id";

    private TextView nameTv, challengeTv, goalTv, freqTv, notesTv;
    private RecyclerView membersRv;
    private MemberAdapter memberAdapter;

    private FirebaseFirestore db;
    private String groupId;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_details);

        nameTv = findViewById(R.id.text_group_name);
        challengeTv = findViewById(R.id.text_challenge_title);
        goalTv = findViewById(R.id.text_goal_amount);
        freqTv = findViewById(R.id.text_frequency);
        notesTv = findViewById(R.id.text_notes);
        membersRv = findViewById(R.id.members_recycler);

        memberAdapter = new MemberAdapter();
        membersRv.setAdapter(memberAdapter);
        membersRv.setLayoutManager(new LinearLayoutManager(this));

        db = FirebaseFirestore.getInstance();

        groupId = getIntent().getStringExtra(EXTRA_GROUP_ID);
        if (groupId == null) {
            finish();
            return;
        }

        observeGroup();
        observeMembers();
    }

    private void observeGroup() {
        DocumentReference ref = db.collection("groups").document(groupId);
        ref.addSnapshotListener((snapshot, e) -> {
            if (e != null || snapshot == null || !snapshot.exists()) return;
            Group g = snapshot.toObject(Group.class);
            if (g == null) return;
            // ensure displayed values always use colorTextPrimary via layout
            nameTv.setText(g.getGroupName());
            challengeTv.setText("Challenge: " + (g.getChallengeTitle() != null ? g.getChallengeTitle() : ""));
            goalTv.setText("Goal: $" + g.getGoalAmount());
            freqTv.setText("Frequency: " + (g.getFrequency() != null ? g.getFrequency() : ""));
            notesTv.setText("Notes: " + (g.getNotes() != null ? g.getNotes() : ""));
        });
    }

    private void observeMembers() {
        db.collection("groups").document(groupId).collection("memberships")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) return;
                    List<Membership> list = snapshot.toObjects(Membership.class);
                    memberAdapter.setItems(list);
                });
    }
}
