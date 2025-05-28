package com.example.controller;

import com.example.model.Notification;
import com.example.service.NotificationService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.util.List;
import java.util.function.Consumer;
import java.time.format.DateTimeFormatter;

import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Controller for managing notifications in the application.
 * Handles displaying notifications, marking them as read, and navigating to related content.
 */
public class NotificationsController {

    @FXML private ListView<Notification> notificationsList;
    @FXML private Button homeButton;
    @FXML private Region spacer;

    private NotificationService notificationService;
    private int userId;
    private Consumer<Void> onHome;

    public void setData(NotificationService notificationService, int userId, Consumer<Void> onHome) {
        this.notificationService = notificationService;
        this.userId = userId;
        this.onHome = onHome;
        if (notificationsList != null) {
            loadNotifications();
        }
    }

    @FXML
    private void initialize() {
        notificationsList.setCellFactory(listView -> new ListCell<Notification>() {
            @Override
            protected void updateItem(Notification n, boolean empty) {
                super.updateItem(n, empty);
                if (empty || n == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox row = new HBox(10);
                    row.setStyle("-fx-alignment: center-left;");
                    Label icon = new Label(n.isRead() ? "" : "🆕");
                    icon.setStyle("-fx-font-size: 14px;");
                    Label content = new Label(n.getContent());
                    content.setStyle(n.isRead() ? "-fx-text-fill: #888;" : "-fx-font-weight: bold;");
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                    Label date = new Label(n.getCreatedAt().format(formatter));
                    date.setStyle("-fx-font-size: 10px; -fx-text-fill: #999;");
                    Button markReadBtn = new Button(n.isRead() ? "Read" : "Mark as read");
                    markReadBtn.setDisable(n.isRead());
                    markReadBtn.setOnAction(e -> {
                        notificationService.markAsRead(n.getId());
                        loadNotifications();
                    });
                    row.getChildren().addAll(icon, content, date, markReadBtn);
                    setGraphic(row);

                    // Double-click navigation
                    setOnMouseClicked(event -> {
                        if (event.getClickCount() == 2 && !isEmpty()) {
                            if ("friend_request".equals(n.getType())) {
                                openInvitationsWindow();
                            } else if (n.isEventRelated() && n.getRelatedId() != null) {
                                System.out.println("Navigate to event with ID: " + n.getRelatedId());
                            } else if (n.isFriendRelated() && n.getRelatedId() != null) {
                                System.out.println("Navigate to user with ID: " + n.getRelatedId());
                            }
                        }
                    });
                }
            }
        });

        if (notificationService != null) {
            loadNotifications();
        }
        homeButton.setOnAction(e -> {
            if (onHome != null) onHome.accept(null);
        });
    }

    /**
     * Opens the invitations window.
     * Replace this with your actual navigation logic.
     */
    private void openInvitationsWindow() {
        System.out.println("Open invitations window");
    }

    private void loadNotifications() {
        if (notificationService == null) return;
        List<Notification> notifications = notificationService.getNotificationsForUser(userId);
        ObservableList<Notification> items = FXCollections.observableArrayList(notifications);
        notificationsList.setItems(items);
    }

    /**
     * Static method to update notification badges in the menu.
     */
    public static void updateNotificationBadgesStatic(
            NotificationService notificationService,
            int currentUserId,
            String currentUsername,
            MenuButton userMenu,
            MenuItem notificationsItem) {
        if (notificationService != null && currentUserId > 0) {
            boolean hasUnread = notificationService.getNotificationsForUser(currentUserId)
                    .stream().anyMatch(n -> !n.isRead());
            if (hasUnread) {
                Circle redCircle = new Circle(5, Color.RED);
                userMenu.setText(currentUsername);
                userMenu.setGraphic(redCircle);
                Label notifLabel = new Label("Notifications");
                notifLabel.setGraphic(new Circle(5, Color.RED));
                notificationsItem.setGraphic(new Circle(5, Color.RED));
                notificationsItem.setText("Notifications");
            } else {
                userMenu.setText(currentUsername);
                userMenu.setGraphic(null);
                notificationsItem.setText("Notifications");
                notificationsItem.setGraphic(null);
            }
        }
    }
}
