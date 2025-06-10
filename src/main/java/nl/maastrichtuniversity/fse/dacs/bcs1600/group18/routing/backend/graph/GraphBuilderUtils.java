package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GeoUtils;

// Utility class containing common methods used to build network graphs
public class GraphBuilderUtils {
    
    public static final double DEFAULT_MIN_TRANSFER_TIME = 2.0; // minutes
    public static final double DEFAULT_MAX_TRANSFER_DISTANCE = 0.5; // km
    public static final double DEFAULT_MAX_WALKING_DISTANCE = 1.0; // km
    
    public static void addStopToGraph(Graph graph, Stop stop, Map<String, Stop> stopMap) {
        graph.addStopNode(new StopNode(
            stop.getStopId(),
            stop.getStopName(),
            stop.getLat(),
            stop.getLon()
        ));
        stopMap.put(stop.getStopId(), stop);
    }
    
    // Creates a walking edge between two points
    public static void addWalkingEdge(Graph graph, String fromId, String toId,
                                    double fromLat, double fromLon, 
                                    double toLat, double toLon,
                                    double walkingSpeedKmh) {
        double distanceKm = GeoUtils.haversine(fromLat, fromLon, toLat, toLon);
        double walkingTimeMinutes = (distanceKm / walkingSpeedKmh) * 60;
        
        graph.addEdge(new ConnectionEdge(fromId, toId, walkingTimeMinutes, RouteType.WALK));
    }
    
    // Creates walking edges from a start point to nearby stops
    public static void connectStartToNearbyStops(Graph graph, String startNodeId,
                                               double startLat, double startLon,
                                               List<Stop> nearbyStops, 
                                               double walkingSpeedKmh) {
        for (Stop stop : nearbyStops) {
            addWalkingEdge(graph, startNodeId, stop.getStopId(),
                         startLat, startLon, stop.getLat(), stop.getLon(), walkingSpeedKmh);
        }
    }
    
    // Creates walking edges from nearby stops to a destination point
    public static void connectNearbyStopsToDestination(Graph graph, String destNodeId,
                                                     double destLat, double destLon,
                                                     List<Stop> nearbyStops,
                                                     double walkingSpeedKmh) {
        for (Stop stop : nearbyStops) {
            addWalkingEdge(graph, stop.getStopId(), destNodeId,
                         stop.getLat(), stop.getLon(), destLat, destLon, walkingSpeedKmh);
        }
    }
    
    // Adds walking transfers between stops that are close to each other
    public static int addWalkingTransfersBetweenStops(Graph graph, List<String> stopIds,
                                                    Map<String, Stop> stopMap,
                                                    double walkingSpeedKmh,
                                                    double maxTransferDistance,
                                                    double minTransferTime) {
        int transferCount = 0;
        
        for (int i = 0; i < stopIds.size(); i++) {
            if (i % 1000 == 0 && i > 0) {
                System.err.println("Transfer progress: " + i + "/" + stopIds.size());
            }
            
            String fromStopId = stopIds.get(i);
            Stop fromStop = stopMap.get(fromStopId);
            
            if (fromStop == null) continue;
            
            for (int j = i + 1; j < stopIds.size(); j++) {
                String toStopId = stopIds.get(j);
                Stop toStop = stopMap.get(toStopId);
                
                if (toStop == null) continue;
                
                double distanceKm = GeoUtils.haversine(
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
        
        return transferCount;
    }
    
    public static int addWalkingTransfersBetweenStops(Graph graph, List<String> stopIds,
                                                    Map<String, Stop> stopMap,
                                                    double walkingSpeedKmh) {
        return addWalkingTransfersBetweenStops(graph, stopIds, stopMap, walkingSpeedKmh,
                                             DEFAULT_MAX_TRANSFER_DISTANCE, DEFAULT_MIN_TRANSFER_TIME);
    }
    
    public static int loadAndAddStops(Graph graph, Set<String> stopIds, 
                                    Map<String, Stop> stopMap,
                                    DaoFactory daoFactory) throws SQLException {
        int addedCount = 0;
        
        for (String stopId : stopIds) {
            if (!stopMap.containsKey(stopId)) {
                try {
                    Stop stop = daoFactory.getStopDao().findById(stopId);
                    if (stop != null) {
                        addStopToGraph(graph, stop, stopMap);
                        addedCount++;
                    }
                } catch (SQLException e) {
                    System.err.println("Error loading stop " + stopId + ": " + e.getMessage());
                }
            }
        }
        
        return addedCount;
    }
    
    // Creates virtual start and end nodes for a journey
    public static void createVirtualNodes(Graph graph, 
                                        String startNodeId, String endNodeId,
                                        double startLat, double startLon,
                                        double endLat, double endLon) {
        graph.addStopNode(new StopNode(startNodeId, "Start Point", startLat, startLon));
        if (endNodeId != null) {
            graph.addStopNode(new StopNode(endNodeId, "Destination Point", endLat, endLon));
        }
    }
    
    // Creates a single virtual start node
    public static void createVirtualStartNode(Graph graph, String startNodeId,
                                            double startLat, double startLon) {
        createVirtualNodes(graph, startNodeId, null, startLat, startLon, 0, 0);
    }
    
    public static void logProgress(String message, long startTime) {
        long currentTime = System.currentTimeMillis();
        System.err.println(message + " (elapsed: " + (currentTime - startTime) + "ms)");
    }
    
    public static void logGraphStatistics(Graph graph, long startTime) {
        long endTime = System.currentTimeMillis();
        System.err.println("Graph built in " + (endTime - startTime) + "ms");
        System.err.println("Final graph: " + graph.getNodeCount() + " nodes, " + 
                          graph.getEdgeCount() + " edges");
    }
    
    public static double calculateWalkingTime(double fromLat, double fromLon,
                                            double toLat, double toLon,
                                            double walkingSpeedKmh) {
        double distanceKm = GeoUtils.haversine(fromLat, fromLon, toLat, toLon);
        return (distanceKm / walkingSpeedKmh) * 60; // to minutes
    }
    
    // Batch process stops to avoid memory issues
    public static List<List<String>> batchStops(List<String> stopIds, int batchSize) {
        List<List<String>> batches = new ArrayList<>();
        
        for (int i = 0; i < stopIds.size(); i += batchSize) {
            int end = Math.min(i + batchSize, stopIds.size());
            batches.add(new ArrayList<>(stopIds.subList(i, end)));
        }
        
        return batches;
    }
    public static List<Stop> computeStopsUntilFound(List<Stop> stops, double maxWalkingDistance,DaoFactory daoFactory, double startLat, double startLon){
        List<Stop> newStopSet=new ArrayList<>();
        try {
            boolean found=false;
            while (found==false || maxWalkingDistance<4) {
                maxWalkingDistance=maxWalkingDistance+0.2;
                stops=daoFactory.getStopDao().findStopsNear(startLat, startLon, maxWalkingDistance);
                if(!stops.isEmpty()){
                    newStopSet.addAll(stops);
                    found=true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return newStopSet;
    }
}
