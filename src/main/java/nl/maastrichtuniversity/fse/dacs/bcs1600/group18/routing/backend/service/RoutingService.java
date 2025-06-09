package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms.ShortestPathAlgorithms;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.ConnectionEdge;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.Graph;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.GraphBuilder;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.RouteInfo;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.StopNode;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GeoUtils;

public class RoutingService {
    private final GraphService graphService;
    private final PathFinderService pathFinder;
    private final RouteFormatterService routeFormatter;
    
    private Graph latestGraph;
    private List<String> latestPath;

    public RoutingService(DaoFactory daoFactory) {
        this.graphService = new GraphServiceImpl(daoFactory);
        this.pathFinder = new AStarPathFinderService();
        this.routeFormatter = new RouteFormatterServiceImpl();
    }

    // For testing with custom implementations
    RoutingService(GraphService graphService, PathFinderService pathFinder, 
                   RouteFormatterService routeFormatter) {
        this.graphService = graphService;
        this.pathFinder = pathFinder;
        this.routeFormatter = routeFormatter;
    }

    public Graph getLatestGraph() {
        return latestGraph;
    }

    public List<String> getLatestPath() {
        return latestPath;
    }

    public List<Map<String, Object>> findRoute(Map<?, ?> routeFrom, Map<?, ?> to,
            String startingAtStr, Double walkingSpeedKmh) throws IOException, SQLException {
            
        // Extract and validate coordinates
        LocationData locationData = LocationParser.parseLocations(routeFrom, to);
        if (locationData == null) {
            return null;
        }
        if (locationData.fromLat == locationData.toLat &&
            locationData.fromLon == locationData.toLon) {

            Map<String, Object> step = new HashMap<>();
            step.put("mode", "walk");
            step.put("startTime", startingAtStr);
            step.put("duration", 0);
            step.put("to", Map.of("lat", locationData.toLat, "lon", locationData.toLon));

            List<Map<String, Object>> steps = new ArrayList<>();
            steps.add(step);

            return steps;
        }

        
        // Process walking speed and time
        double finalWalkingSpeed = walkingSpeedKmh != null ? walkingSpeedKmh : 5.0;
        LocalTime startTime = TimeParser.parseTime(startingAtStr);
        if (startTime == null) {
            return null;
        }
        double straightLineDistance = GeoUtils.haversine(
            locationData.fromLat, locationData.fromLon,
            locationData.toLat, locationData.toLon
        ); // in km

        if (straightLineDistance < 0.2) { // e.g. 200m
            double duration = (straightLineDistance / finalWalkingSpeed) * 60;

            System.err.println("Direct walk fallback triggered: distance = " + straightLineDistance + " km");

            Map<String, Object> directStep = new HashMap<>();
            directStep.put("mode", "walk");
            directStep.put("startTime", startingAtStr);
            directStep.put("duration", duration);
            directStep.put("to", Map.of("lat", locationData.toLat, "lon", locationData.toLon));

            return List.of(directStep);
        }
        // Build the multimodal graph
        this.latestGraph = graphService.buildGraph(
            locationData.fromLat, locationData.fromLon,
            locationData.toLat, locationData.toLon,
            finalWalkingSpeed, startTime);
            
        // Find the shortest path using A*
        this.latestPath = pathFinder.findShortestPath(latestGraph, "-1", "-2");
        
        if (latestPath == null || latestPath.isEmpty()) {
            System.err.println("No path found between source and target.");

            Map<String, Object> fallback = new HashMap<>();
            fallback.put("mode", "walk");
            fallback.put("startTime", startingAtStr);
            fallback.put("duration", GeoUtils.calculateWalkingDuration(locationData.fromLat, locationData.fromLon, locationData.toLat, locationData.toLon, finalWalkingSpeed));
            fallback.put("to", Map.of("lat", locationData.toLat, "lon", locationData.toLon));

            return List.of(fallback);
        }

        
        // Format the route information for client consumption
        return routeFormatter.formatRoute(latestGraph, latestPath, startTime);
    }
}

class LocationData {
    final double fromLat;
    final double fromLon;
    final double toLat;
    final double toLon;
    
    LocationData(double fromLat, double fromLon, double toLat, double toLon) {
        this.fromLat = fromLat;
        this.fromLon = fromLon;
        this.toLat = toLat;
        this.toLon = toLon;
    }
}

class LocationParser {
    static LocationData parseLocations(Map<?, ?> from, Map<?, ?> to) {
        Double fromLat = getDoubleValue(from, "lat");
        Double fromLon = getDoubleValue(from, "lon");
        Double toLat = getDoubleValue(to, "lat");
        Double toLon = getDoubleValue(to, "lon");
        
        if (fromLat == null || fromLon == null || toLat == null || toLon == null) {
            return null;
        }
        
        return new LocationData(fromLat, fromLon, toLat, toLon);
    }
    
