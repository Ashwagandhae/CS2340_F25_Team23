package com.example.sprintproject.viewmodels;

import androidx.lifecycle.ViewModel;

import com.example.sprintproject.repository.FirestoreRepository;

public class BudgetsViewModel extends ViewModel {
    private final FirestoreRepository repo =  FirestoreRepository.getInstance();
}