
# Routing Engine

A JavaFX-based public transport routing application that provides route planning capabilities using GTFS (General Transit Feed Specification) data.

## Project Objective

This routing engine allows users to:

- Load GTFS transit data from zip files
- Find optimal routes between two points using public transportation
- Visualize routes on an interactive map of Helsinki
- View detailed route information including stops, transfers, and travel time
- Generate heat maps showing accessibility from a given starting point

## Project Structure

```
├── pom.xml                     # Maven configuration
├── README.md                   # This file
├── src/
│   ├── main/
│   │   ├── java/               # Java source code
│   │   │   └── nl/maastrichtuniversity/fse/dacs/bcs1600/group18/routing/
│   │   │       ├── Start.java                    # JavaFX application entry point
│   │   │       ├── RoutingEngine.java           # Command-line routing engine
│   │   │       ├── backend/                     # Backend services and data access
│   │   │       │   ├── algorithms/              # Routing algorithms (A*, Dijkstra)
│   │   │       │   ├── dao/                     # Data Access Objects
│   │   │       │   ├── db/                      # Database connection utilities
│   │   │       │   ├── enums/                   # Enumerations
│   │   │       │   ├── graph/                   # Graph data structures
│   │   │       │   ├── model/                   # Data models (Stop, Route, Trip, etc.)
│   │   │       │   ├── service/                 # Business logic services
│   │   │       │   └── utils/                   # Utility classes
│   │   │       └── frontend/                    # JavaFX controllers and UI logic
│   │   └── resources/          # FXML files, database schemas, and static resources
│   └── test/                   # Unit tests
└── target/                     # Compiled classes and build artifacts
```

## Routing Backend Efficiency

The routing backend has been optimized for performance through several key architectural decisions:

### 1. **Graph-Based Data Structure**

- **Stop Graph**: Builds an in-memory graph where stops are nodes and transit connections are edges
- **Connection Weights**: Edges contain travel time, waiting time, and transfer penalties
- **Memory Optimization**: Only essential routing data is kept in memory, reducing memory footprint

### 2. **Advanced Routing Algorithms**

- **A* Algorithm**: Uses geographical distance as heuristic for faster pathfinding
- **Dijkstra's Algorithm**: Fallback for guaranteed shortest path when heuristic isn't suitable
- **Multi-criteria Optimization**: Balances travel time, number of transfers, and walking distance

### 3. **Database Optimization**

- **Indexed Queries**: Strategic database indexes on frequently queried fields (stop_id, route_id, trip_id)
- **Connection Pooling**: Efficient database connection management to reduce overhead
- **Batch Loading**: GTFS data is loaded in batches to minimize database round trips
- **Prepared Statements**: Prevent SQL injection and improve query performance
- **Partitions**: stop_times table split in partitions to reduce time for look-ups

### 4. **Caching Strategies**

- **In-Memory Caching**: Frequently accessed stops and routes are cached in memory
- **Query Result Caching**: Common routing queries are cached to avoid recomputation

## Prerequisites

- **Java Development Kit (JDK)**: Version 21 or higher
- **Maven**: For building and managing dependencies
- **MySQL Database**: Ensure MySQL is installed and running
- **JavaFX SDK**: For the graphical user interface
- **GTFS Data**: A valid GTFS zip file (e.g., Helsinki transit data)

## How to Run the Application

### 1. Setup Database

Create a MySQL database and user:

```sql
CREATE DATABASE routing_engine;
CREATE USER 'user_name'@'localhost' IDENTIFIED BY 'password';
GRANT ALL PRIVILEGES ON routing_engine.* TO 'user_name'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Configure Environment

The application requires the following environment variables:

- `ROUTING_ENGINE_MYSQL_JDBC`: Database connection string
- `ROUTING_ENGINE_STORAGE_DIRECTORY`: Directory for temporary storage

**Values:**

```
ROUTING_ENGINE_MYSQL_JDBC=jdbc:mysql://routingengine:Secur3passWord@localhost:3306/routing_engine?allowLoadLocalInfile=true
ROUTING_ENGINE_STORAGE_DIRECTORY=/Users/paddu/Uni_Projects/group18/src/tmp
```

#### Maven Command Line

**Set for Single Command**

```bash
ROUTING_ENGINE_MYSQL_JDBC="jdbc:mysql://routingengine:Secur3passWord@localhost:3306/routing_engine?allowLoadLocalInfile=true" ROUTING_ENGINE_STORAGE_DIRECTORY="/Users/paddu/Uni_Projects/group18/src/tmp" mvn javafx:run
```

#### IntelliJ IDEA

##### Method 1: Run Configuration

1. Open **Run** → **Edit Configurations...**
2. Select your run configuration (or create a new one)
3. In the **Environment variables** field, click the browse button (📁)
4. Click the **+** button to add new variables:
   - Name: `ROUTING_ENGINE_MYSQL_JDBC`
   - Value: `jdbc:mysql://routingengine:Secur3passWord@localhost:3306/routing_engine?allowLoadLocalInfile=true`
   - Name: `ROUTING_ENGINE_STORAGE_DIRECTORY`
   - Value: `/Users/paddu/Uni_Projects/group18/src/tmp`
5. Click **OK** to save

##### Method 2: Maven Tool Window

1. Open the **Maven** tool window (View → Tool Windows → Maven)
2. Navigate to **Plugins** → **javafx** → **javafx:run**
3. Right-click and select **Modify Run Configuration...**
4. Add environment variables as described in Method 1

#### Visual Studio Code

##### Update launch.json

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

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run the Application

#### Option A: JavaFX GUI Application (Recommended)

```bash
mvn javafx:run
```

This will start the graphical interface where you can:

1. Load a GTFS zip file using the file browser
2. Use the interactive map to plan routes
3. View route details and stop information

#### Option B: Command-Line Interface

```bash
mvn exec:java
```

This starts the command-line routing engine that accepts JSON requests via stdin.

### 5. Using the Application

1. **Load GTFS Data**: Select a GTFS zip file when prompted
2. **Plan Routes**:
   - Select "Routing" from the dropdown menu
   - Click on the map to set start and end points
3. **View Information**: Select "Stop Info" to click on stops and view details
4. **Generate Heat Maps**: Select "Heat Map" to visualize accessibility from a point

## Key Features

- **Interactive Map**: Navigate Helsinki with offline tile support
- **Multiple Routing Options**: Find routes with shortest time or least transfers
- **Real-time Visualization**: See routes and stops highlighted on the map
- **GTFS Compatibility**: Works with standard GTFS transit data formats
- **Database Integration**: Efficient storage and querying of transit data
- **High-Performance Routing**: Optimized algorithms capable of handling large transit networks

## Performance Characteristics

- **Route Calculation**: Typically under 100ms for Helsinki metropolitan area
- **Memory Usage**: Efficient graph representation using ~200MB for full Helsinki GTFS data
- **Scalability**: Handles networks with 10,000+ stops and 100,000+ stop times
- **Database Queries**: Optimized queries with sub-second response times

## Main Classes

- `Start`: JavaFX application launcher
- `RoutingEngine`: Command-line interface
- `GtfsService`: GTFS data loading and processing
- `RoutingService`: Route calculation logic
- `MainController`: Main UI controller
- `ShortestPathAlgorithms`: Optimized pathfinding algorithms
- `Graph`: Efficient graph data structure for transit network