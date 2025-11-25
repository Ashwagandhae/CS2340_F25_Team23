package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.FriendsModel;

import java.util.List;
import java.util.Map;

public class FriendsViewModel extends ViewModel {

    private final FriendsModel model;

    private final MutableLiveData<String> searchedUid = new MutableLiveData<>();
    private final MutableLiveData<Boolean> addStatus = new MutableLiveData<>();
    private final MutableLiveData<Boolean> removeStatus = new MutableLiveData<>();
    private final MutableLiveData<List<Map<String, Object>>> friendsList = new MutableLiveData<>();

    public FriendsViewModel() {
        model = new FriendsModel();
        model.observeFriends(friendsList);
    }

    public LiveData<String> getSearchedUid() {
        return searchedUid;
    }

    public LiveData<Boolean> getAddStatus() {
        return addStatus;
    }

    public LiveData<Boolean> getRemoveStatus() {
        return removeStatus;
    }

    public LiveData<List<Map<String, Object>>> getFriendsList() {
        return friendsList;
    }

    public void searchUserByEmail(String email) {
        model.searchByEmail(email, searchedUid);
    }

    public void addFriend(String friendUid, String friendEmail) {
        model.addFriend(friendUid, friendEmail, addStatus);
    }

    public void removeFriend(String friendUid) {
        model.removeFriend(friendUid, removeStatus);
    }


}
