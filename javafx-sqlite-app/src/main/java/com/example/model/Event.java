package com.example.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a sports event in the application.
 * This class is part of Michał's module for event creation and management.
 */
public class Event {
    private int id;
    private String title;
    private String description;
    private String sportType;
    private String skillLevel;
    private int creatorId;
    private String locationName;
    private double latitude;
    private double longitude;
    private LocalDateTime eventDate;
    private double price;
    private int maxParticipants;
    private LocalDateTime createdAt;
    
    // In-memory lists for relations (not stored directly in database)
    private List<User> participants;
    private User creator;
    
    // Constructors
    public Event() {
        participants = new ArrayList<>();
    }
    
    public Event(String title, String sportType, int creatorId, LocalDateTime eventDate) {
        this.title = title;
        this.sportType = sportType;
        this.creatorId = creatorId;
        this.eventDate = eventDate;
        this.participants = new ArrayList<>();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getSportType() {
        return sportType;
    }
    
    public void setSportType(String sportType) {
        this.sportType = sportType;
    }
    
    public String getSkillLevel() {
        return skillLevel;
    }
    
    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
    }
    
    public int getCreatorId() {
        return creatorId;
    }
    
    public void setCreatorId(int creatorId) {
        this.creatorId = creatorId;
    }
    
    public String getLocationName() {
        return locationName;
    }
    
    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }
    
    public double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }
    
    public double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }
    
    public LocalDateTime getEventDate() {
        return eventDate;
    }
    
    public void setEventDate(LocalDateTime eventDate) {
        this.eventDate = eventDate;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public int getMaxParticipants() {
        return maxParticipants;
    }
    
    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public List<User> getParticipants() {
        return participants;
    }
    
    public void setParticipants(List<User> participants) {
        this.participants = participants;
    }
    
    public User getCreator() {
        return creator;
    }
    
    public void setCreator(User creator) {
        this.creator = creator;
    }
    
    public void addParticipant(User user) {
        if (participants == null) {
            participants = new ArrayList<>();
        }
        participants.add(user);
    }
    
    public boolean removeParticipant(User user) {
        if (participants != null) {
            return participants.remove(user);
        }
        return false;
    }
    
    public int getParticipantCount() {
        return participants != null ? participants.size() : 0;
    }
    
    public boolean hasSpace() {
        return maxParticipants <= 0 || getParticipantCount() < maxParticipants;
    }
    
    @Override
    public String toString() {
        return "Event [id=" + id + ", title=" + title + ", sportType=" + sportType + 
               ", location=" + locationName + ", date=" + eventDate + "]";
    }
    
    // TODO: Implement additional methods for event management
    // This will be part of Michał's module
}
