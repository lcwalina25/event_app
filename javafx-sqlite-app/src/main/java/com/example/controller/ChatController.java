package com.example.controller;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.example.model.Message;
import com.example.model.User;
import com.example.service.ChatService;
import com.example.service.UserService;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controller for managing chat windows and messaging functionality.
 */
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public ChatController(ChatService chatService, UserService userService) {
        this.chatService = chatService;
        this.userService = userService;
    }

    /**
     * Opens a chat window for conversation between current user and target user.
     */
    public void openChatWindow(int currentUserId, User targetUser, Stage parentStage) {
        Stage chatStage = new Stage();
        chatStage.initModality(Modality.NONE);
        chatStage.initOwner(parentStage);
        chatStage.setTitle("Chat with " + targetUser.getUsername());

        BorderPane chatLayout = new BorderPane();
        chatLayout.setPadding(new Insets(10));

        // Header with user info
        Label headerLabel = new Label("Chatting with: " + targetUser.getUsername());
        headerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        chatLayout.setTop(headerLabel);

        // Messages area
        VBox messagesContainer = new VBox(5);
        messagesContainer.setPadding(new Insets(10));

        ScrollPane messagesScrollPane = new ScrollPane(messagesContainer);
        messagesScrollPane.setFitToWidth(true);
        messagesScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        messagesScrollPane.setPrefHeight(400);

        chatLayout.setCenter(messagesScrollPane);

        // Input area
        HBox inputArea = new HBox(10);
        inputArea.setPadding(new Insets(10, 0, 0, 0));
        inputArea.setAlignment(Pos.CENTER);

        TextField messageInput = new TextField();
        messageInput.setPromptText("Type your message...");
        HBox.setHgrow(messageInput, Priority.ALWAYS);

        Button sendButton = new Button("Send");
        sendButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");

        inputArea.getChildren().addAll(messageInput, sendButton);
        chatLayout.setBottom(inputArea);

        // Load existing messages
        loadMessages(currentUserId, targetUser.getId(), messagesContainer, messagesScrollPane);

        // Send message action
        Runnable sendMessage = () -> {
            String content = messageInput.getText().trim();
            if (!content.isEmpty()) {
                Message sentMessage = chatService.sendDirectMessage(currentUserId, targetUser.getId(), content);
                if (sentMessage != null) {
                    messageInput.clear();
                    // Reload messages to show the new one
                    loadMessages(currentUserId, targetUser.getId(), messagesContainer, messagesScrollPane);
                }
            }
        };

        sendButton.setOnAction(e -> sendMessage.run());
        messageInput.setOnAction(e -> sendMessage.run());

        // Refresh button
        Button refreshButton = new Button("Refresh");
        refreshButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        refreshButton.setOnAction(e -> loadMessages(currentUserId, targetUser.getId(), messagesContainer, messagesScrollPane));

        // Add refresh button to header
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.getChildren().addAll(headerLabel, refreshButton);
        chatLayout.setTop(headerBox);

        Scene chatScene = new Scene(chatLayout, 500, 600);
        chatStage.setScene(chatScene);
        chatStage.show();

        // Focus on input field
        Platform.runLater(() -> messageInput.requestFocus());
    }

    /**
     * Loads and displays messages between two users.
     */
    private void loadMessages(int currentUserId, int targetUserId, VBox messagesContainer, ScrollPane scrollPane) {
        messagesContainer.getChildren().clear();

        // Get messages (most recent first, so we reverse the order for display)
        List<Message> messages = chatService.getDirectMessages(currentUserId, targetUserId, 50, 0);

        if (messages.isEmpty()) {
            Label noMessagesLabel = new Label("No messages yet. Start the conversation!");
            noMessagesLabel.setStyle("-fx-text-fill: #666; -fx-font-style: italic;");
            messagesContainer.getChildren().add(noMessagesLabel);
        } else {
            // Reverse the list to show oldest messages first
            for (int i = messages.size() - 1; i >= 0; i--) {
                Message message = messages.get(i);
                VBox messageBox = createMessageBubble(message, currentUserId);
                messagesContainer.getChildren().add(messageBox);
            }
        }

        // Scroll to bottom
        Platform.runLater(() -> scrollPane.setVvalue(1.0));
    }

    /**
     * Creates a message bubble UI component.
     */
    private VBox createMessageBubble(Message message, int currentUserId) {
        VBox messageBox = new VBox(2);
        messageBox.setPadding(new Insets(5));

        boolean isOwnMessage = message.getSenderId() == currentUserId;

        // Message content
        Label contentLabel = new Label(message.getContent());
        contentLabel.setWrapText(true);
        contentLabel.setMaxWidth(300);
        contentLabel.setPadding(new Insets(8, 12, 8, 12));

        if (isOwnMessage) {
            // Own messages - blue, right aligned
            contentLabel.setStyle(
                "-fx-background-color: #2196F3; " +
                "-fx-text-fill: white; " +
                "-fx-background-radius: 15px;"
            );
            messageBox.setAlignment(Pos.CENTER_RIGHT);
        } else {
            // Other's messages - gray, left aligned
            contentLabel.setStyle(
                "-fx-background-color: #E0E0E0; " +
                "-fx-text-fill: black; " +
                "-fx-background-radius: 15px;"
            );
            messageBox.setAlignment(Pos.CENTER_LEFT);
        }

        // Timestamp
        Label timeLabel = new Label(message.getSentAt().format(timeFormatter));
        timeLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #666;");

        if (isOwnMessage) {
            timeLabel.setAlignment(Pos.CENTER_RIGHT);
        } else {
            timeLabel.setAlignment(Pos.CENTER_LEFT);
        }

        messageBox.getChildren().addAll(contentLabel, timeLabel);
        return messageBox;
    }

    /**
     * Creates a simple chat window for quick messaging.
     */
    public void openQuickChat(int currentUserId, int targetUserId, String targetUsername, Stage parentStage) {
        // Get target user info
        User targetUser = new User();
        targetUser.setId(targetUserId);
        targetUser.setUsername(targetUsername);

        openChatWindow(currentUserId, targetUser, parentStage);
    }
}
