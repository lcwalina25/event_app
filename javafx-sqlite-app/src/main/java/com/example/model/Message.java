package com.example.model;

import java.time.LocalDateTime;

/**
 * Represents a message in the chat system.
 * This class is part of Łukasz's module for chat functionality.
 */
public class Message {
    private int id;
    private int senderId;
    private Integer receiverId; // Can be null for group messages
    private Integer eventId;    // Can be null for direct messages
    private String content;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;

    // In-memory references (not stored directly in DB)
    private User sender;
    private User receiver;
    private Event event;

    // Constructors
    public Message() {
    }

    public Message(int senderId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }
        this.senderId = senderId;
        this.content = content;
        this.sentAt = LocalDateTime.now();
    }

    public Message(int senderId, Integer receiverId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.sentAt = LocalDateTime.now();
    }

    public Message(int senderId, Integer receiverId, Integer eventId, String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.eventId = eventId;
        this.content = content;
        this.sentAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public Integer getEventId() {
        return eventId;
    }

    public void setEventId(Integer eventId) {
        this.eventId = eventId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
        if (sender != null) {
            this.senderId = sender.getId();
        }
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        this.receiver = receiver;
        if (receiver != null) {
            this.receiverId = receiver.getId();
        }
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
        if (event != null) {
            this.eventId = event.getId();
        }
    }

    public boolean isRead() {
        return readAt != null;
    }

    public void markAsRead() {
        this.readAt = LocalDateTime.now();
    }

    public boolean isDirectMessage() {
        return receiverId != null && eventId == null;
    }

    public boolean isGroupMessage() {
        return eventId != null;
    }

    @Override
    public String toString() {
        return "Message [id=" + id + ", from=" + senderId + ", to=" + receiverId +
               ", content=" + content + ", sent=" + sentAt + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Message message = (Message) o;

        return id == message.id;
    }

    public String toShortString() {
    return "[" + sentAt + "] " + senderId + " -> " +
           (receiverId != null ? receiverId : "event:" + eventId) + ": " + content;
    }

    @Override
    public int hashCode() {
        return id;
    }







    // TODO: Implement additional methods for message management
    // This will be part of Łukasz's module
}
