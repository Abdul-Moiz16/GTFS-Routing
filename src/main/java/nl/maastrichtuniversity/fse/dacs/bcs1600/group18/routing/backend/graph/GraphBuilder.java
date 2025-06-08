package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Transfer;

public class GraphBuilder {
    private final DaoFactory daoFactory;
    private final Map<String, Stop> stopMap = new HashMap<>();
    private static final double SECONDS_TO_MINUTES = 1.0 / 60.0;

    public GraphBuilder(DaoFactory daoFactory) {
        this.daoFactory = daoFactory;
    }
    public Graph createConnectionsFromStop(String stopId) throws SQLException {
        // Create a new graph instance
        Graph graph = new Graph();
    
        // Add the stop node to the graph
        addAllStopNodes(graph);
    
        // Fetch connections originating from the stop
        List<ConnectionEdge> connections = daoFactory.getTripDao().findConnectionsFromStop(stopId);
    
        // Add these connections to the graph
        for (ConnectionEdge edge : connections) {
            graph.addEdge(edge);
        }
    
        return graph;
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
                    fromStop.getStopId(),
                    toStop.getStopId(),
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
        String startNodeId = "-1"; // Use negative IDs for virtual nodes
        String endNodeId = "-2";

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
                    stop.getStopId(),
                    walkingTimeMinutes,
                    RouteType.WALK));
        }

        // Create walking edges from nearby stops to destination
        for (Stop stop : nearEndStops) {
            double distanceKm = calculateDistance(stop.getLat(), stop.getLon(), destLat, destLon);
            double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;

            graph.addEdge(new ConnectionEdge(
                    stop.getStopId(),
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
                stop.getStopId(),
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
public Graph buildCompleteJourneyGraph(
        double startLat, double startLon,
        double destLat, double destLon, 
        double walkingSpeedKmh,
        LocalTime startTime) throws SQLException {
    
    // Create graph with all stop nodes
    Graph graph = new Graph();
    addAllStopNodes(graph);
    
    // Create virtual nodes for start and destination
    String startNodeId = "-1";
    String endNodeId = "-2";
    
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
                stop.getStopId(),
                walkingTimeMinutes,
                RouteType.WALK));
    }
    
    // Add walking edges from nearby stops to destination
    for (Stop stop : nearEndStops) {
        double distanceKm = calculateDistance(stop.getLat(), stop.getLon(), destLat, destLon);
        double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;
        
        graph.addEdge(new ConnectionEdge(
                stop.getStopId(),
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
public static void main(String[] args) {
    try {
        // Initialize DaoFactory (assuming a default constructor or factory method exists)
        DaoFactory daoFactory = new DaoFactory();

        // Create an instance of GraphBuilder
        GraphBuilder graphBuilder = new GraphBuilder(daoFactory);

        // Build the complete graph
        Graph completeGraph = graphBuilder.createConnectionsFromStop("1180440");

        // Print the graph details (assuming Graph has a toString or similar method)
        System.out.println("Complete graph created successfully:");
        System.out.println(completeGraph);

    } catch (SQLException e) {
        System.err.println("Error creating the complete graph: " + e.getMessage());
        e.printStackTrace();
    }
}
}
