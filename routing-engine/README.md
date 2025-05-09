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

### 2. Start the Application

Run the application using the following command:

```bash
java --module-path java --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml -jar target/routing-2025.jar
```
