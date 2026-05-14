package com.sit305.a81c;

public class ChatMessage {
    public static final String SENDER_USER = "USER";
    public static final String SENDER_BOT = "BOT";

    private final long id;
    private final String username;
    private final String text;
    private final String sender;
    private final long timestamp;

    public ChatMessage(long id, String username, String text, String sender, long timestamp) {
        this.id = id;
        this.username = username;
        this.text = text;
        this.sender = sender;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getText() {
        return text;
    }

    public String getSender() {
        return sender;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public boolean isUserMessage() {
        return SENDER_USER.equals(sender);
    }
}
