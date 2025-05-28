# Sports Events Organizer

A JavaFX application for organizing and participating in sports events. This project structure is based on the preliminary specifications from Group Z09.

## Project Overview

The Sports Events Organizer application allows users to create, discover, and join sports events in their area. It features an interactive map, user profiles, event management, messaging, and more.

## Project Structure

```
javafx-sqlite-app/
├── application.db
├── pom.xml
├── README.md
├── SETUP_GUIDE.md
├── HOW_TO_INSTALL.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           ├── App.java
│   │   │           ├── DatabaseManager.java
│   │   │           ├── controller/
│   │   │           │   ├── BaseController.java
│   │   │           │   ├── ChatController.java
│   │   │           │   ├── CreateEventController.java
│   │   │           │   ├── EventDetailsController.java
│   │   │           │   ├── FriendController.java
│   │   │           │   ├── LoginController.java
│   │   │           │   ├── MapView.java
│   │   │           │   ├── NotificationsController.java
│   │   │           │   ├── OrganizerRatingController.java
│   │   │           │   ├── ProfileEditorController.java
│   │   │           │   ├── RatingDialogController.java
│   │   │           │   └── RegisterController.java
│   │   │           ├── model/
│   │   │           │   ├── Event.java
│   │   │           │   ├── Message.java
│   │   │           │   ├── Notification.java
│   │   │           │   ├── Review.java
│   │   │           │   └── User.java
│   │   │           ├── service/
│   │   │           │   ├── ChatService.java
│   │   │           │   ├── EventService.java
│   │   │           │   ├── FriendService.java
│   │   │           │   ├── MapService.java
│   │   │           │   ├── NotificationService.java
│   │   │           │   ├── ReviewService.java
│   │   │           │   └── UserService.java
│   │   │           └── util/
│   │   │               └── SportTypeUtil.java
│   │   └── resources/
│   │       ├── main_map.html
│   │       └── com/
│   │           └── example/
│   │               └── view/
│   │                   ├── CreateEventForm.fxml
│   │                   ├── EventDetails.fxml
│   │                   ├── login.fxml
│   │                   ├── Notifications.fxml
│   │                   ├── OrganizerRating.fxml
│   │                   ├── ProfileEditor.fxml
│   │                   ├── RatingDialog.fxml
│   │                   └── register.fxml
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   ├── AppTest.java
│                   ├── controller/
│                   ├── model/
│                   └── service/
└── target/
    └── classes/
```


## Technologies Used

- **Frontend**: JavaFX, JFoenix, WebView
- **Backend**: Java 17+, JDBC
- **Database**: SQLite
- **Other**: Maven, FXML

# Sports Events Organizer - Setup Guide

This guide provides detailed instructions for setting up the development environment and running the Sports Events Organizer application.

## Prerequisites
- **Git**

Follow the setup guide for more info

## System Requirements

- **Operating System**: Windows 10/11 or Linux (Ubuntu tested)
- **Internet Connection**: Required for map services

## Step-by-Step Setup Guide

### 1. Install Java Development Kit (JDK)

#### For Ubuntu/Debian Linux:
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```
### 2. Install Maven

#### For Ubuntu/Debian Linux:
```bash
sudo apt install maven
```

### 3. Clone the Repository

If you haven't already cloned the repository:

```bash
git clone https://github.com/your-username/pap2025l-z09-1.git
cd pap2025l-z09-1/javafx-sqlite-app
```



### 4. Build the Project

Build the project using Maven:

```bash
mvn clean package
```

This command will:
- Clean previous builds
- Compile the source code
- Run tests
- Package the application into a JAR file

### 5. Run the Application

You can run the application using Maven:

```bash
mvn javafx:run
```

## One-Liner to Build and Run

For those who want a quick start, here's a one-liner that builds and runs the application:

```bash
cd .../pap2025l-z09-1/javafx-sqlite-app && mvn clean javafx:run
```

## Troubleshooting

### Common Issues and Solutions

#### JavaFX Module Not Found
If you encounter an error like "Error: JavaFX runtime components are missing":

```bash
mvn javafx:run
```

#### Database Connection Issues
If the application fails to connect to the database, ensure you have write permissions in the application directory.

#### Map Services Not Loading
- Check your internet connection
- Verify API keys are correctly set up (if applicable)
- Try clearing your browser cache

#### Build Errors
If Maven build fails:

```bash
mvn clean package -U
```

The `-U` flag forces Maven to check for updated dependencies.

#### Database inconsistencies/problems
Delete application.db file from the main directory


## Additional Resources

- [JavaFX Documentation](https://openjfx.io/javadoc/17/)
- [Maven Documentation](https://maven.apache.org/guides/index.html)
- [SQLite Documentation](https://www.sqlite.org/docs.html)
