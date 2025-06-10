package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.*;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;

public class CompleteNetworkGraphBuilder {
    private final DaoFactory daoFactory;
    private final Map<String, Stop> stopMap = new HashMap<>();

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

    // Builds a complete network graph from a starting point showing all reachable
    // destinations
    public Graph buildCompleteNetwork(double startLat, double startLon,
            double walkingSpeedKmh, LocalTime startTime) throws SQLException {
        return buildCompleteNetwork(startLat, startLon, walkingSpeedKmh, startTime,
                new NetworkConfig());
    }

    // Builds a complete network graph with custom configuration
    public Graph buildCompleteNetwork(double startLat, double startLon,
            double walkingSpeedKmh, LocalTime startTime,
            NetworkConfig config) throws SQLException {

        System.err.println("Building complete network graph from starting point...");
        long graphStartTime = System.currentTimeMillis();

        Graph graph = new Graph();
        stopMap.clear();

        String startNodeId = "-1";
        GraphBuilderUtils.createVirtualStartNode(graph, startNodeId, startLat, startLon);

        List<Stop> nearStartStops = findAndConnectNearbyStops(graph, startLat, startLon,
                startNodeId, walkingSpeedKmh, config);

        buildTransitNetwork(graph, nearStartStops, startTime, walkingSpeedKmh, config);

        GraphBuilderUtils.logGraphStatistics(graph, graphStartTime);

        return graph;
    }

    private List<Stop> findAndConnectNearbyStops(Graph graph, double startLat, double startLon,
            String startNodeId, double walkingSpeedKmh,
            NetworkConfig config) throws SQLException {

        List<Stop> nearStartStops = daoFactory.getStopDao()
                .findStopsNear(startLat, startLon, config.maxWalkingDistance);

        System.err.println("Found " + nearStartStops.size() + " stops near starting point");

        for (Stop stop : nearStartStops) {
            GraphBuilderUtils.addStopToGraph(graph, stop, stopMap);
            GraphBuilderUtils.addWalkingEdge(graph, startNodeId, stop.getStopId(),
                    startLat, startLon, stop.getLat(), stop.getLon(), walkingSpeedKmh);
        }

        return nearStartStops;
    }

    private void buildTransitNetwork(Graph graph, List<Stop> startStops, LocalTime startTime,
            double walkingSpeedKmh, NetworkConfig config) throws SQLException {

        Set<String> processedStops = new HashSet<>();
        Queue<String> stopQueue = new LinkedList<>();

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

        addWalkingTransfers(graph, walkingSpeedKmh, config);
    }

    private int processHop(Graph graph, Queue<String> stopQueue, Set<String> processedStops,
            LocalTime startTime, int hopNumber) throws SQLException {

        int currentLevelSize = stopQueue.size();
        System.err.println("Processing hop " + hopNumber + " with " + currentLevelSize + " stops");

        List<String> currentStopIds = new ArrayList<>();
        int batchSize = Math.min(currentLevelSize, BATCH_SIZE);

        for (int i = 0; i < batchSize && !stopQueue.isEmpty(); i++) {
            currentStopIds.add(stopQueue.poll());
        }

        if (currentStopIds.isEmpty())
            return 0;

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
                        GraphBuilderUtils.addStopToGraph(graph, stop, stopMap);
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
            transferCount = GraphBuilderUtils.addWalkingTransfersBetweenStops(
                    graph, graphStopIds, stopMap, walkingSpeedKmh, config.transferDistance, MIN_TRANSFER_TIME);
        }

        long endTime = System.currentTimeMillis();
        System.err.println("Added " + transferCount + " walking transfers in " +
                (endTime - startTime) + "ms");
    }

    private int addOptimizedTransfers(Graph graph, List<String> stopIds,
            double walkingSpeedKmh, NetworkConfig config) {

        int sampleSize = Math.min(2000, stopIds.size() / 3);
        System.err.println("Large graph optimization: sampling " + sampleSize + " stops");

        List<String> sampledStops = new ArrayList<>();
        for (int i = 0; i < sampleSize; i++) {
            sampledStops.add(stopIds.get(i * stopIds.size() / sampleSize));
        }

        return GraphBuilderUtils.addWalkingTransfersBetweenStops(
                graph, sampledStops, stopMap, walkingSpeedKmh, config.transferDistance, MIN_TRANSFER_TIME);
    }

    // Configuration class for network building parameters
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
}
