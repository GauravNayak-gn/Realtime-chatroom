package com.chatapp.model;

public class Message {
    private int id;
    private String username;
    private String messageText;
    private String timestamp;

    public Message() {}

    public Message(int id, String username, String messageText, String timestamp) {
        this.id = id;
        this.username = username;
        this.messageText = messageText;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getMessageText() {
        return messageText;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }
}
