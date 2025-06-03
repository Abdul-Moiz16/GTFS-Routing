package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms.ShortestPathAlgorithms;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.Graph;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.GraphBuilder;

public class RoutingService {
    private final DaoFactory daoFactory;

    public RoutingService(DaoFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public Map<String, Object> findRoute(Map<?, ?> routeFrom, Map<?, ?> to,
            String startingAtStr, Double walkingSpeedKmh) throws IOException, SQLException {

        // Extract coordinates
        Double fromLat = getDoubleValue(routeFrom, "lat");
        Double fromLon = getDoubleValue(routeFrom, "lon");
        Double toLat = getDoubleValue(to, "lat");
        Double toLon = getDoubleValue(to, "lon");

        if (fromLat == null || fromLon == null || toLat == null || toLon == null) {
            return null; // Indicate invalid coordinates
        }

        // Use default walking speed if not specified
        if (walkingSpeedKmh == null) {
            walkingSpeedKmh = 5.0;
        }

        // Parse starting time
        LocalTime startTime = null;
        if (startingAtStr != null) {
            try {
                if (startingAtStr.length() == 5) { // HH:MM format
                    startingAtStr += ":00"; // Add seconds
                }
                startTime = LocalTime.parse(startingAtStr);
            } catch (Exception e) {
                return null; // Indicate invalid time format
            }
        } else {
            // Default to current time if not specified
            startTime = LocalTime.now();
        }

        // Build the multimodal graph
        Graph graph = buildGraph(fromLat, fromLon, toLat, toLon, walkingSpeedKmh, startTime);

        // TODO: Apply routing algorithm to find best path in graph
        // For now, just return basic info for verification
        Map<String, Object> routeInfo = new HashMap<>();
        routeInfo.put("nodes", graph.getNodeCount());
        routeInfo.put("edges", graph.getEdgeCount());

        List<Integer> aStarStops= ShortestPathAlgorithms.aStarOnGraph(graph, -1, -2);
        for(int node:aStarStops){
            System.out.println(node);
        }

        return routeInfo;
    }

    private Graph buildGraph(double fromLat, double fromLon,
            double toLat, double toLon,
            double walkingSpeedKmh, LocalTime startTime) throws SQLException {

        GraphBuilder graphBuilder = new GraphBuilder(daoFactory);
        Graph graph = graphBuilder.buildMultimodalGraph(
                fromLat, fromLon,
                toLat, toLon,
                walkingSpeedKmh,
                startTime);

        return graph;
    }

    private Double getDoubleValue(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return null;
    }

    public void findShortestPath(String from, String to) {
        // TODO: Implement shortest path on graph
    }
}