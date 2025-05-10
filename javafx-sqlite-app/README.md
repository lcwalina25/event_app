# Sports Events Organizer

A JavaFX application for organizing and participating in sports events. This project structure is based on the preliminary specifications from Group Z09.

## Project Overview

The Sports Events Organizer application allows users to create, discover, and join sports events in their area. It features an interactive map, user profiles, event management, messaging, and more.

## Project Structure

```
javafx-sqlite-app/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── example/
│   │               ├── App.java                  # Main application class
│   │               ├── DatabaseManager.java      # SQLite database operations
│   │               ├── controller/               # UI controllers
│   │               │   └── BaseController.java   # Base controller class
│   │               ├── model/                    # Data models
│   │               │   ├── User.java             # User model
│   │               │   ├── Event.java            # Event model
│   │               │   ├── Message.java          # Message model
│   │               │   ├── Notification.java     # Notification model
│   │               │   └── Review.java           # Review model
│   │               ├── service/                  # Business logic services
│   │               │   ├── UserService.java      # User auth & profile management
│   │               │   ├── EventService.java     # Event management
│   │               │   ├── MapService.java       # Map and geolocation
│   │               │   ├── ChatService.java      # Messaging functionality
│   │               │   └── ReviewService.java    # Reviews and ratings
│   │               ├── utils/                    # Utility classes
│   │               └── view/                     # FXML views
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── AppTest.java              # Unit tests
└── pom.xml                                       # Maven configuration
```

## Modules and Responsibilities

### 1. Authentication and User Profiles (Mateusz)
- User registration and login
- Profile editing
- Notification system

### 2. Event Management (Michał)
- Event creation
- Event search and filters
- Joining/leaving events

### 3. Map Integration (Dominik)
- Interactive map with event locations
- Geolocation services
- Rating and review system
- Calendar export

### 4. Messaging and Social (Łukasz)
- Direct and group messaging
- Friend management
- User statistics

## Technologies Used

- **Frontend**: JavaFX, JFoenix, ControlsFX, SceneBuilder
- **Backend**: Java 17+, Spring Core, Hibernate/JPA, JDBC
- **Database**: SQLite
- **Communication**: WebSockets (Tyrus), Jackson/GSON
- **Other**: Maven, JUnit

## Implementation Notes

This project is currently a template with the basic structure in place. The following areas are marked for implementation:

1. **Authentication Module**: 
   - Complete `UserService` with actual authentication logic
   - Implement login and registration screens
   - Add profile management

2. **Event Management Module**:
   - Implement event creation form
   - Build search and filter functionality
   - Add event joining mechanism

3. **Map Integration**:
   - Connect to mapping service API
   - Implement geolocation services
   - Add calendar export functionality

4. **Messaging Module**:
   - Implement WebSocket communication
   - Create chat UI components
   - Add friend management features

## Getting Started

1. Clone the repository
2. Build the project:
   ```
   mvn clean package
   ```
3. Run the application:
   ```
   mvn javafx:run
   ```

## Requirements

- Java 17 or higher
- Maven 3.6 or higher
- Internet connection (for map services)
