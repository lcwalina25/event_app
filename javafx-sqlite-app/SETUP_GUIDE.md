# Sports Events Organizer - Setup Guide

This guide provides detailed instructions for setting up the development environment and running the Sports Events Organizer application.

## Prerequisites

Before starting, ensure you have the following software installed on your system:

- **Java Development Kit (JDK) 17 or higher**
- **Maven 3.6 or higher**
- **Git** (for version control)
- **SQLite** (included as a Maven dependency)

## System Requirements

- **Operating System**: Windows 10/11, macOS, or Linux
- **Memory**: At least 4GB RAM
- **Disk Space**: At least 500MB of free disk space
- **Internet Connection**: Required for map services

## Step-by-Step Setup Guide

### 1. Install Java Development Kit (JDK)

#### For Ubuntu/Debian Linux:
```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

#### For Fedora/RHEL/CentOS:
```bash
sudo dnf install java-17-openjdk-devel
```

#### For macOS (using Homebrew):
```bash
brew install openjdk@17
```

#### For Windows:
Download and install JDK 17 from [Oracle](https://www.oracle.com/java/technologies/downloads/#java17) or [AdoptOpenJDK](https://adoptopenjdk.net/).

Verify your Java installation:
```bash
java -version
```

### 2. Install Maven

#### For Ubuntu/Debian Linux:
```bash
sudo apt install maven
```

#### For Fedora/RHEL/CentOS:
```bash
sudo dnf install maven
```

#### For macOS (using Homebrew):
```bash
brew install maven
```

#### For Windows:
Download Maven from [Apache Maven website](https://maven.apache.org/download.cgi) and follow the [installation instructions](https://maven.apache.org/install.html).

Verify your Maven installation:
```bash
mvn -version
```

### 3. Clone the Repository

If you haven't already cloned the repository:

```bash
git clone https://github.com/your-username/pap2025l-z09-1.git
cd pap2025l-z09-1/javafx-sqlite-app
```

### 4. Configure the Application

#### Database Setup
The application uses SQLite, which doesn't require separate installation. The database file (`application.db`) will be created automatically when the application runs for the first time.

#### Environment Variables (if needed)
If you're using API keys (e.g., for mapping services), set them up as environment variables:

```bash
export MAPS_API_KEY=your_api_key_here
```

For Windows:
```
set MAPS_API_KEY=your_api_key_here
```

### 5. Build the Project

Build the project using Maven:

```bash
mvn clean package
```

This command will:
- Clean previous builds
- Compile the source code
- Run tests
- Package the application into a JAR file

### 6. Run the Application

You can run the application using Maven:

```bash
mvn javafx:run
```

Or directly using the JAR file (replace `x.y.z` with the actual version):

```bash
java -jar target/javafx-sqlite-app-x.y.z.jar
```

## One-Liner to Build and Run

For those who want a quick start, here's a one-liner that builds and runs the application:

```bash
cd /home/mparadow/Desktop/pap2025l-z09-1/javafx-sqlite-app && mvn clean javafx:run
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

## Development Tips

### Recommended IDE Setup

- **IntelliJ IDEA**: Offers excellent support for JavaFX development
- **Eclipse**: Use with e(fx)clipse plugin
- **VS Code**: Use with Java Extension Pack and JavaFX extension

### Debugging

Run the application in debug mode:

```bash
mvn javafx:run@debug
```

### JavaFX Scene Builder

For editing FXML files, consider using [JavaFX Scene Builder](https://gluonhq.com/products/scene-builder/), a visual layout tool.

## Contributing

1. Create a feature branch
2. Make your changes
3. Run tests: `mvn test`
4. Submit a pull request

## Additional Resources

- [JavaFX Documentation](https://openjfx.io/javadoc/17/)
- [Maven Documentation](https://maven.apache.org/guides/index.html)
- [SQLite Documentation](https://www.sqlite.org/docs.html)
