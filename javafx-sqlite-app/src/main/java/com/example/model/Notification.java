package com.example.model;

import java.time.LocalDateTime;

/**
 * Represents a notification in the system.
 * This class is part of Mateusz's module for notifications.
 */
public class Notification {
    private int id;
    private int userId;
    private String type;
    private String content;
    private Integer relatedId; // Can be event_id, user_id depending on type
    private boolean isRead;
    private LocalDateTime createdAt;
    
    // In-memory references (not stored directly in DB)
    private User user;
    private Event relatedEvent;
    private User relatedUser;
    
    // Notification types
    public static final String TYPE_EVENT_INVITE = "event_invite";
    public static final String TYPE_FRIEND_REQUEST = "friend_request";
    public static final String TYPE_EVENT_REMINDER = "event_reminder";
    public static final String TYPE_EVENT_CANCELLED = "event_cancelled";
    public static final String TYPE_FRIEND_ACCEPTED = "friend_accepted";
    public static final String TYPE_EVENT_UPDATE = "event_update";
    public static final String TYPE_NEW_MESSAGE = "new_message";
    public static final String TYPE_NEW_REVIEW = "new_review";
    
    // Constructors
    public Notification() {
    }
    
    public Notification(int userId, String type, String content) {
        this.userId = userId;
        this.type = type;
        this.content = content;
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
    }
    
    public Notification(int userId, String type, String content, Integer relatedId) {
        this.userId = userId;
        this.type = type;
        this.content = content;
        this.relatedId = relatedId;
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public Integer getRelatedId() {
        return relatedId;
    }
    
    public void setRelatedId(Integer relatedId) {
        this.relatedId = relatedId;
    }
    
    public boolean isRead() {
        return isRead;
    }
    
    public void setRead(boolean read) {
        isRead = read;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            this.userId = user.getId();
        }
    }
    
    public Event getRelatedEvent() {
        return relatedEvent;
    }
    
    public void setRelatedEvent(Event relatedEvent) {
        this.relatedEvent = relatedEvent;
    }
    
    public User getRelatedUser() {
        return relatedUser;
    }
    
    public void setRelatedUser(User relatedUser) {
        this.relatedUser = relatedUser;
    }
    
    /**
     * Mark this notification as read
     */
    public void markAsRead() {
        this.isRead = true;
    }
    
    /**
     * Checks if this notification is related to an event
     */
    public boolean isEventRelated() {
        return type.equals(TYPE_EVENT_INVITE) || 
               type.equals(TYPE_EVENT_REMINDER) || 
               type.equals(TYPE_EVENT_CANCELLED) ||
               type.equals(TYPE_EVENT_UPDATE);
    }
    
    /**
     * Checks if this notification is related to a friend
     */
    public boolean isFriendRelated() {
        return type.equals(TYPE_FRIEND_REQUEST) || 
               type.equals(TYPE_FRIEND_ACCEPTED);
    }
    
    @Override
    public String toString() {
        return "Notification [id=" + id + ", type=" + type + ", content=" + content + 
               ", read=" + isRead + ", created=" + createdAt + "]";
    }
    
    // TODO: Implement additional methods for notification management
    // This will be part of Mateusz's module
}
