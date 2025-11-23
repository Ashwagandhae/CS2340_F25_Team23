package com.example.sprintproject.objects;

public class ChatMessage {
    public enum Role { USER, ASSISTANT }

    private String id;
    private String content;
    private Role role;
    private long timestamp;

    public ChatMessage(String id, String content, Role role, long timestamp) {
        this.id = id;
        this.content = content;
        this.role = role;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public String getContent() { return content; }
    public Role getRole() { return role; }
    public long getTimestamp() { return timestamp; }
}
