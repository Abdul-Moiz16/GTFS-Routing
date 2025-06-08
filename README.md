# Routing Engine

## Prerequisites

Before setting up the application, ensure you have the following installed:

1. **Java Development Kit (JDK)**: Version 21 or higher.
2. **Maven**: For building and managing dependencies.
3. **MySQL Database**: Ensure MySQL is installed and running.
4. **SQLite**: For SQLite-based database operations (optional).
5. **JavaFX**: JavaFX sdk installed locally for ensuring a correct functioning of the application.
6. **Environment Variables**: The application uses .env files for configuration.

---

## Setup Instructions

### 1. Clone the Repository

Clone the repository to your local machine:

```bash
git clone <repository-url>
cd routing-engine
```

### 2. Configure the Environment

The application uses a .env file for database configuration. A sample .env.example file is provided in the `src/main/resources` directory. Rename to .env and edit accordingly to the necessary parameters.

#### .env.example File

```properties
STORAGE_DIRECTORY=your/temp/directory  # Path to temporary directory
DB_DRIVER=mysql                        # The choices availabel are either mysql or sqlite
DB_HOST=localhost                      # Your database host (for this project we will use exclusively localhost)
DB_PORT=3306                           # The database port
DB_NAME=routing_engine                 # Name of the database we will use
DB_USER=user_name                      # Name of previously created user
DB_PASS=password                       # User password
```

- Update the values in the .env file to match your database configuration.
- Ensure the `DB_USER` has the necessary permissions to create, modify tables, and insert local files.

### 3. Install Dependencies

Run the following command to install the required dependencies:

```bash
mvn clean install
```

### 4. Set Up the Database

The application requires a MySQL database with the GTFS schema. The schema files are located in the `src/main/resources` directory.

#### Steps:

1. Log in to your MySQL server:

   ```bash
   mysql -u root -p
   ```

2. Create the database:

   ```sql
   CREATE DATABASE routing_engine;
   ```

3. Create the new user and grant all privileges on the database:

   ```sql
   CREATE USER 'user_name'@'localhost' IDENTIFIED BY 'password';
   GRANT ALL PRIVILEGES ON routing_engine.* TO 'user_name'@'localhost';
   FLUSH PRIVILEGES;
   ```

---

## Running the Application

### 1. Build the Application

Run the following command to build the application:

```bash
mvn clean package
```
# Environment Variables Setup Guide

This guide explains how to set up environment variables for the routing application in different development environments.

## Required Environment Variables

The application requires the following environment variables:

- `ROUTING_ENGINE_MYSQL_JDBC`: Database connection string
- `ROUTING_ENGINE_STORAGE_DIRECTORY`: Directory for temporary storage

**Values:**
```
ROUTING_ENGINE_MYSQL_JDBC=jdbc:mysql://routingengine:Secur3passWord@localhost:3306/routing_engine?allowLoadLocalInfile=true
ROUTING_ENGINE_STORAGE_DIRECTORY=/Users/paddu/Uni_Projects/group18/src/tmp
```

## Maven Command Line

### Set for Single Command
```bash
ROUTING_ENGINE_MYSQL_JDBC="jdbc:mysql://routingengine:Secur3passWord@localhost:3306/routing_engine?allowLoadLocalInfile=true" ROUTING_ENGINE_STORAGE_DIRECTORY="/Users/paddu/Uni_Projects/group18/src/tmp" mvn javafx:run
```

## IntelliJ IDEA

### Method 1: Run Configuration
1. Open **Run** → **Edit Configurations...**
2. Select your run configuration (or create a new one)
3. In the **Environment variables** field, click the browse button (📁)
4. Click the **+** button to add new variables:
   - Name: `ROUTING_ENGINE_MYSQL_JDBC`
   - Value: `jdbc:mysql://routingengine:Secur3passWord@localhost:3306/routing_engine?allowLoadLocalInfile=true`
   - Name: `ROUTING_ENGINE_STORAGE_DIRECTORY`
   - Value: `/Users/paddu/Uni_Projects/group18/src/tmp`
5. Click **OK** to save

### Method 2: Maven Tool Window
1. Open the **Maven** tool window (View → Tool Windows → Maven)
2. Navigate to **Plugins** → **javafx** → **javafx:run**
3. Right-click and select **Modify Run Configuration...**
4. Add environment variables as described in Method 1

## Visual Studio Code

### Update launch.json
The project already has a `launch.json` file. To run with environment variables, use the existing "Start" configuration which includes:

```json
{
    "type": "java",
    "name": "Start",
    "request": "launch",
    "mainClass": "nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.Start",
    "projectName": "routing",
    "vmArgs": "--module-path /Users/paddu/Downloads/javafx-sdk-21.0.1/lib --add-modules javafx.controls,javafx.fxml",
    "env": {
        "ROUTING_ENGINE_MYSQL_JDBC": "jdbc:mysql://routingengine:Secur3passWord@localhost:3306/routing_engine?allowLoadLocalInfile=true",
        "ROUTING_ENGINE_STORAGE_DIRECTORY": "/Users/paddu/Uni_Projects/group18/src/tmp"
    }
}
```

<!-- ## Running the Application

### JavaFX Application (Start class)
```bash
mvn javafx:run
```

### Routing Engine
```bash
mvn exec:java
```

### 2. Start the Application

Run the application using the following command:

```bash
java --module-path java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -jar target/routing-2025.jar
``` -->
