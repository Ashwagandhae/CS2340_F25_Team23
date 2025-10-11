package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.repository.FirestoreRepository;

public class ExpenseLogViewModel extends ViewModel {
    private final FirestoreRepository repo =  FirestoreRepository.getInstance();
}