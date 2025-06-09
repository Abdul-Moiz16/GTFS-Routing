package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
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
    
    System.err.println("Building optimized journey graph...");
    long graphStartTime = System.currentTimeMillis();
    
    Graph graph = new Graph();
    
    // Create virtual nodes for start and destination
    String startNodeId = "-1";
    String endNodeId = "-2";
    
    graph.addStopNode(new StopNode(startNodeId, "Start Point", startLat, startLon));
    graph.addStopNode(new StopNode(endNodeId, "Destination Point", destLat, destLon));
    
    // Find stops within walking distance of start and end points
    double maxWalkingDistance = 1.0; // km
    List<Stop> nearStartStops = daoFactory.getStopDao().findStopsNear(startLat, startLon, maxWalkingDistance);
    List<Stop> nearEndStops = daoFactory.getStopDao().findStopsNear(destLat, destLon, maxWalkingDistance);
    
    System.err.println("Found " + nearStartStops.size() + " stops near start, " + 
                      nearEndStops.size() + " stops near destination");
    
    // Add only the relevant stops to the graph initially
    for (Stop stop : nearStartStops) {
        addStopNode(graph, stop);
        stopMap.put(stop.getStopId(), stop);
    }
    
    for (Stop stop : nearEndStops) {
        if (!stopMap.containsKey(stop.getStopId())) {
            addStopNode(graph, stop);
            stopMap.put(stop.getStopId(), stop);
        }
    }
    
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
    
    // Get transit connections and build graph incrementally
    buildTransitNetworkIncremental(graph, nearStartStops, nearEndStops, startTime, walkingSpeedKmh);
    
    long graphEndTime = System.currentTimeMillis();
    System.err.println("Graph built in " + (graphEndTime - graphStartTime) + "ms");
    System.err.println("Final graph: " + graph.getNodeCount() + " nodes, " + graph.getEdgeCount() + " edges");
    
    return graph;
}

private void buildTransitNetworkIncremental(Graph graph, List<Stop> startStops, List<Stop> endStops, 
                                          LocalTime startTime, double walkingSpeedKmh) throws SQLException {
    
    Set<String> processedStops = new HashSet<>();
    Set<String> targetStopIds = endStops.stream().map(Stop::getStopId).collect(Collectors.toSet());
    
    // Calculate distance to determine max hops dynamically
    double maxDistance = 0;
    for (Stop startStop : startStops) {
        for (Stop endStop : endStops) {
            double distance = calculateDistance(
                startStop.getLat(), startStop.getLon(),
                endStop.getLat(), endStop.getLon()
            );
            maxDistance = Math.max(maxDistance, distance);
        }
    }
    
    // Dynamic hop calculation based on distance
    int maxHops = calculateMaxHops(maxDistance);
    System.err.println("Route distance: " + String.format("%.2f", maxDistance) + "km, using " + maxHops + " max hops");
    
    // Start with source stops
    Queue<String> stopQueue = new LinkedList<>();
    for (Stop stop : startStops) {
        stopQueue.offer(stop.getStopId());
        processedStops.add(stop.getStopId());
    }
    
    int currentHop = 0;
    boolean foundTargetConnection = false;
    
    while (!stopQueue.isEmpty() && currentHop < maxHops && !foundTargetConnection) {
        int currentLevelSize = stopQueue.size();
        System.err.println("Processing hop " + (currentHop + 1) + " with " + currentLevelSize + " stops");
        
        // Get all connections from current level stops
        List<String> currentStopIds = new ArrayList<>();
        for (int i = 0; i < currentLevelSize && !stopQueue.isEmpty(); i++) {
            currentStopIds.add(stopQueue.poll());
        }
        
        if (currentStopIds.isEmpty()) break;
        
        // Get transit connections from these stops
        List<ConnectionEdge> connections = daoFactory.getTripDao()
                .findConnectionsFromStops(currentStopIds, startTime);
        
        System.err.println("Found " + connections.size() + " transit connections at hop " + (currentHop + 1));
        
        Set<String> newStopsThisHop = new HashSet<>();
        
        for (ConnectionEdge edge : connections) {
            // Add the connection to graph
            graph.addEdge(edge);
            
            // Check if we've reached target area
            String toStopId = edge.getToStopId();
            if (targetStopIds.contains(toStopId)) {
                foundTargetConnection = true;
                System.err.println("Found connection to target area at hop " + (currentHop + 1));
            }
            
            // Add destination stop if not already processed
            if (!processedStops.contains(toStopId)) {
                newStopsThisHop.add(toStopId);
            }
        }
        
        // Add new stops to graph and queue for next hop
        for (String stopId : newStopsThisHop) {
            if (!processedStops.contains(stopId)) {
                try {
                    Stop stop = daoFactory.getStopDao().findById(stopId);
                    if (stop != null) {
                        addStopNode(graph, stop);
                        stopMap.put(stopId, stop);
                        processedStops.add(stopId);
                        
                        // Continue expanding unless we've found target connections and are doing final cleanup
                        if (currentHop < maxHops - 1) {
                            stopQueue.offer(stopId);
                        }
                    }
                } catch (SQLException e) {
                    System.err.println("Error loading stop " + stopId + ": " + e.getMessage());
                }
            }
        }
        
        currentHop++;
        
        // If we found target connections and have enough hops, we can be more selective
        if (foundTargetConnection && currentHop >= 3) {
            // Continue for one more hop to ensure we have alternatives
            if (currentHop >= 4) break;
        }
    }
    
    System.err.println("Completed transit network with " + processedStops.size() + " stops after " + currentHop + " hops");
    
    // Add walking transfers only between stops that are actually in our graph
    addSelectiveWalkingTransfers(graph, walkingSpeedKmh);
}

