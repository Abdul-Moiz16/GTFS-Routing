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
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GeoUtils;

public class GraphBuilder {
    private final DaoFactory daoFactory;
    private final Map<String, Stop> stopMap = new HashMap<>();
    private final StopDao stopDao = new StopDao();

    public GraphBuilder(DaoFactory daoFactory) {
        this.daoFactory = daoFactory;
    }
    // Builds a graph based on a journey (start and end point)
    public Graph buildCompleteJourneyGraph(
            double startLat, double startLon,
            double destLat, double destLon,
            double walkingSpeedKmh,
            LocalTime startTime) throws SQLException {

        System.err.println("Building optimized journey graph...");
        long graphStartTime = System.currentTimeMillis();

        Graph graph = new Graph();

        String startNodeId = "-1";
        String endNodeId = "-2";

        GraphBuilderUtils.createVirtualNodes(graph, startNodeId, endNodeId,
                startLat, startLon, destLat, destLon);

        double maxWalkingDistance = 1.0; // km

        List<Stop> nearStartStops = daoFactory.getStopDao().findStopsNear(startLat, startLon, maxWalkingDistance);
        List<Stop> nearEndStops = daoFactory.getStopDao().findStopsNear(destLat, destLon, maxWalkingDistance);
        
        if(nearEndStops.isEmpty()){
            nearEndStops=GraphBuilderUtils.computeStopsUntilFound(nearEndStops, maxWalkingDistance, daoFactory, startLat, startLon);
        }

        if(nearStartStops.isEmpty()){
            nearStartStops=GraphBuilderUtils.computeStopsUntilFound(nearStartStops, maxWalkingDistance, daoFactory, startLat, startLon);
        }

        System.err.println("Found " + nearStartStops.size() + " stops near start, " +
                nearEndStops.size() + " stops near destination");

        for (Stop stop : nearStartStops) {
            GraphBuilderUtils.addStopToGraph(graph, stop, stopMap);
        }

        for (Stop stop : nearEndStops) {
            if (!stopMap.containsKey(stop.getStopId())) {
                GraphBuilderUtils.addStopToGraph(graph, stop, stopMap);
            }
        }

        GraphBuilderUtils.connectStartToNearbyStops(graph, startNodeId, startLat, startLon,
                nearStartStops, walkingSpeedKmh);

        GraphBuilderUtils.connectNearbyStopsToDestination(graph, endNodeId, destLat, destLon,
                nearEndStops, walkingSpeedKmh);

        buildTransitNetworkIncremental(graph, nearStartStops, nearEndStops, startTime, walkingSpeedKmh);

        GraphBuilderUtils.logGraphStatistics(graph, graphStartTime);

        return graph;
    }

    private void buildTransitNetworkIncremental(Graph graph, List<Stop> startStops, List<Stop> endStops,
            LocalTime startTime, double walkingSpeedKmh) throws SQLException {

        Set<String> processedStops = new HashSet<>();
        Set<String> targetStopIds = endStops.stream().map(Stop::getStopId).collect(Collectors.toSet());

        double maxDistance = 0;
        for (Stop startStop : startStops) {
            for (Stop endStop : endStops) {
                double distance = GeoUtils.haversine(
                        startStop.getLat(), startStop.getLon(),
                        endStop.getLat(), endStop.getLon());
                maxDistance = Math.max(maxDistance, distance);
            }
        }

        int maxHops = stopDao.findAll().size();
        System.err.println(
                "Route distance: " + String.format("%.2f", maxDistance) + "km, using " + maxHops + " max hops");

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

            List<String> currentStopIds = new ArrayList<>();
            for (int i = 0; i < currentLevelSize && !stopQueue.isEmpty(); i++) {
                currentStopIds.add(stopQueue.poll());
            }

            if (currentStopIds.isEmpty())
                break;

            List<ConnectionEdge> connections = daoFactory.getTripDao()
                    .findConnectionsFromStops(currentStopIds, startTime);

            Set<String> newStopsThisHop = new HashSet<>();

            for (ConnectionEdge edge : connections) {
                graph.addEdge(edge);

                String toStopId = edge.getToStopId();
                if (targetStopIds.contains(toStopId)) {
                    foundTargetConnection = true;
                }

                // Add destination stop if not already processed
                if (!processedStops.contains(toStopId)) {
                    newStopsThisHop.add(toStopId);
                }
            }

            for (String stopId : newStopsThisHop) {
                if (!processedStops.contains(stopId)) {
                    try {
                        Stop stop = daoFactory.getStopDao().findById(stopId);
                        if (stop != null) {
                            GraphBuilderUtils.addStopToGraph(graph, stop, stopMap);
                            processedStops.add(stopId);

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

            if (foundTargetConnection && currentHop >= 3) {
                if (currentHop >= 4)
                    break;
            }
        }

        System.err.println(
                "Completed transit network with " + processedStops.size() + " stops after " + currentHop + " hops");

        // Add walking transfers only between stops that are actually in our graph
        addSelectiveWalkingTransfers(graph, walkingSpeedKmh);
    }

    private void addSelectiveWalkingTransfers(Graph graph, double walkingSpeedKmh) throws SQLException {
        double maxTransferDistance = 0.5; // 500 meters
        double minTransferTime = 2.0; // minimum 2 minutes

        System.err.println("Adding selective walking transfers...");
        long startTime = System.currentTimeMillis();

        List<String> graphStopIds = new ArrayList<>(stopMap.keySet());
        int transferCount = GraphBuilderUtils.addWalkingTransfersBetweenStops(
                graph, graphStopIds, stopMap, walkingSpeedKmh, maxTransferDistance, minTransferTime);

        long endTime = System.currentTimeMillis();
        System.err.println("Added " + transferCount + " walking transfers in " +
                (endTime - startTime) + "ms");
    }
}
