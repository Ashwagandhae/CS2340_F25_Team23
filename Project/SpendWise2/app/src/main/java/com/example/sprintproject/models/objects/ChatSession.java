package com.example.sprintproject.models.objects;

public class ChatSession {
    private String sessionId;
    private String title;
    private String summary;
    private String referencedSessionId;
    private long createdAt;
    private long updatedAt;

    // Firestore no-arg constructor
    public ChatSession() {
    }

    public ChatSession(String sessionId, String title, String summary, long createdAt,
                       long updatedAt) {
        this.sessionId = sessionId;
        this.title = title;
        this.summary = summary;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getReferencedSessionId() {
        return referencedSessionId;
    }

    public void setReferencedSessionId(String referencedSessionId) {
        this.referencedSessionId = referencedSessionId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