private int calculateMaxHops(double distanceKm) {
    // Dynamic hop calculation based on route distance
    if (distanceKm <= 10) return 5;      // Short routes: 3 hops
    else if (distanceKm <= 25) return 25;  // Medium routes: 5 hops  
    else if (distanceKm <= 50) return 40;  // Long routes: 7 hops
    else if (distanceKm <= 100) return 60; // Very long routes: 9 hops
    else return 90;                       // Intercity routes: 12 hops
}
private void addSelectiveWalkingTransfers(Graph graph, double walkingSpeedKmh) throws SQLException {
    double maxTransferDistance = 0.5; // 500 meters for transfers
    double minTransferTime = 2.0; // minimum 2 minutes for any transfer
    
    System.err.println("Adding selective walking transfers...");
    long startTime = System.currentTimeMillis();
    
    List<String> graphStopIds = new ArrayList<>(stopMap.keySet());
    int transferCount = 0;
    
    // Only check transfers between stops that are actually in our graph
    for (int i = 0; i < graphStopIds.size(); i++) {
        String fromStopId = graphStopIds.get(i);
        Stop fromStop = stopMap.get(fromStopId);
        
        if (fromStop == null) continue;
        
        // Check against all other stops in graph
        for (int j = i + 1; j < graphStopIds.size(); j++) {
            String toStopId = graphStopIds.get(j);
            Stop toStop = stopMap.get(toStopId);
            
            if (toStop == null) continue;
            
            double distanceKm = calculateDistance(
                fromStop.getLat(), fromStop.getLon(),
                toStop.getLat(), toStop.getLon()
            );
            
            if (distanceKm <= maxTransferDistance) {
                double walkingTimeMinutes = Math.max(
                    minTransferTime,
                    (distanceKm / walkingSpeedKmh) * 60
                );
                
                // Add transfer in both directions
                graph.addEdge(new ConnectionEdge(
                    fromStopId, toStopId, walkingTimeMinutes, RouteType.WALK));
                graph.addEdge(new ConnectionEdge(
                    toStopId, fromStopId, walkingTimeMinutes, RouteType.WALK));
                    
                transferCount += 2;
            }
        }
    }
    
    long endTime = System.currentTimeMillis();
    System.err.println("Added " + transferCount + " walking transfers in " + 
                      (endTime - startTime) + "ms");
}
// Update addAllStopNodes to populate stopMap
private void addAllStopNodes(Graph graph) throws SQLException {
    List<Stop> stops = daoFactory.getStopDao().findAll();
    for (Stop stop : stops) {
        addStopNode(graph, stop);
        stopMap.put(stop.getStopId(), stop); // Keep reference for transfer calculations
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
