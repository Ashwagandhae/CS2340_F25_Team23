package com.example.sprintproject.models;

import com.example.sprintproject.objects.ChatMessage;
import com.example.sprintproject.objects.ChatSession;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/**
 * Firestore repository for per-user chat sessions and messages.
 *
 * Layout:
 * /users/{userId}/chat_sessions/{sessionId}
 * /users/{userId}/chat_sessions/{sessionId}/messages/{messageId}
 */
public class ChatRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private String userId; // <- set externally after sign-in

    public interface ResultCallback<T> {
        void onSuccess(T result);

        void onFailure(String err);
    }

    // --------------------------------------
    // User ID management
    // --------------------------------------
    public void setUserId(String id) {
        this.userId = id;
    }

    private CollectionReference sessionsRef() {
        if (userId == null) {
            throw new IllegalStateException("ChatRepository: userId not set!");
        }
        return db.collection("users")
                .document(userId)
                .collection("chat_sessions");
    }

    // --------------------------------------
    // Create session
    // --------------------------------------
    public void createSession(String sessionId, String title, long ts) {
        ChatSession s = new ChatSession(sessionId, title, "", ts, ts);
        sessionsRef().document(sessionId).set(s);
    }

    // --------------------------------------
    // Save metadata
    // --------------------------------------
    public void saveSession(ChatSession session, ResultCallback<Void> cb) {
        if (session == null || session.getSessionId() == null) {
            cb.onFailure("Invalid session");
            return;
        }

        sessionsRef().document(session.getSessionId())
                .set(session)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onFailure(e.getMessage()));
    }

    // --------------------------------------
    // Save a message (callback version)
    // --------------------------------------
    public void saveMessage(String sessionId, ChatMessage msg, ResultCallback<Void> cb) {
        if (sessionId == null || msg == null) {
            cb.onFailure("Invalid args");
            return;
        }

        sessionsRef().document(sessionId)
                .collection("messages")
                .document(msg.getId())
                .set(msg)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onFailure(e.getMessage()));
    }

    // Fire-and-forget version
    public void saveMessage(String sessionId, ChatMessage msg) {
        if (sessionId == null || msg == null)
            return;

        sessionsRef().document(sessionId)
                .collection("messages")
                .document(msg.getId())
                .set(msg);
    }

    // --------------------------------------
    // Load all messages for session
    // --------------------------------------
    public void loadSessionMessages(String sessionId, ResultCallback<List<ChatMessage>> cb) {
        if (sessionId == null) {
            cb.onFailure("sessionId null");
            return;
        }

        sessionsRef().document(sessionId)
                .collection("messages")
                .orderBy("timestamp")
                .get()
                .addOnSuccessListener(qs -> {
                    List<ChatMessage> list = new ArrayList<>();
                    for (DocumentSnapshot ds : qs.getDocuments()) {
                        ChatMessage m = ds.toObject(ChatMessage.class);
                        if (m != null)
                            list.add(m);
                    }
                    cb.onSuccess(list);
                })
                .addOnFailureListener(e -> cb.onFailure(e.getMessage()));
    }

    // --------------------------------------
    // List sessions for this user
    // --------------------------------------
    public void listSessions(ResultCallback<List<ChatSession>> cb) {
        sessionsRef()
                .orderBy("updatedAt")
                .get()
                .addOnSuccessListener(qs -> {
                    List<ChatSession> list = new ArrayList<>();
                    for (DocumentSnapshot ds : qs.getDocuments()) {
                        ChatSession s = ds.toObject(ChatSession.class);
                        if (s != null)
                            list.add(s);
                    }
                    cb.onSuccess(list);
                })
                .addOnFailureListener(e -> cb.onFailure(e.getMessage()));
    }

    // --------------------------------------
    // Get single session metadata
    // --------------------------------------
    public void getSession(String sessionId, ResultCallback<ChatSession> cb) {
        if (sessionId == null) {
            cb.onFailure("sessionId null");
            return;
        }

        sessionsRef().document(sessionId)
                .get()
                .addOnSuccessListener(ds -> {
                    if (!ds.exists()) {
                        cb.onSuccess(null);
                        return;
                    }
                    ChatSession s = ds.toObject(ChatSession.class);
                    cb.onSuccess(s);
                })
                .addOnFailureListener(e -> cb.onFailure(e.getMessage()));
    }
}
