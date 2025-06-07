package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

import java.sql.SQLException;
import java.util.*;
import javafx.scene.paint.Color;
import java.util.stream.Collectors;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DataSourceProvider;


public class HeatMapBuilder {
    private final Graph graph;

    // Color mapping configuration parameters
    private static final double GREEN_MAX = 15.0;   // Max x for full bright green
    private static final double RED_MIN = 30.0;     // Min x for full bright red
    private static final double RED_MAX = 60.0;     // Max x to start clamping red
    private static final double MIN_BRIGHTNESS = 0.3; // Darkest allowed brightness factor

    private DaoFactory daoFactory;

    public HeatMapBuilder() throws SQLException {
    public HeatMapBuilder(DaoFactory daofactory) throws SQLException {
        this.daoFactory = daofactory;
        System.out.println("Heatmap constructor test");
        GraphBuilder GB = new GraphBuilder(daoFactory);
        System.out.println("Heatmap constructor test 1");
        this.graph = GB.buildGraph();
        System.out.println("Heatmap constructor test 2");
    }

    /**
     * Maps a positive decimal x value to a Color ranging from green to red
     * with darkening on the edges of the range.
     */
    private static Color colorMap(double x) {
        int red, green;

        if (x <= GREEN_MAX) {
            // Darkening green
            double t = clamp(x / GREEN_MAX, 0, 1);
            double brightness = MIN_BRIGHTNESS + (1 - MIN_BRIGHTNESS) * t;
            red = 0;
            green = (int)(255 * brightness);

        } else if (x > GREEN_MAX && x < RED_MIN) {
            // Transition from green to red
            double t = (x - GREEN_MAX) / (RED_MIN - GREEN_MAX); // t in [0,1]
            red = (int)(255 * t);
            green = (int)(255 * (1 - t));

        } else if (x >= RED_MIN && x <= RED_MAX) {
            // Darkening red
            double t = (RED_MAX - x) / (RED_MAX - RED_MIN); // t in [0,1]
            double brightness = MIN_BRIGHTNESS + (1 - MIN_BRIGHTNESS) * clamp(t, 0, 1);
            red = (int)(255 * brightness);
            green = 0;

        } else {
            // Beyond RED_MAX: fixed dark red
            red = (int)(255 * MIN_BRIGHTNESS);
            green = 0;
        }
        // For RGB values in range 0-255 (int)
        Color color = Color.rgb(red, green, 0);
        return color;
    }

    /** Main Output (Step 5)
     * Generate a map of node IDs to colors based on travel times from a starting node
     * @param startNodeId ID of the starting node
     * @return Map of node IDs to their corresponding colors
     */
    public Map<String, Color> generateColorMapFromNode(int startNodeId) {
        Map<StopNode, Double> travelTimes = calculateTravelTimesFromNode(startNodeId);
        return mapTravelTimesToColors(travelTimes);
    }

    /** Step 4
     * Helper method to map travel times to colors
     * @param travelTimes Map of nodes to their travel times in minutes
     * @return Map of node IDs to their corresponding colors
     */
    private Map<String, Color> mapTravelTimesToColors(Map<StopNode, Double> travelTimes) {
        Map<String, Color> colorMap = new HashMap<>();
        for (Map.Entry<StopNode, Double> entry : travelTimes.entrySet()) {
            colorMap.put(Integer.toString(entry.getKey().getId()), colorMap(entry.getValue()));
        }
        return colorMap;
    }

    private static double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

    /** Step 3
     * Calculate travel times from a given node ID to all other nodes
     * @param startNodeId The ID of the starting node
     * @return Map of node to travel time in minutes
     */
    public Map<StopNode, Double> calculateTravelTimesFromNode(int startNodeId) {
        StopNode startNode = graph.getNodes().get(startNodeId);
        if (startNode == null) {
            throw new IllegalArgumentException("Node with ID " + startNodeId + " not found in graph");
        }
        return calculateTravelTimesFromNode(startNode);
    }

    /** Step 2
     * Calculate travel times from a given node to all other nodes using Dijkstra's algorithm
     */
    private Map<StopNode, Double> calculateTravelTimesFromNode(StopNode startNode) {
        // Convert the graph to an adjacency list for Dijkstra's algorithm
        Map<StopNode, List<MinuteEdge>> adjList = convertGraphToAdjacencyList();

        // Initialize distances
        Map<StopNode, Double> distances = new HashMap<>();
        PriorityQueue<StopNode> pq = new PriorityQueue<>(
                Comparator.comparingDouble(distances::get));

        // Set all distances to infinity initially
        graph.getNodes().values().forEach(node -> distances.put(node, Double.POSITIVE_INFINITY));
        distances.put(startNode, 0.0);
        pq.add(startNode);

        // Dijkstra's algorithm
        while (!pq.isEmpty()) {
            StopNode current = pq.poll();

            for (MinuteEdge edge : adjList.getOrDefault(current, Collections.emptyList())) {
                double altDist = distances.get(current) + edge.timeMinutes;
                if (altDist < distances.get(edge.target)) {
                    distances.put(edge.target, altDist);
                    // Update priority queue by removing and re-adding the node
                    pq.remove(edge.target);
                    pq.add(edge.target);
                }
            }
        }

        // Remove the start node from the results
        distances.remove(startNode);

        return distances;
    }

    /** Step 1
     * Convert the graph to an adjacency list with travel times in minutes
     */
    private Map<StopNode, List<MinuteEdge>> convertGraphToAdjacencyList() {
        Map<StopNode, List<MinuteEdge>> adjList = new HashMap<>();

        for (StopNode node : graph.getNodes().values()) {
            List<ConnectionEdge> edges = graph.getConnectionEdges().getOrDefault(node.getId(), Collections.emptyList());
            List<MinuteEdge> minuteEdges = edges.stream()
                    .map(edge -> new MinuteEdge(
                            graph.getNodes().get(edge.getToStopId()),
                            edge.getDistance())) // Distance is already in minutes
                    .collect(Collectors.toList());
            adjList.put(node, minuteEdges);
        }

        return adjList;
    }

    /**
     * Helper class for Dijkstra's algorithm edges
     */
    private static class MinuteEdge {
        StopNode target;
        double timeMinutes;

        MinuteEdge(StopNode target, double timeMinutes) {
            this.target = target;
            this.timeMinutes = timeMinutes;
        }
    }
}
