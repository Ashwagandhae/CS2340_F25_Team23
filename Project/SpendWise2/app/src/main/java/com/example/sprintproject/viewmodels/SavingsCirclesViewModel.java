package com.example.sprintproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.models.Group;
import com.example.sprintproject.models.Invitation;
import com.example.sprintproject.models.SavingsCirclesModel;

import java.util.List;

/**
 * ViewModel providing MVVM surface for Savings Circles (Group creation &
 * invitations).
 */
public class SavingsCirclesViewModel extends ViewModel {
    private final SavingsCirclesModel model;

    private LiveData<List<Invitation>> invitations;
    private LiveData<List<com.example.sprintproject.models.Group>> userGroups;
    private MediatorLiveData<List<com.example.sprintproject.models.Group>> sortedUserGroups = new MediatorLiveData<>();
    private GroupSortStrategy sortStrategy;
    private MutableLiveData<Boolean> createResult = new MutableLiveData<>();
    private MutableLiveData<Boolean> sendInviteResult = new MutableLiveData<>();
    private MutableLiveData<Boolean> acceptResult = new MutableLiveData<>();
    private MutableLiveData<Boolean> declineResult = new MutableLiveData<>();
    private MutableLiveData<Boolean> deleteResult = new MutableLiveData<>();

    public SavingsCirclesViewModel() {
        this.model = new SavingsCirclesModel();
        this.invitations = model.observeInvitationsForCurrentUser();
        this.userGroups = model.observeUserGroups();

        // default strategy: sort by createdAt (newest first)
        this.sortStrategy = new SortByCreatedAtStrategy();

        // apply sorting whenever the underlying groups list changes
        sortedUserGroups.addSource(userGroups, new Observer<List<com.example.sprintproject.models.Group>>() {
            @Override
            public void onChanged(List<com.example.sprintproject.models.Group> groups) {
                if (sortStrategy != null) {
                    sortedUserGroups.setValue(sortStrategy.sort(groups));
                } else {
                    sortedUserGroups.setValue(groups);
                }
            }
        });
    }

    public LiveData<List<com.example.sprintproject.models.Group>> getUserGroups() {
        return sortedUserGroups;
    }

    /**
     * Replace the group sort strategy at runtime. Passing null will remove sorting.
     */
    public void setGroupSortStrategy(GroupSortStrategy strategy) {
        this.sortStrategy = strategy;
        // re-evaluate the most recent source value
        List<com.example.sprintproject.models.Group> current = userGroups instanceof LiveData ? userGroups.getValue()
                : null;
        if (strategy != null) {
            sortedUserGroups.setValue(strategy.sort(current));
        } else {
            sortedUserGroups.setValue(current);
        }
    }

    public LiveData<com.example.sprintproject.models.Group> getGroupDetails(String groupId) {
        return model.observeGroupDetails(groupId);
    }

    public LiveData<java.util.List<com.example.sprintproject.models.Membership>> getGroupMembers(String groupId) {
        return model.observeGroupMembers(groupId);
    }

    public LiveData<List<Invitation>> getInvitations() {
        return invitations;
    }

    public LiveData<Boolean> getCreateResult() {
        return createResult;
    }

    public LiveData<Boolean> getSendInviteResult() {
        return sendInviteResult;
    }

    public LiveData<Boolean> getAcceptResult() {
        return acceptResult;
    }

    public LiveData<Boolean> getDeclineResult() {
        return declineResult;
    }

    public LiveData<Boolean> getDeleteResult() {
        return deleteResult;
    }

    public void createGroup(Group group) {
        model.createGroup(group).observeForever(success -> createResult.setValue(success));
    }

    public void sendInvitation(String groupId, String inviteeEmail) {
        model.sendInvitation(groupId, inviteeEmail).observeForever(success -> sendInviteResult.setValue(success));
    }

    public void acceptInvitation(String groupId, String invitationId) {
        model.acceptInvitation(groupId, invitationId).observeForever(success -> acceptResult.setValue(success));
    }

    public void declineInvitation(String groupId, String invitationId) {
        model.declineInvitation(groupId, invitationId).observeForever(success -> declineResult.setValue(success));
    }

    public void deleteGroup(String groupId) {
        model.deleteGroup(groupId).observeForever(success -> deleteResult.setValue(success));
    }
}
