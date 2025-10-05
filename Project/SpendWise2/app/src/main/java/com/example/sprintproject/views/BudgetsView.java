package com.example.sprintproject.views;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodels.BudgetsViewModel;
import com.google.android.material.card.MaterialCardView;

public class BudgetsView extends Fragment {
    private BudgetsViewModel viewModel;

    private MaterialCardView placeholderCard;
    private ImageButton plusBtn;
    private boolean isOpen = false;

    public BudgetsView() {
        super(R.layout.budgets_fragment);
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.budgets_fragment, container, false);
        viewModel = new ViewModelProvider(this).get(BudgetsViewModel.class);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        plusBtn = view.findViewById(R.id.circlePlusButton);
        placeholderCard = view.findViewById(R.id.budgetPlaceholderCard);

        EditText et = view.findViewById(R.id.etBudgetEntry);
        Button btn = view.findViewById(R.id.btnPlaceholderAdd);

        plusBtn.setOnClickListener(v -> toggleCard());

        btn.setOnClickListener(v -> {
            // placeholder behavior
            String text = et.getText().toString().trim();
            Toast.makeText(requireContext(),
                    text.isEmpty() ? "Placeholder add" : "Placeholder: " + text,
                    Toast.LENGTH_SHORT).show();
        });

        if (savedInstanceState != null) {
            isOpen = savedInstanceState.getBoolean("budget_card_open", false);
            placeholderCard.setVisibility(isOpen ? View.VISIBLE : View.GONE);
        }
    }

    private void toggleCard() {
        isOpen = !isOpen;
        placeholderCard.setVisibility(isOpen ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        outState.putBoolean("budget_card_open", isOpen);
        super.onSaveInstanceState(outState);
    }
}