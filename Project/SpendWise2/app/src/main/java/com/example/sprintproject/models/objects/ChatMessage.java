package com.example.sprintproject.models.objects;

import androidx.annotation.Nullable;

/**
 * Firestore-friendly ChatMessage.
 * - role is stored as a String in Firestore ("USER" or "ASSISTANT")
 * - getRole() returns the enum for in-app logic
 */
public class ChatMessage {

    private String id;
    private String content;
    private String role; // stored as "USER" or "ASSISTANT"
    private long timestamp;
    private String referencedSessionId;

    // No-arg constructor required by Firestore
    public ChatMessage() {
    }

    public ChatMessage(String id, String content, Role roleEnum, long timestamp) {
        this.id = id;
        this.content = content;
        this.role = roleEnum == null ? Role.USER.name() : roleEnum.name();
        this.timestamp = timestamp;
    }

    public String getReferencedSessionId() {
        return referencedSessionId;
    }

    public void setReferencedSessionId(String referencedSessionId) {
        this.referencedSessionId = referencedSessionId;
    }

    // --- getters/setters for Firestore ---
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    // Role handling: Firestore will set/get the String value
    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // Convenient enum accessor for app logic
    public Role getRoleEnum() {
        try {
            return Role.valueOf(role);
        } catch (Exception e) {
            return Role.USER;
        }
    }

    // Convenience to set via enum
    public void setRoleEnum(@Nullable Role r) {
        this.role = r == null ? Role.USER.name() : r.name();
    }

    public enum Role {
        USER, ASSISTANT
    }
}
