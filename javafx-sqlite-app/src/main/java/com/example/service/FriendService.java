package com.example.service;

import java.util.List;

import com.example.DatabaseManager;
import com.example.model.User;

/**
 * Service responsible for managing friend requests and friend relationships.
 * This is part of Łukasz's module for friend management.
 */
public class FriendService {

    private final DatabaseManager db;

    /**
     * Constructor
     * @param db Reference to the application's database manager
     */
    public FriendService(DatabaseManager db) {
        this.db = db;
    }

    /**
     * Sends a friend request from one user to another.
     */
    public boolean sendFriendRequest(int fromUserId, int toUserId) {
        // TODO: Implement sending friend request logic
        return false;
    }

    /**
     * Accepts a friend request.
     */
    public boolean acceptFriendRequest(int userId, int requesterId) {
        // TODO: Implement accepting friend request logic
        return false;
    }

    /**
     * Rejects a friend request.
     */
    public boolean rejectFriendRequest(int userId, int requesterId) {
        // TODO: Implement rejecting friend request logic
        return false;
    }

    /**
     * Removes a friend connection.
     */
    public boolean removeFriend(int userId, int friendId) {
        // TODO: Implement removing friend logic
        return false;
    }

    /**
     * Returns a list of accepted friends for a user.
     */
    public List<User> getFriends(int userId) {
        // TODO: Implement fetching friends list
        return null;
    }

    /**
     * Returns a list of pending friend requests received by the user.
     */
    public List<User> getPendingRequests(int userId) {
        // TODO: Implement fetching incoming friend requests
        return null;
    }

    /**
     * Returns a list of friend requests sent by the user that are still pending.
     */
    public List<User> getSentRequests(int userId) {
        // TODO: Implement fetching sent friend requests
        return null;
    }

    /**
     * Checks if two users are friends.
     */
    public boolean areFriends(int userId1, int userId2) {
        // TODO: Implement friendship check
        return false;
    }
}
