package com.example.sprintproject.models;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Model handling Group (Savings Circle) creation and invitations.
 * All Firestore access is mediated here. ViewModels should call these methods.
 */
public class SavingsCirclesModel {
    private final FirebaseFirestore db;
    private final FirebaseUser currentUser;

    public SavingsCirclesModel() {
        this.db = FirebaseFirestore.getInstance();
        this.currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (this.currentUser == null) {
            throw new IllegalStateException("No authenticated user");
        }
    }

    public LiveData<Boolean> createGroup(Group group) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        if (group == null || group.getGroupName() == null || group.getGroupName().isEmpty()) {
            result.setValue(false);
            return result;
        }

        group.setCreatorEmail(currentUser.getEmail());
        group.setCreatedAt(new Date());

        db.collection("groups")
                .add(group)
                .addOnSuccessListener(docRef -> {
                    String groupId = docRef.getId();

                    db.collection("users")
                            .document(currentUser.getUid())
                            .collection("groups")
                            .document(groupId)
                            .set(group)
                            .addOnSuccessListener(aVoid -> result.setValue(true))
                            .addOnFailureListener(e -> result.setValue(false));
                })
                .addOnFailureListener(e -> result.setValue(false));

        return result;
    }

    public LiveData<Boolean> sendInvitation(String groupId, String inviteeEmail) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        if (groupId == null || groupId.isEmpty() || inviteeEmail == null || inviteeEmail.isEmpty()) {
            result.setValue(false);
            return result;
        }

        db.collection("users")
                .whereEqualTo("email", inviteeEmail)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        result.setValue(false);
                        return;
                    }

                    String inviteeUid = querySnapshot.getDocuments().get(0).getId();

                    Invitation invitation = new Invitation();
                    invitation.setGroupId(groupId);
                    invitation.setInviterEmail(currentUser.getEmail());
                    invitation.setInviteeEmail(inviteeEmail);
                    invitation.setStatus(Invitation.Status.PENDING.name());
                    invitation.setSentAt(new Date());

                    db.collection("groups")
                            .document(groupId)
                            .collection("invitations")
                            .add(invitation)
                            .addOnSuccessListener(invRef -> {
                                String invId = invRef.getId();

                                db.collection("users")
                                        .document(inviteeUid)
                                        .collection("invitations")
                                        .document(invId)
                                        .set(invitation)
                                        .addOnSuccessListener(aVoid -> result.setValue(true))
                                        .addOnFailureListener(e -> result.setValue(false));
                            })
                            .addOnFailureListener(e -> result.setValue(false));
                })
                .addOnFailureListener(e -> result.setValue(false));

        return result;
    }

    public LiveData<List<Invitation>> observeInvitationsForCurrentUser() {
        MutableLiveData<List<Invitation>> result = new MutableLiveData<>();

        db.collection("users")
                .document(currentUser.getUid())
                .collection("invitations")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(null);
                        return;
                    }

                    List<com.google.firebase.firestore.DocumentSnapshot> docs = snapshot.getDocuments();
                    List<Invitation> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot d : docs) {
                        Invitation inv = d.toObject(Invitation.class);
                        if (inv != null) {
                            // Only show pending invitations to the user
                            if (Invitation.Status.PENDING.name().equals(inv.getStatus())) {
                                inv.setId(d.getId());
                                list.add(inv);
                            }
                        }
                    }
                    result.setValue(list);
                });

        return result;
    }

    /**
     * Observe groups associated with the current user.
     * This listens to `users/{uid}/groups` and resolves each referenced group
     * document if needed.
     */
    public LiveData<List<Group>> observeUserGroups() {
        MutableLiveData<List<Group>> result = new MutableLiveData<>();

        db.collection("users")
                .document(currentUser.getUid())
                .collection("groups")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(null);
                        return;
                    }

                    List<DocumentSnapshot> docs = snapshot.getDocuments();
                    List<Group> groups = new ArrayList<>();

                    final int[] pending = new int[] { 0 };

                    for (DocumentSnapshot d : docs) {

                        pending[0]++;
                        String gid = d.getId();
                        db.collection("groups").document(gid).get()
                                .addOnSuccessListener(doc -> {
                                    Group fetched = doc.toObject(Group.class);
                                    if (fetched != null) {
                                        fetched.setId(doc.getId());
                                        groups.add(fetched);
                                    }
                                    pending[0]--;
                                    if (pending[0] == 0) {
                                        result.setValue(groups);
                                    }
                                })
                                .addOnFailureListener(ex -> {
                                    pending[0]--;
                                    if (pending[0] == 0) {
                                        result.setValue(groups);
                                    }
                                });
                    }

                    if (pending[0] == 0) {
                        result.setValue(groups);
                    }
                });

        return result;
    }

    /**
     * Observe a single group's document for real-time changes.
     */
    public LiveData<Group> observeGroupDetails(String groupId) {
        MutableLiveData<Group> result = new MutableLiveData<>();
        if (groupId == null) {
            result.setValue(null);
            return result;
        }

        db.collection("groups").document(groupId)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null || !snapshot.exists()) {
                        result.setValue(null);
                        return;
                    }
                    Group g = snapshot.toObject(Group.class);
                    if (g != null)
                        g.setId(snapshot.getId());
                    result.setValue(g);
                });

        return result;
    }

    /**
     * Observe memberships under a group in real-time.
     */
    public LiveData<List<Membership>> observeGroupMembers(String groupId) {
        MutableLiveData<List<Membership>> result = new MutableLiveData<>();
        if (groupId == null) {
            result.setValue(null);
            return result;
        }

        db.collection("groups").document(groupId).collection("memberships")
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null || snapshot == null) {
                        result.setValue(null);
                        return;
                    }
                    List<Membership> members = snapshot.toObjects(Membership.class);
                    result.setValue(members);
                });

        return result;
    }

    public LiveData<Boolean> acceptInvitation(String groupId, String invitationId) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        if (groupId == null || invitationId == null) {
            result.setValue(false);
            return result;
        }

        DocumentReference groupInvRef = db.collection("groups").document(groupId).collection("invitations")
                .document(invitationId);
        DocumentReference userInvRef = db.collection("users").document(currentUser.getUid()).collection("invitations")
                .document(invitationId);

        groupInvRef.get().addOnSuccessListener(doc -> {
            Invitation inv = doc.toObject(Invitation.class);
            if (inv == null) {
                result.setValue(false);
                return;
            }

            inv.setStatus(Invitation.Status.ACCEPTED.name());
            inv.setRespondedAt(new Date());

            groupInvRef.set(inv)
                    .addOnSuccessListener(aVoid -> {
                        // remove user's invitation doc so it disappears from their list
                        userInvRef.delete()
                                .addOnSuccessListener(aVoid2 -> {
                                    Membership member = new Membership();
                                    member.setUserId(currentUser.getUid());
                                    member.setEmail(currentUser.getEmail());
                                    member.setStartDate(new Date());

                                    db.collection("groups")
                                            .document(groupId)
                                            .collection("memberships")
                                            .document(currentUser.getUid())
                                            .set(member)
                                            .addOnSuccessListener(aVoid3 -> {
                                                db.collection("users")
                                                        .document(currentUser.getUid())
                                                        .collection("groups")
                                                        .document(groupId)
                                                        .set(new java.util.HashMap<String, Object>() {
                                                            {
                                                                put("joinedAt", new Date());
                                                            }
                                                        })
                                                        .addOnSuccessListener(aVoid4 -> result.setValue(true))
                                                        .addOnFailureListener(e -> result.setValue(false));
                                            })
                                            .addOnFailureListener(e -> result.setValue(false));
                                })
                                .addOnFailureListener(e -> result.setValue(false));
                    })
                    .addOnFailureListener(e -> result.setValue(false));

        }).addOnFailureListener(e -> result.setValue(false));

        return result;
    }

    public LiveData<Boolean> declineInvitation(String groupId, String invitationId) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        if (groupId == null || invitationId == null) {
            result.setValue(false);
            return result;
        }

        DocumentReference groupInvRef = db.collection("groups").document(groupId).collection("invitations")
                .document(invitationId);
        DocumentReference userInvRef = db.collection("users").document(currentUser.getUid()).collection("invitations")
                .document(invitationId);

        groupInvRef.get().addOnSuccessListener(doc -> {
            Invitation inv = doc.toObject(Invitation.class);
            if (inv == null) {
                result.setValue(false);
                return;
            }

            inv.setStatus(Invitation.Status.DECLINED.name());
            inv.setRespondedAt(new Date());

            groupInvRef.set(inv)
                    .addOnSuccessListener(aVoid -> {
                        // remove the invitation from the user's collection so it disappears from UI
                        userInvRef.delete()
                                .addOnSuccessListener(aVoid2 -> result.setValue(true))
                                .addOnFailureListener(e -> result.setValue(false));
                    })
                    .addOnFailureListener(e -> result.setValue(false));

        }).addOnFailureListener(e -> result.setValue(false));

        return result;
    }

    public LiveData<Boolean> deleteGroup(String groupId) {
        MutableLiveData<Boolean> result = new MutableLiveData<>();

        if (groupId == null) {
            result.setValue(false);
            return result;
        }

        db.collection("groups").document(groupId).get()
                .addOnSuccessListener(doc -> {
                    Group group = doc.toObject(Group.class);
                    if (group == null || group.getCreatorEmail() == null) {
                        result.setValue(false);
                        return;
                    }

                    if (!group.getCreatorEmail().equals(currentUser.getEmail())) {
                        result.setValue(false);
                        return;
                    }

                    // Delete the canonical group document, then remove the current user's
                    // reference to this group in their `users/{uid}/groups/{groupId}` so
                    // the UI observing that collection updates immediately.
                    db.collection("groups").document(groupId).delete()
                            .addOnSuccessListener(aVoid -> {
                                // Attempt to remove the user's group reference. If this fails
                                // we still consider the delete a success (group doc removed),
                                // but removing the user doc helps the UI reflect the change
                                // immediately.
                                db.collection("users")
                                        .document(currentUser.getUid())
                                        .collection("groups")
                                        .document(groupId)
                                        .delete()
                                        .addOnSuccessListener(aVoid2 -> result.setValue(true))
                                        .addOnFailureListener(e -> {
                                            // log/fallback: still mark overall operation success
                                            result.setValue(true);
                                        });
                            })
                            .addOnFailureListener(e -> result.setValue(false));
                })
                .addOnFailureListener(e -> result.setValue(false));

        return result;
    }

}