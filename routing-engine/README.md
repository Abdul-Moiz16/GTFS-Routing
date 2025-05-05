# Routing Engine

## Prerequisites

Before setting up the application, ensure you have the following installed:

1. **Java Development Kit (JDK)**: Version 21 or higher.
2. **Maven**: For building and managing dependencies.
3. **MySQL Database**: Ensure MySQL is installed and running.
4. **SQLite**: For SQLite-based database operations (optional).
5. **Environment Variables**: The application uses .env files for configuration.

---

## Setup Instructions

### 1. Clone the Repository

Clone the repository to your local machine:

```bash
git clone <repository-url>
cd routing-engine
```

### 2. Configure the Environment

The application uses a .env file for database configuration. A sample .env file is provided in the `src/main/resources` directory.

#### Example .env File

```properties
STORAGE_DIRECTORY=/path/to/storage
DB_DRIVER=mysql
DB_HOST=localhost
DB_PORT=3306
DB_NAME=routing_engine
DB_USER=routingengine
DB_PASS=Secur3passWord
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
   mysql -u <username> -p
   ```

2. Create the database:

   ```sql
   CREATE DATABASE routing_engine;
   ```

---

## Running the Application

### 1. Build the Application

Run the following command to build the application:

```bash
mvn package
```

### 2. Start the Application

Run the application using the following command:

```bash
java -jar target/routing-2025.jar
```

### 3. Interact with the Application

The application accepts JSON-based requests via standard input. Example commands include:

- **Ping**:

  ```json
  {"ping": "hello"}
  ```

  Response:

  ```json
  {"ok": {"pong": "hello"}}
  ```

- **Load GTFS Data**:

  ```json
  {"load": "path/to/gtfs.zip"}
  ```

  Response:

  ```json
  {"ok": "loaded"}
  ```

- **Route Request**:

  ```json
  {
    "routeFrom": {"lat": 50.8503, "lon": 4.3517},
    "to": {"lat": 50.9375, "lon": 6.9603},
    "startingAt": "08:00:00"
  }
  ```
