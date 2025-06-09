package com.example.controller;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

import com.example.model.Notification;
import com.example.model.User;
import com.example.service.FriendService;
import com.example.service.NotificationService;
import com.example.service.UserStatisticsService;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Controller for managing friend-related GUI logic.
 * Connects FriendService with the JavaFX interface.
 */
public class FriendController {

    private final FriendService friendService;
    private final NotificationService notificationService;
    private final UserStatisticsService userStatisticsService;
    private BiConsumer<Integer, User> chatOpener; // Callback to open chat

    public FriendController(FriendService friendService, NotificationService notificationService, UserStatisticsService userStatisticsService) {
        this.friendService = friendService;
        this.notificationService = notificationService;
        this.userStatisticsService = userStatisticsService;
    }

    public FriendController(FriendService friendService, NotificationService notificationService) {
        this.friendService = friendService;
        this.notificationService = notificationService;
        this.userStatisticsService = null;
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
                VBox userContainer = createUserDisplayWithStats(u, userId);

                // Create action buttons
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

                HBox actionButtons = new HBox(10, messageBtn, removeBtn);
                userContainer.getChildren().add(actionButtons);

                container.getChildren().add(userContainer);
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
                VBox userContainer = createUserDisplayWithStats(u, userId);

                // Create action buttons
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

                HBox actionButtons = new HBox(10, acceptBtn, rejectBtn);
                userContainer.getChildren().add(actionButtons);

                container.getChildren().add(userContainer);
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

    /**
     * Creates a user display container with expandable statistics
     */
    private VBox createUserDisplayWithStats(User user, int currentUserId) {
        VBox userContainer = new VBox(5);
        userContainer.setPadding(new Insets(10));
        userContainer.setStyle("-fx-border-color: #ddd; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-color: #f9f9f9;");

        // User name (clickable to show/hide stats)
        Label nameLabel = new Label(user.getUsername());
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-cursor: hand;");

        // Statistics container (initially hidden)
        VBox statsContainer = new VBox(3);
        statsContainer.setVisible(false);
        statsContainer.setManaged(false);
        statsContainer.setPadding(new Insets(5, 0, 0, 10));
        statsContainer.setStyle("-fx-background-color: #f0f0f0; -fx-border-radius: 3; -fx-padding: 5;");

        // Toggle stats visibility on name click
        nameLabel.setOnMouseClicked(e -> {
            boolean isVisible = statsContainer.isVisible();
            statsContainer.setVisible(!isVisible);
            statsContainer.setManaged(!isVisible);

            if (!isVisible && userStatisticsService != null) {
                // Load and display statistics
                loadUserStatistics(statsContainer, user.getId());
            }
        });

        userContainer.getChildren().addAll(nameLabel, statsContainer);
        return userContainer;
    }

    /**
     * Loads user statistics into the stats container
     */
    private void loadUserStatistics(VBox statsContainer, int userId) {
        if (userStatisticsService == null) {
            Label noStatsLabel = new Label("Statistics service not available");
            noStatsLabel.setTextFill(Color.GRAY);
            statsContainer.getChildren().clear();
            statsContainer.getChildren().add(noStatsLabel);
            return;
        }

        try {
            Map<String, Object> stats = userStatisticsService.getUserStatistics(userId);

            statsContainer.getChildren().clear();

            // Add statistics labels
            addStatLabel(statsContainer, "📅 Events Participated", stats.get("eventsParticipated").toString());
            addStatLabel(statsContainer, "🎯 Events Created", stats.get("eventsCreated").toString());
            addStatLabel(statsContainer, "👥 Friends", stats.get("friendsCount").toString());
            addStatLabel(statsContainer, "🏆 Favorite Sport", stats.get("favoriteSport").toString());

            double avgRating = (Double) stats.get("averageRating");
            if (avgRating > 0) {
                addStatLabel(statsContainer, "⭐ Avg Rating Given", String.format("%.2f", avgRating));
            }

            double orgRating = (Double) stats.get("organizerRating");
            if (orgRating > 0) {
                addStatLabel(statsContainer, "⭐ Organizer Rating", String.format("%.2f", orgRating));
            }

            addStatLabel(statsContainer, "💬 Total Reviews", stats.get("totalReviews").toString());

        } catch (Exception e) {
            Label errorLabel = new Label("Error loading statistics");
            errorLabel.setTextFill(Color.RED);
            statsContainer.getChildren().clear();
            statsContainer.getChildren().add(errorLabel);
            System.err.println("Error loading user statistics: " + e.getMessage());
        }
    }

    /**
     * Helper method to add a statistic label
     */
    private void addStatLabel(VBox container, String label, String value) {
        Label statLabel = new Label(label + ": " + value);
        statLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");
        container.getChildren().add(statLabel);
    }

}
