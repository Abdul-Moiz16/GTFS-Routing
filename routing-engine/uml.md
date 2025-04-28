```mermaid

classDiagram
    %% Core entry point
    class RoutingEngine {
      +static main(String[] args)
    }

    %% CLI
    interface Command {
      +Object execute(Object request)
    }
    class CommandFactory {
      +static Command forRequest(Map<?,?> request)
    }
    class LoadCommand {
      +Object execute(Object request)
    }
    class RouteCommand {
      -RoutingStrategy strategy
      +RouteCommand(RoutingStrategy)
      +Object execute(Object request)
    }

    %% DAO
    interface StorageFactory {
      +Connection createConnection()
      +StopDao createStopDao(Connection)
    }
    class MySqlStorageFactory {
      -String jdbcUrl
      +MySqlStorageFactory(String)
      +Connection createConnection()
      +StopDao createStopDao(Connection)
    }
    class SqliteStorageFactory {
      -String filePath
      +SqliteStorageFactory(String)
      +Connection createConnection()
      +StopDao createStopDao(Connection)
    }
    interface StopDao {
      +void insertStop(Point, String)
      +List<String> findNearestStops(Point, int)
    }
    class MySqlStopDao
    class SqliteStopDao

    %% GTFS loader
    abstract class GtfsLoader {
      +final void load(Path)
      #void unzip(Path)
      #void parseCsvs()
      #abstract void populateDatabase()
      #abstract void finalizeIndexes()
    }
    class MySqlGtfsLoader {
      -Connection conn
      +MySqlGtfsLoader(Connection)
      #void populateDatabase()
      #void finalizeIndexes()
    }
    class SqliteGtfsLoader {
      -Connection conn
      +SqliteGtfsLoader(Connection)
      #void populateDatabase()
      #void finalizeIndexes()
    }

    %% Model
    class Point {
      -double lat
      -double lon
      +Point(double, double)
      +double getLat()
      +double getLon()
    }
    class RouteStep {
      +enum Mode {WALK, RIDE}
      -Mode mode
      -Point to
      -int durationMinutes
      -LocalTime startTime
      +RouteStep(Mode, Point, int, LocalTime)
    }
    class Route {
      -List~RouteStep~ steps
      +Route(List~RouteStep~)
      +List~RouteStep~ getSteps()
    }

    %% Strategy
    interface RoutingStrategy {
      +Route compute(Point, Point, LocalTime)
    }
    class DijkstraStrategy
    class AStarStrategy

    %% GUI
    class MainController {
      +MainController()
      +void onFindRouteClicked(...)
    }
    class MapView {
      +MapView()
      +void displayRoute(Route)
    }
    class HeatmapView {
      +HeatmapView()
      +void updateHeatmap(Map~Point,Integer~)
    }

    %% Inheritance / Implementation
    Command <|.. LoadCommand
    Command <|.. RouteCommand
    StorageFactory <|.. MySqlStorageFactory
    StorageFactory <|.. SqliteStorageFactory
    StopDao <|.. MySqlStopDao
    StopDao <|.. SqliteStopDao
    GtfsLoader <|.. MySqlGtfsLoader
    GtfsLoader <|.. SqliteGtfsLoader
    RoutingStrategy <|.. DijkstraStrategy
    RoutingStrategy <|.. AStarStrategy

    %% Associations
    RoutingEngine --> CommandFactory
    RoutingEngine --> StorageFactory
    RoutingEngine --> RoutingStrategy
    RouteCommand --> RoutingStrategy
    CommandFactory --> Command
    MySqlStorageFactory --> StopDao
    SqliteStorageFactory --> StopDao
    Route --> RouteStep
    RouteStep --> Point
    MainController --> MapView
    MainController --> HeatmapView
    MainController --> RoutingStrategy
```
