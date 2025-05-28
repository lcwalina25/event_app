package com.example.controller;

import java.util.List;
import java.util.function.BiConsumer;

import com.example.model.User;
import com.example.model.Notification;
import com.example.service.FriendService;
import com.example.service.NotificationService;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller for managing friend-related GUI logic.
 * Connects FriendService with the JavaFX interface.
 */
public class FriendController {

    private final FriendService friendService;
    private final NotificationService notificationService;
    private BiConsumer<Integer, User> chatOpener; // Callback to open chat

    public FriendController(FriendService friendService, NotificationService notificationService) {
        this.friendService = friendService;
        this.notificationService = notificationService;
    }

    /**
     * Sets the callback function for opening chat windows.
     * @param chatOpener Function that takes (currentUserId, targetUser) and opens chat
     */
    public void setChatOpener(BiConsumer<Integer, User> chatOpener) {
        this.chatOpener = chatOpener;
    }

    /**
     * Searches for a user by username and returns the User object if found.
     */
    public User searchUserByUsername(String username) {
        return friendService.getUserByUsername(username);
    }

    /**
     * Loads and displays the user's friends into a VBox.
     */
    public void loadFriendsList(VBox container, int userId) {
        container.getChildren().clear();
        List<User> friends = friendService.getFriends(userId);

        if (friends.isEmpty()) {
            // Add empty state message
            Label emptyLabel = new Label("You don't have any friends yet.\nStart by sending friend requests!");
            emptyLabel.setStyle("-fx-text-fill: #666; -fx-font-style: italic; -fx-font-size: 14px; -fx-padding: 20px; -fx-text-alignment: center;");
            container.getChildren().add(emptyLabel);
        } else {
            for (User u : friends) {
                Label name = new Label(u.getUsername());

                Button removeBtn = new Button("Remove");
                removeBtn.setOnAction(e -> {
                    boolean removed = friendService.removeFriend(userId, u.getId());
                    if (removed) loadFriendsList(container, userId);
                });

                Button messageBtn = new Button("Message");
                messageBtn.setOnAction(e -> {
                    if (chatOpener != null) {
                        chatOpener.accept(userId, u);
                    } else {
                        // Fallback to console output
                        System.out.println("Chat with " + u.getUsername());
                    }
                });

                HBox row = new HBox(10, name, messageBtn, removeBtn);
                container.getChildren().add(row);
            }
        }
    }

    /**
     * Loads friend requests received by the user.
     */
    public void loadPendingRequests(VBox container, int userId) {
        container.getChildren().clear();
        List<User> requests = friendService.getPendingRequests(userId);

        if (requests.isEmpty()) {
            // Add empty state message
            Label emptyLabel = new Label("No pending friend requests");
            emptyLabel.setStyle("-fx-text-fill: #666; -fx-font-style: italic; -fx-font-size: 14px; -fx-padding: 20px;");
            container.getChildren().add(emptyLabel);
        } else {
            for (User u : requests) {
                Label name = new Label(u.getUsername());

                Button acceptBtn = new Button("Accept");
                acceptBtn.setOnAction(e -> {
                    friendService.acceptFriendRequest(userId, u.getId());
                    loadPendingRequests(container, userId);
                });

                Button rejectBtn = new Button("Reject");
                rejectBtn.setOnAction(e -> {
                    friendService.rejectFriendRequest(userId, u.getId());
                    loadPendingRequests(container, userId);
                });

                HBox row = new HBox(10, name, acceptBtn, rejectBtn);
                container.getChildren().add(row);
            }
        }
    }

    /**
     * Sends a friend request to another user by ID.
     */
    public boolean sendFriendRequest(int fromUserId, int toUserId) {
        boolean result = friendService.sendFriendRequest(fromUserId, toUserId);
        if (result) {
            Notification notification = new Notification(
                toUserId,
                Notification.TYPE_FRIEND_REQUEST,
                "You have received a friend request.",
                fromUserId
            );
            notificationService.addNotification(notification);
        }
        return result;
    }
}
