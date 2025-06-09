package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.*;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;

public class CompleteNetworkGraphBuilder {
    private final DaoFactory daoFactory;
    private final Map<String, Stop> stopMap = new HashMap<>();

    // Configuration constants
    private static final double DEFAULT_MAX_WALKING_DISTANCE = 1.0; // km
    private static final double DEFAULT_TRANSFER_DISTANCE = 0.5; // km
    private static final double MIN_TRANSFER_TIME = 2.0; // minutes
    private static final int DEFAULT_MAX_HOPS = 50;
    private static final int BATCH_SIZE = 100;
    private static final int LARGE_GRAPH_THRESHOLD = 5000;
    private static final int MAX_QUEUE_SIZE = 10000;

    public CompleteNetworkGraphBuilder(DaoFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Builds a complete network graph from a starting point showing all reachable destinations
     */
    public Graph buildCompleteNetwork(double startLat, double startLon,
                                      double walkingSpeedKmh, LocalTime startTime) throws SQLException {
        return buildCompleteNetwork(startLat, startLon, walkingSpeedKmh, startTime,
                new NetworkConfig());
    }

    /**
     * Builds a complete network graph with custom configuration
     */
    public Graph buildCompleteNetwork(double startLat, double startLon,
                                      double walkingSpeedKmh, LocalTime startTime,
                                      NetworkConfig config) throws SQLException {

        System.err.println("Building complete network graph from starting point...");
        long graphStartTime = System.currentTimeMillis();

        Graph graph = new Graph();
        stopMap.clear();

        // Create virtual start node
        String startNodeId = "-1";
        graph.addStopNode(new StopNode(startNodeId, "Start Point", startLat, startLon));

        // Find and connect nearby stops
        List<Stop> nearStartStops = findAndConnectNearbyStops(graph, startLat, startLon,
                startNodeId, walkingSpeedKmh, config);

        // Build complete transit network
        buildTransitNetwork(graph, nearStartStops, startTime, walkingSpeedKmh, config);

        long graphEndTime = System.currentTimeMillis();
        System.err.println("Complete network graph built in " + (graphEndTime - graphStartTime) + "ms");
        System.err.println("Final graph: " + graph.getNodeCount() + " nodes, " + graph.getEdgeCount() + " edges");

        return graph;
    }

    private List<Stop> findAndConnectNearbyStops(Graph graph, double startLat, double startLon,
                                                 String startNodeId, double walkingSpeedKmh,
                                                 NetworkConfig config) throws SQLException {

        List<Stop> nearStartStops = daoFactory.getStopDao()
                .findStopsNear(startLat, startLon, config.maxWalkingDistance);

        System.err.println("Found " + nearStartStops.size() + " stops near starting point");

        // Add stops to graph and connect to start
        for (Stop stop : nearStartStops) {
            addStopToGraph(graph, stop);
            addWalkingEdge(graph, startNodeId, stop.getStopId(),
                    startLat, startLon, stop.getLat(), stop.getLon(), walkingSpeedKmh);
        }

        return nearStartStops;
    }

    private void buildTransitNetwork(Graph graph, List<Stop> startStops, LocalTime startTime,
                                     double walkingSpeedKmh, NetworkConfig config) throws SQLException {

        Set<String> processedStops = new HashSet<>();
        Queue<String> stopQueue = new LinkedList<>();

        // Initialize with start stops
        for (Stop stop : startStops) {
            stopQueue.offer(stop.getStopId());
            processedStops.add(stop.getStopId());
        }

        int currentHop = 0;
        int totalStopsAdded = 0;

        System.err.println("Beginning network exploration with max " + config.maxHops + " hops");

        while (!stopQueue.isEmpty() && currentHop < config.maxHops) {
            totalStopsAdded += processHop(graph, stopQueue, processedStops, startTime, currentHop + 1);
            currentHop++;

            // Progress reporting and safety checks
            if (currentHop % 3 == 0) {
                System.err.println("Progress: " + totalStopsAdded + " stops added after " + currentHop + " hops");
            }

            if (stopQueue.size() > MAX_QUEUE_SIZE) {
                System.err.println("Queue size limit reached, stopping expansion");
                break;
            }
        }

        System.err.println("Network exploration completed: " + processedStops.size() +
                " stops processed in " + currentHop + " hops");

        // Add walking transfers
        addWalkingTransfers(graph, walkingSpeedKmh, config);
    }

    private int processHop(Graph graph, Queue<String> stopQueue, Set<String> processedStops,
                           LocalTime startTime, int hopNumber) throws SQLException {

        int currentLevelSize = stopQueue.size();
        System.err.println("Processing hop " + hopNumber + " with " + currentLevelSize + " stops");

        // Process stops in batches
        List<String> currentStopIds = new ArrayList<>();
        int batchSize = Math.min(currentLevelSize, BATCH_SIZE);

        for (int i = 0; i < batchSize && !stopQueue.isEmpty(); i++) {
            currentStopIds.add(stopQueue.poll());
        }

        if (currentStopIds.isEmpty()) return 0;

        // Get connections and add to graph
        List<ConnectionEdge> connections = daoFactory.getTripDao()
                .findConnectionsFromStops(currentStopIds, startTime);

        System.err.println("Found " + connections.size() + " connections at hop " + hopNumber);

        Set<String> newStopsThisHop = new HashSet<>();
        for (ConnectionEdge edge : connections) {
            graph.addEdge(edge);

            String toStopId = edge.getToStopId();
            if (!processedStops.contains(toStopId)) {
                newStopsThisHop.add(toStopId);
            }
        }

        // Add new stops to graph and queue
        return addNewStops(graph, newStopsThisHop, processedStops, stopQueue);
    }

    private int addNewStops(Graph graph, Set<String> newStopIds, Set<String> processedStops,
                            Queue<String> stopQueue) throws SQLException {
        int addedCount = 0;

        for (String stopId : newStopIds) {
            if (!processedStops.contains(stopId)) {
                try {
                    Stop stop = daoFactory.getStopDao().findById(stopId);
                    if (stop != null) {
                        addStopToGraph(graph, stop);
                        processedStops.add(stopId);
                        stopQueue.offer(stopId);
                        addedCount++;
                    }
                } catch (SQLException e) {
                    System.err.println("Error loading stop " + stopId + ": " + e.getMessage());
                }
            }
        }

        return addedCount;
    }

    private void addWalkingTransfers(Graph graph, double walkingSpeedKmh, NetworkConfig config) {
        System.err.println("Adding walking transfers...");
        long startTime = System.currentTimeMillis();

        List<String> graphStopIds = new ArrayList<>(stopMap.keySet());
        int transferCount = 0;

        if (graphStopIds.size() > LARGE_GRAPH_THRESHOLD) {
            transferCount = addOptimizedTransfers(graph, graphStopIds, walkingSpeedKmh, config);
        } else {
            transferCount = addAllTransfers(graph, graphStopIds, walkingSpeedKmh, config);
        }

        long endTime = System.currentTimeMillis();
        System.err.println("Added " + transferCount + " walking transfers in " +
                (endTime - startTime) + "ms");
    }

    private int addAllTransfers(Graph graph, List<String> stopIds,
                                double walkingSpeedKmh, NetworkConfig config) {
        int transferCount = 0;

        for (int i = 0; i < stopIds.size(); i++) {
            if (i % 1000 == 0 && i > 0) {
                System.err.println("Transfer progress: " + i + "/" + stopIds.size());
            }

            Stop fromStop = stopMap.get(stopIds.get(i));
            if (fromStop == null) continue;

            for (int j = i + 1; j < stopIds.size(); j++) {
                Stop toStop = stopMap.get(stopIds.get(j));
                if (toStop == null) continue;

                double distance = calculateDistance(fromStop.getLat(), fromStop.getLon(),
                        toStop.getLat(), toStop.getLon());

                if (distance <= config.transferDistance) {
                    double walkTime = Math.max(MIN_TRANSFER_TIME, (distance / walkingSpeedKmh) * 60);

                    graph.addEdge(new ConnectionEdge(fromStop.getStopId(), toStop.getStopId(),
                            walkTime, RouteType.WALK));
                    graph.addEdge(new ConnectionEdge(toStop.getStopId(), fromStop.getStopId(),
                            walkTime, RouteType.WALK));
                    transferCount += 2;
                }
            }
        }

        return transferCount;
    }

    private int addOptimizedTransfers(Graph graph, List<String> stopIds,
                                      double walkingSpeedKmh, NetworkConfig config) {
        // Use sampling for very large graphs
        int sampleSize = Math.min(2000, stopIds.size() / 3);
        System.err.println("Large graph optimization: sampling " + sampleSize + " stops");

        List<String> sampledStops = new ArrayList<>();
        for (int i = 0; i < sampleSize; i++) {
            sampledStops.add(stopIds.get(i * stopIds.size() / sampleSize));
        }

        return addAllTransfers(graph, sampledStops, walkingSpeedKmh, config);
    }

    // Helper methods
    private void addStopToGraph(Graph graph, Stop stop) {
        graph.addStopNode(new StopNode(stop.getStopId(), stop.getStopName(),
                stop.getLat(), stop.getLon()));
        stopMap.put(stop.getStopId(), stop);
    }

    private void addWalkingEdge(Graph graph, String fromId, String toId,
                                double fromLat, double fromLon, double toLat, double toLon,
                                double walkingSpeedKmh) {
        double distance = calculateDistance(fromLat, fromLon, toLat, toLon);
        double walkTime = (distance / walkingSpeedKmh) * 60;

        graph.addEdge(new ConnectionEdge(fromId, toId, walkTime, RouteType.WALK));
    }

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

    /**
     * Configuration class for network building parameters
     */
    public static class NetworkConfig {
        public final double maxWalkingDistance;
        public final double transferDistance;
        public final int maxHops;

        public NetworkConfig() {
            this(DEFAULT_MAX_WALKING_DISTANCE, DEFAULT_TRANSFER_DISTANCE, DEFAULT_MAX_HOPS);
        }

        public NetworkConfig(double maxWalkingDistance, double transferDistance, int maxHops) {
            this.maxWalkingDistance = maxWalkingDistance;
            this.transferDistance = transferDistance;
            this.maxHops = maxHops;
        }
    }

    // main method
    public static void main(String[] args) {
        try {
            DaoFactory daoFactory = new DaoFactory();
            CompleteNetworkGraphBuilder builder = new CompleteNetworkGraphBuilder(daoFactory);

            // Test with Maastricht coordinates
            Graph graph = builder.buildCompleteNetwork(
                    60.169992, 24.938118, // Maastricht Central Station
                    5.0, // Walking speed km/h
                    LocalTime.of(9, 0) // 9:00 AM
            );

            System.out.println("Complete network graph created:");
            System.out.println("- Nodes: " + graph.getNodeCount());
            System.out.println("- Edges: " + graph.getEdgeCount());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
