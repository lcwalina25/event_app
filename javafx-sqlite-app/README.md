# JavaFX SQLite Application Template

A template project for a JavaFX application with SQLite database integration using Maven.

## Project Structure

```
javafx-sqlite-app/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── example/
│   │               ├── App.java          # Main application class
│   │               └── DatabaseManager.java  # SQLite database operations
│   └── test/
│       └── java/
│           └── com/
│               └── example/
│                   └── AppTest.java      # Unit tests
└── pom.xml         # Maven configuration
```

## Features

- JavaFX GUI with buttons, text area, and layout components
- SQLite database integration
- Database operations:
  - Create a table
  - Insert sample data
  - Query and display data
- JUnit tests for database operations

## Requirements

- Java 11 or higher
- Maven 3.6 or higher

## Getting Started

1. Clone or download this repository

2. Build the project:
   ```
   mvn clean package
   ```

3. Run the application:
   ```
   mvn javafx:run
   ```

## Working with the Project

### Database Location

The SQLite database file (`application.db`) will be created in the project's root directory when the application is run for the first time.

### Customizing the Application

- Modify `App.java` to change the UI layout or add more functionality
- Extend `DatabaseManager.java` to add more database operations
- Update the database schema in the `createTable()` method to fit your needs

### Running Tests

```
mvn test
```

## Dependencies

- JavaFX 17.0.2
- SQLite JDBC 3.41.2.0
- JUnit 4.13.2

## License

This project is open source and available under the MIT License.
