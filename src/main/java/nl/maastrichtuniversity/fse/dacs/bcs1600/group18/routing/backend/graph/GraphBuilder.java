package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.StopTime;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Transfer;

public class GraphBuilder {
    private final DaoFactory daoFactory;
    private final Map<String, Stop> stopMap = new HashMap<>();
    private static final double SECONDS_TO_MINUTES = 1.0 / 60.0;

    public GraphBuilder(DaoFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Graph buildGraph() throws SQLException {
        Graph graph = new Graph();
        addStopNodes(graph);
        buildTripEdges(graph);
        buildTransferEdges(graph);
        return graph;
    }

    private void addStopNodes(Graph graph) throws SQLException {
        List<Stop> stops = daoFactory.getStopDao().findAll();
        for (Stop stop : stops) {
            graph.addStopNode(new StopNode(
                    Integer.parseInt(stop.getStopId()),
                    stop.getStopName(),
                    stop.getLat(),
                    stop.getLon()));
        }
    }

    private void buildTripEdges(Graph graph) throws SQLException {
        int edgeCounter = 0;

        List<ConnectionEdge> connectionEdges = daoFactory.getTripDao().findAllConnectionEdges();
        for (ConnectionEdge edge : connectionEdges) {
            graph.addEdge(edge);
            edgeCounter++;
        }

        System.err.println("Trip edges added: " + edgeCounter);
    }

    private void buildTransferEdges(Graph graph) throws SQLException {
        int transferEdgeCount = 0;
        List<Transfer> transfers = daoFactory.getTransferDao().findAll();
        for (Transfer transfer : transfers) {
            Stop fromStop = stopMap.get(transfer.getFromStopId());
            Stop toStop = stopMap.get(transfer.getToStopId());

            if (fromStop == null || toStop == null)
                continue;

            int seconds = transfer.getMinTransferTime();

            double minutes = Math.ceil(seconds * SECONDS_TO_MINUTES);
            if (minutes < 0)
                continue;

            ConnectionEdge edge = new ConnectionEdge(
                    Integer.parseInt(fromStop.getStopId()),
                    Integer.parseInt(toStop.getStopId()),
                    minutes,
                    RouteType.TRANSIT);

            graph.addEdge(edge);
            transferEdgeCount++;
        }

        System.err.println("Transfer edges added: " + transferEdgeCount);
    }

    public Graph buildMultimodalGraph(double startLat, double startLon,
            double destLat, double destLon,
            double walkingSpeedKmh,
            LocalTime startTime) throws SQLException {
        Graph graph = new Graph();

        // Create virtual nodes for start and destination
        int startNodeId = -1; // Use negative IDs for virtual nodes
        int endNodeId = -2;

        graph.addStopNode(new StopNode(startNodeId, "Start Point", startLat, startLon));
        graph.addStopNode(new StopNode(endNodeId, "Destination Point", destLat, destLon));

        // Find stops within walking distance (e.g., 1km) of start and end points
        List<Stop> nearStartStops = daoFactory.getStopDao().findStopsNear(startLat, startLon, 1.0);
        List<Stop> nearEndStops = daoFactory.getStopDao().findStopsNear(destLat, destLon, 1.0);

        // Add these stops to the graph
        for (Stop stop : nearStartStops) {
            addStopNode(graph, stop);
        }

        for (Stop stop : nearEndStops) {
            addStopNode(graph, stop);
        }

        // Create walking edges from start point to nearby stops
        for (Stop stop : nearStartStops) {
            double distanceKm = calculateDistance(startLat, startLon, stop.getLat(), stop.getLon());
            double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;

            graph.addEdge(new ConnectionEdge(
                    startNodeId,
                    Integer.parseInt(stop.getStopId()),
                    walkingTimeMinutes,
                    RouteType.WALK));
        }

        // Create walking edges from nearby stops to destination
        for (Stop stop : nearEndStops) {
            double distanceKm = calculateDistance(stop.getLat(), stop.getLon(), destLat, destLon);
            double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;

            graph.addEdge(new ConnectionEdge(
                    Integer.parseInt(stop.getStopId()),
                    endNodeId,
                    walkingTimeMinutes,
                    RouteType.WALK));
        }

        // Find transit connections between the areas
        List<Integer> startStopIds = nearStartStops.stream()
                .map(stop -> Integer.parseInt(stop.getStopId()))
                .collect(Collectors.toList());

        List<Integer> endStopIds = nearEndStops.stream()
                .map(stop -> Integer.parseInt(stop.getStopId()))
                .collect(Collectors.toList());

        buildTransitConnections(graph, startStopIds, endStopIds, startTime);

        return graph;
    }

    private void addStopNode(Graph graph, Stop stop) {
        graph.addStopNode(new StopNode(
                Integer.parseInt(stop.getStopId()),
                stop.getStopName(),
                stop.getLat(),
                stop.getLon()));
    }

    // Haversine formula for distance calculation
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth's radius in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private void buildTransitConnections(Graph graph, List<Integer> startStopIds, List<Integer> endStopIds,
            LocalTime startTime) throws SQLException {
        // Find all potential useful transit connections
        List<ConnectionEdge> transitEdges = daoFactory.getTripDao()
                .findConnectionsBetweenAreas(startStopIds, endStopIds, 3, startTime); // 3 = max transfers

        // Add these connections to the graph
        for (ConnectionEdge edge : transitEdges) {
            graph.addEdge(edge);
        }
    }
//     public Graph buildTimeBasedGraph(double startLat, double startLon,
//         double destLat, double destLon,
//         double walkingSpeedKmh,
//         LocalTime startTime) throws SQLException {
    
//     // Create base graph with all stop nodes but no connections
//     Graph graph = new Graph();
//     addAllStopNodes(graph);
    
//     // Create virtual nodes for start and destination
//     int startNodeId = -1;
//     int endNodeId = -2;
    
//     graph.addStopNode(new StopNode(startNodeId, "Start Point", startLat, startLon));
//     graph.addStopNode(new StopNode(endNodeId, "Destination Point", destLat, destLon));
    
//     // Find stops within walking distance of start and end points
//     List<Stop> nearStartStops = daoFactory.getStopDao().findStopsNear(startLat, startLon, 1.0);
//     List<Stop> nearEndStops = daoFactory.getStopDao().findStopsNear(destLat, destLon, 1.0);
    
//     // Create walking edges from start point to nearby stops
//     for (Stop stop : nearStartStops) {
//         double distanceKm = calculateDistance(startLat, startLon, stop.getLat(), stop.getLon());
//         double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;
        
//         graph.addEdge(new ConnectionEdge(
//                 startNodeId,
//                 Integer.parseInt(stop.getStopId()),
//                 walkingTimeMinutes,
//                 RouteType.WALK));
//     }
    
//     // Create walking edges from nearby stops to destination
//     for (Stop stop : nearEndStops) {
//         double distanceKm = calculateDistance(stop.getLat(), stop.getLon(), destLat, destLon);
//         double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;
        
//         graph.addEdge(new ConnectionEdge(
//                 Integer.parseInt(stop.getStopId()),
//                 endNodeId,
//                 walkingTimeMinutes,
//                 RouteType.WALK));
//     }
    
//     // Get IDs for source and destination stops
//     List<Integer> startStopIds = nearStartStops.stream()
//             .map(stop -> Integer.parseInt(stop.getStopId()))
//             .collect(Collectors.toList());
    
//     // Add time-based connections starting from nearby stops at the given time
//     List<ConnectionEdge> timeBasedConnections = daoFactory.getTripDao()
//             .findConnectionsAtTime(startStopIds, startTime);
    
//     for (ConnectionEdge edge : timeBasedConnections) {
//         graph.addEdge(edge);
//     }
    
//     return graph;
// }

// // Add a helper method to add all stop nodes from the database
// private void addAllStopNodes(Graph graph) throws SQLException {
//     List<Stop> stops = daoFactory.getStopDao().findAll();
//     for (Stop stop : stops) {
//         addStopNode(graph, stop);
//     }
// }
/**
 * Builds a complete journey graph with all stops and optimal connections
 */
public Graph buildCompleteJourneyGraph(
        double startLat, double startLon,
        double destLat, double destLon, 
        double walkingSpeedKmh,
        LocalTime startTime) throws SQLException {
    
    // Create graph with all stop nodes
    Graph graph = new Graph();
    addAllStopNodes(graph);
    
    // Create virtual nodes for start and destination
    int startNodeId = -1;
    int endNodeId = -2;
    
    graph.addStopNode(new StopNode(startNodeId, "Start Point", startLat, startLon));
    graph.addStopNode(new StopNode(endNodeId, "Destination Point", destLat, destLon));
    
    // Find stops within walking distance of start and end points
    double maxWalkingDistance = 1.0; // km
    List<Stop> nearStartStops = daoFactory.getStopDao().findStopsNear(startLat, startLon, maxWalkingDistance);
    List<Stop> nearEndStops = daoFactory.getStopDao().findStopsNear(destLat, destLon, maxWalkingDistance);
    
    // Add walking edges from start to nearby stops
    for (Stop stop : nearStartStops) {
        double distanceKm = calculateDistance(startLat, startLon, stop.getLat(), stop.getLon());
        double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;
        
        graph.addEdge(new ConnectionEdge(
                startNodeId,
                Integer.parseInt(stop.getStopId()),
                walkingTimeMinutes,
                RouteType.WALK));
    }
    
    // Add walking edges from nearby stops to destination
    for (Stop stop : nearEndStops) {
        double distanceKm = calculateDistance(stop.getLat(), stop.getLon(), destLat, destLon);
        double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;
        
        graph.addEdge(new ConnectionEdge(
                Integer.parseInt(stop.getStopId()),
                endNodeId,
                walkingTimeMinutes,
                RouteType.WALK));
    }
    
    // Get IDs for database querying
    List<String> startStopIds = nearStartStops.stream()
            .map(stop -> stop.getStopId())
            .collect(Collectors.toList());
            
    // SOLUTION: Query for all connections starting from our source stops
    // within our time window, without restricting destinations
    List<ConnectionEdge> allPossibleConnections = daoFactory.getTripDao()
            .findConnectionsFromStops(startStopIds, startTime);
    
    // Add all these connections to the graph
    for (ConnectionEdge edge : allPossibleConnections) {
        graph.addEdge(edge);
    }
    
    return graph;
}

// Helper method to add all stop nodes
private void addAllStopNodes(Graph graph) throws SQLException {
    List<Stop> stops = daoFactory.getStopDao().findAll();
    for (Stop stop : stops) {
        addStopNode(graph, stop);
    }
}
    private LocalTime parseTime(String timeStr) {
        try {
            String[] parts = timeStr.split(":");
            int hours = Integer.parseInt(parts[0]) % 24;
            int minutes = Integer.parseInt(parts[1]);
            int seconds = Integer.parseInt(parts[2]);
            return LocalTime.of(hours, minutes, seconds);
        } catch (Exception e) {
            return null;
        }
    }
}
