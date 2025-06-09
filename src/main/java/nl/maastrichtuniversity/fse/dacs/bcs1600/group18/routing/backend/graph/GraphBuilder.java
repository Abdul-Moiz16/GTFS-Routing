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
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.StopDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;

public class GraphBuilder {
    private final DaoFactory daoFactory;
    private final Map<String, Stop> stopMap = new HashMap<>();
    private static final double SECONDS_TO_MINUTES = 1.0 / 60.0;
    private final StopDao stopDao = new StopDao();

    public GraphBuilder(DaoFactory daoFactory) {
        this.daoFactory = daoFactory;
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

    private void buildTransitNetworkIncremental(Graph graph, List<Stop> startStops, List<Stop> endStops,
            LocalTime startTime, double walkingSpeedKmh) throws SQLException {

        Set<String> processedStops = new HashSet<>();
        Set<String> targetStopIds = endStops.stream().map(Stop::getStopId).collect(Collectors.toSet());

        // Increase max hops to explore more transit options
        int maxHops = Math.min(15, stopMap.size() / 50); // More generous hop limit
        System.err.println("Using " + maxHops + " max hops for incremental transit building");

        // Start with source stops
        Queue<String> stopQueue = new LinkedList<>();
        for (Stop stop : startStops) {
            stopQueue.offer(stop.getStopId());
            processedStops.add(stop.getStopId());
        }

        int currentHop = 0;
        boolean foundTargetConnection = false;

        while (!stopQueue.isEmpty() && currentHop < maxHops) {
            int currentLevelSize = stopQueue.size();
            System.err.println("Processing hop " + (currentHop + 1) + " with " + currentLevelSize + " stops");

            // Get all connections from current level stops
            List<String> currentStopIds = new ArrayList<>();
            for (int i = 0; i < currentLevelSize && !stopQueue.isEmpty(); i++) {
                currentStopIds.add(stopQueue.poll());
            }

            if (currentStopIds.isEmpty())
                break;

            // Get transit connections from these stops
            List<ConnectionEdge> connections = daoFactory.getTripDao()
                    .findConnectionsFromStops(currentStopIds, startTime);

            //System.err.println("Found " + connections.size() + " transit connections at hop " + (currentHop + 1));

            Set<String> newStopsThisHop = new HashSet<>();

            for (ConnectionEdge edge : connections) {
                // Add the connection to graph (stops are already loaded)
                graph.addEdge(edge);

                // Check if we've reached target area
                String toStopId = edge.getToStopId();
                if (targetStopIds.contains(toStopId)) {
                    foundTargetConnection = true;
                    //System.err.println("Found connection to target area at hop " + (currentHop + 1));
                }

                // Track stops for next hop expansion
                if (!processedStops.contains(toStopId)) {
                    newStopsThisHop.add(toStopId);
                }
            }

            // Queue new stops for next hop (stops are already in graph)
            for (String stopId : newStopsThisHop) {
                if (!processedStops.contains(stopId)) {
                    processedStops.add(stopId);
                    stopQueue.offer(stopId);
                }
            }

            currentHop++;

            // Continue exploring even after finding target connections to get more options
            // Only stop if we have many hops and found connections
            if (foundTargetConnection && currentHop >= 8) {
                break;
            }
        }

        System.err.println("Completed transit network with connections from " + processedStops.size() +
                " stops after " + currentHop + " hops");

        // Add selective walking transfers (only between nearby stops)
        addSelectiveWalkingTransfers(graph, walkingSpeedKmh);
    }

    // Replace the comprehensive walking transfers with more selective ones
    private void addSelectiveWalkingTransfers(Graph graph, double walkingSpeedKmh) throws SQLException {
        double maxTransferDistance = 0.3; // Reduced to 300 meters for transfers
        double minTransferTime = 3.0; // Increased minimum transfer time to discourage short walks

        System.err.println("Adding selective walking transfers between nearby stops...");
        long startTime = System.currentTimeMillis();

        List<String> allStopIds = new ArrayList<>(stopMap.keySet());
        int transferCount = 0;
        int totalComparisons = 0;

        // Only add transfers between very close stops
        for (int i = 0; i < allStopIds.size(); i++) {
            String fromStopId = allStopIds.get(i);
            Stop fromStop = stopMap.get(fromStopId);

            if (fromStop == null)
                continue;

            // Check against stops that come after this one (to avoid duplicates)
            for (int j = i + 1; j < allStopIds.size(); j++) {
                String toStopId = allStopIds.get(j);
                Stop toStop = stopMap.get(toStopId);

                if (toStop == null)
                    continue;

                totalComparisons++;

                double distanceKm = calculateDistance(
                        fromStop.getLat(), fromStop.getLon(),
                        toStop.getLat(), toStop.getLon());

                if (distanceKm <= maxTransferDistance) {
                    // Add penalty for walking to discourage it
                    double walkingTimeMinutes = Math.max(
                            minTransferTime,
                            ((distanceKm / walkingSpeedKmh) * 60) * 1.5 // 1.5x penalty for walking
                    );

                    // Add transfer in both directions
                    graph.addEdge(new ConnectionEdge(
                            fromStopId, toStopId, walkingTimeMinutes, RouteType.WALK));
                    graph.addEdge(new ConnectionEdge(
                            toStopId, fromStopId, walkingTimeMinutes, RouteType.WALK));

                    transferCount += 2;
                }
            }

            // Progress indicator for large datasets
            if (i % 1000 == 0 && i > 0) {
                System.err.println("Processed " + i + "/" + allStopIds.size() + " stops for transfers");
            }
        }

        long endTime = System.currentTimeMillis();
        System.err.println("Added " + transferCount + " walking transfers from " + totalComparisons +
                " comparisons in " + (endTime - startTime) + "ms");
    }

    // Also modify the main method to add penalties to direct walking connections
    public Graph buildCompleteJourneyGraph(
            double startLat, double startLon,
            double destLat, double destLon,
            double walkingSpeedKmh,
            LocalTime startTime) throws SQLException {

        System.err.println("Building complete journey graph with all stops...");
        long graphStartTime = System.currentTimeMillis();

        Graph graph = new Graph();

        // Create virtual nodes for start and destination
        String startNodeId = "-1";
        String endNodeId = "-2";

        graph.addStopNode(new StopNode(startNodeId, "Start Point", startLat, startLon));
        graph.addStopNode(new StopNode(endNodeId, "Destination Point", destLat, destLon));

        // Load ALL stops first
        System.err.println("Loading all stops into graph...");
        long stopLoadStart = System.currentTimeMillis();
        List<Stop> allStops = daoFactory.getStopDao().findAll();

        for (Stop stop : allStops) {
            addStopNode(graph, stop);
            stopMap.put(stop.getStopId(), stop);
        }

        long stopLoadEnd = System.currentTimeMillis();
        System.err.println("Loaded " + allStops.size() + " stops in " + (stopLoadEnd - stopLoadStart) + "ms");

        // Find stops within walking distance of start and end points for connections
        double maxWalkingDistance = 1.5; // Increased to find more nearby stops
        List<Stop> nearStartStops = daoFactory.getStopDao().findStopsNear(startLat, startLon, maxWalkingDistance);
        List<Stop> nearEndStops = daoFactory.getStopDao().findStopsNear(destLat, destLon, maxWalkingDistance);

        System.err.println("Found " + nearStartStops.size() + " stops near start, " +
                nearEndStops.size() + " stops near destination");

        // Add walking edges from start to nearby stops (with small penalty)
        for (Stop stop : nearStartStops) {
            double distanceKm = calculateDistance(startLat, startLon, stop.getLat(), stop.getLon());
            double walkingTimeMinutes = ((distanceKm / walkingSpeedKmh) * 60) * 1.2; // Small penalty

            graph.addEdge(new ConnectionEdge(
                    startNodeId,
                    stop.getStopId(),
                    walkingTimeMinutes,
                    RouteType.WALK));
        }

        // Add walking edges from nearby stops to destination (with small penalty)
        for (Stop stop : nearEndStops) {
            double distanceKm = calculateDistance(stop.getLat(), stop.getLon(), destLat, destLon);
            double walkingTimeMinutes = ((distanceKm / walkingSpeedKmh) * 60) * 1.2; // Small penalty

            graph.addEdge(new ConnectionEdge(
                    stop.getStopId(),
                    endNodeId,
                    walkingTimeMinutes,
                    RouteType.WALK));
        }

        // Calculate direct walking distance and add with heavy penalty only if very
        // long
        double directWalkDistance = calculateDistance(startLat, startLon, destLat, destLon);
        if (directWalkDistance > 2.0) { // Only add direct walk if > 2km
            double directWalkTime = ((directWalkDistance / walkingSpeedKmh) * 60) * 2.0; // Heavy penalty
            graph.addEdge(new ConnectionEdge(
                    startNodeId,
                    endNodeId,
                    directWalkTime,
                    RouteType.WALK));
        }

        // Build transit connections incrementally starting from source stops
        buildTransitNetworkIncremental(graph, nearStartStops, nearEndStops, startTime, walkingSpeedKmh);

        long graphEndTime = System.currentTimeMillis();
        System.err.println("Graph built in " + (graphEndTime - graphStartTime) + "ms");
        System.err.println("Final graph: " + graph.getNodeCount() + " nodes, " + graph.getEdgeCount() + " edges");

        return graph;
    }
}