    private static Double getDoubleValue(Map<?, ?> map, String key) {
        Object value = map.get(key);
        //System.err.printf("Extracting key '%s': value=%s (%s)\n",
            //key, value, value != null ? value.getClass().getSimpleName() : "null");

        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        } else if (value instanceof String s) {
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.err.println("Failed to parse string: " + s);
                return null;
            }
        }
        return null;
    }

}

class TimeParser {
    static LocalTime parseTime(String timeString) {
        if (timeString == null) {
            return LocalTime.now();
        }
        
        try {
            if (timeString.length() == 5) { // HH:MM format
                timeString += ":00";        // Add seconds
            }
            return LocalTime.parse(timeString);
        } catch (Exception e) {
            return null;
        }
    }
}

interface GraphService {
    Graph buildGraph(double fromLat, double fromLon, double toLat, double toLon,
                    double walkingSpeedKmh, LocalTime startTime) throws SQLException;
}

class GraphServiceImpl implements GraphService {
    private final DaoFactory daoFactory;
    
    GraphServiceImpl(DaoFactory daoFactory) {
        this.daoFactory = daoFactory;
    }
    
    @Override
    public Graph buildGraph(double fromLat, double fromLon, double toLat, double toLon,
                           double walkingSpeedKmh, LocalTime startTime) throws SQLException {
        GraphBuilder graphBuilder = new GraphBuilder(daoFactory);
        return graphBuilder.buildCompleteJourneyGraph(
                fromLat, fromLon, toLat, toLon, walkingSpeedKmh, startTime);
    }
}

interface PathFinderService {
    List<String> findShortestPath(Graph graph, String sourceNodeId, String targetNodeId);
}

class AStarPathFinderService implements PathFinderService {
    @Override
    public List<String> findShortestPath(Graph graph, String sourceNodeId, String targetNodeId) {
        return ShortestPathAlgorithms.aStarOnGraph(graph, sourceNodeId, targetNodeId);
    }
}

interface RouteFormatterService {
    List<Map<String, Object>> formatRoute(Graph graph, List<String> path, LocalTime startTime);
}

class RouteFormatterServiceImpl implements RouteFormatterService {
    @Override
    public List<Map<String, Object>> formatRoute(Graph graph, List<String> path, LocalTime startTime) {
        List<Map<String, Object>> steps = new ArrayList<>();
        
        Map<String, StopNode> nodes = graph.getNodes();
        Map<String, List<ConnectionEdge>> connections = graph.getConnectionEdges();
        
        LocalTime currentTime = startTime;
        
        // Process each segment in the path
        for (int i = 0; i < path.size() - 1; i++) {
            String fromNodeId = path.get(i);
            String toNodeId = path.get(i + 1);
            
            ConnectionEdge edge = findEdge(connections, fromNodeId, toNodeId);
            if (edge == null) continue;
            
            StopNode toNode = nodes.get(toNodeId);
            
            Map<String, Object> step = createRouteStep(edge, toNode, currentTime);
            currentTime = currentTime.plusMinutes((long) edge.getDistance());
            
            steps.add(step);
        }
        
        return steps;
    }
    
    private ConnectionEdge findEdge(Map<String, List<ConnectionEdge>> connections, 
    String fromNodeId, String toNodeId) {
        List<ConnectionEdge> edges = connections.get(fromNodeId);
        if (edges == null) return null;
        
        for (ConnectionEdge edge : edges) {
            if (edge.getToStopId().equals(toNodeId)) {
                return edge;
            }
        }
        return null;
    }
    
    private Map<String, Object> createRouteStep(ConnectionEdge edge, StopNode toNode, 
                                              LocalTime startTime) {
        Map<String, Object> step = new HashMap<>();
        
        // Set common fields
        step.put("mode", edge.getMode() == RouteType.WALK ? "walk" : "ride");
        step.put("to", Map.of("lat", toNode.getLatitude(), "lon", toNode.getLongitude()));
        step.put("duration", edge.getDistance());
        step.put("startTime", startTime.format(DateTimeFormatter.ofPattern("HH:mm")));
        
        // For transit edges, add additional info
        if (edge.getMode() != RouteType.WALK) {
            step.put("stop", toNode.getName());
            
            if (edge.getInfo() != null) {
                RouteInfo info = edge.getInfo();
                Map<String, String> routeDetails = new HashMap<>();
                routeDetails.put("operator", info.operator != null ? info.operator : "Unknown Operator");
                routeDetails.put("shortName", info.shortName != null ? info.shortName : "");
                routeDetails.put("longName", info.longName != null ? info.longName : "");
                routeDetails.put("headSign", info.headsign != null ? info.headsign : "");
                step.put("route", routeDetails);
            }
        }
        
        return step;
    }
}
