package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.*;
import javafx.scene.paint.Color;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;


public class HeatMapBuilder {
    private static final double WALKING_SPEED_KMH = 5.0;
    private final Graph graph;
    private final GraphBuilder graphBuilder;
    private final CompleteNetworkGraphBuilder completeNetworkGraphBuilder;

    // Color mapping configuration parameters
    private static final double GREEN_MAX = 30.0;   // Max x for full bright green
    private static final double RED_MIN = 60.0;     // Min x for full bright red
    private static final double RED_MAX = 120.0;     // Max x to start clamping red
    private static final double MIN_BRIGHTNESS = 0.3; // Darkest allowed brightness factor

    private DaoFactory daoFactory;

    public HeatMapBuilder(DaoFactory daoFactory) {
        System.out.println(1);
        this.daoFactory = daoFactory;
        System.out.println(2);
        this.graphBuilder = new GraphBuilder(daoFactory);
        System.out.println(3);
        this.graph = new Graph();
        System.out.println(4);
        this.completeNetworkGraphBuilder = new CompleteNetworkGraphBuilder(daoFactory);
    }

    /**
     * Maps a positive decimal x value to a Color ranging from green to red
     * with darkening on the edges of the range.
     */
    private Color travelTimeToColor(double minutes) {
        int red, green;

        if (minutes <= GREEN_MAX) {
            // Green gradient (0-15 min)
            double t = minutes / GREEN_MAX; // Normalize to [0,1]
            double brightness = MIN_BRIGHTNESS + (1 - MIN_BRIGHTNESS) * t;
            red = 0;
            green = (int)(255 * brightness);

        } else if (minutes <= RED_MIN) {
            // Yellow gradient (15-30 min)
            double t = (minutes - GREEN_MAX) / (RED_MIN - GREEN_MAX);
            red = (int)(255 * t);
            green = 255 - red;

        } else if (minutes <= RED_MAX) {
            // Red gradient (30-60 min)
            double t = (RED_MAX - minutes) / (RED_MAX - RED_MIN);
            double brightness = MIN_BRIGHTNESS + (1 - MIN_BRIGHTNESS) * t;
            red = (int)(255 * brightness);
            green = 0;

        } else {
            // Dark red (60+ min)
            red = (int)(255 * MIN_BRIGHTNESS);
            green = 0;
        }

        return Color.rgb(red, green, 0);
    }

    /** Main Output (Step 5)
     * Generate a map of node IDs to colors based on travel times from a starting node
     * @return Map of node IDs to their corresponding colors
     */
    public Map<String, Color> generateColorMapFromLocation(Stop walkpoint) throws SQLException {
        // All other stops in the system will be potential destinations
        List<Stop> allStops = daoFactory.getStopDao().findAll();
        List<Stop> nearStartStops = daoFactory.getStopDao().findStopsNear(walkpoint.getLat(), walkpoint.getLon(), 1);
        List<Stop> nearEndStops = daoFactory.getStopDao().findStopsNear(walkpoint.getLat(), walkpoint.getLon(), 100);
        System.out.println("generateColorMapFromLocation");

        // Build graph incrementally from start point and nearby stops
        Graph graph = completeNetworkGraphBuilder.buildCompleteNetwork(
                walkpoint.getLat(),
                walkpoint.getLon(),
                WALKING_SPEED_KMH,
                LocalTime.NOON
        );

        for (Stop stop : allStops) {
            if(!graph.getNodes().containsKey(stop.getStopId())){
                graph.addStopNode(new StopNode(stop.getStopId(), stop.getStopName(), stop.getLat(), stop.getLon()));
            }
        }

        System.out.println("graph generated");

        // Calculate travel times from start node
        Map<String, Double> travelTimes = calculateTravelTimes(graph);

        System.out.println("travel times calculated");

        // Map travel times to colors
        return mapTravelTimesToColors(travelTimes);
    }

    private Map<String, Double> calculateTravelTimes(Graph graph) {
        long startTime = System.currentTimeMillis();

        try {
            // Initialize distances
            Map<String, Double> distances = new HashMap<>();
            PriorityQueue<StopNode> pq = new PriorityQueue<>(
                    Comparator.comparingDouble(node -> distances.get(node.getId()))
            );

            // Set all distances to infinity initially
            graph.getNodes().values().forEach(node ->
                    distances.put(node.getId(), Double.POSITIVE_INFINITY));
            distances.put("-1", 0.0);
            pq.add(graph.getNodeByID("-1"));

            // Dijkstra's algorithm using edge weights (already in minutes)
            while (!pq.isEmpty()) {
                StopNode current = pq.poll();

                for (ConnectionEdge edge : graph.getConnectionEdges().getOrDefault(
                        current.getId(), Collections.emptyList())) {

                    String neighborId = edge.getToStopId();
                    double newDist = distances.get(current.getId()) + edge.getDistance();

                    if (newDist < distances.get(neighborId)) {
                        distances.put(neighborId, newDist);
                        pq.remove(graph.getNodeByID(neighborId));
                        pq.add(graph.getNodeByID(neighborId));
                    }
                }
            }

            // Remove the start node from results
            distances.remove("-1");

            long endTime = System.currentTimeMillis();
            System.out.println("calculateTravelTimes executed in " + (endTime - startTime) + " ms");

            return distances;
        } catch (Exception e) {
            long errorTime = System.currentTimeMillis();
            System.err.println("calculateTravelTimes failed after " + (errorTime - startTime) + " ms");
            throw e;
        }
    }



    /** Step 4
     * Helper method to map travel times to colors
     * @param travelTimes Map of nodes to their travel times in minutes
     * @return Map of node IDs to their corresponding colors
     */
    private Map<String, Color> mapTravelTimesToColors(Map<String, Double> travelTimes) {
        Map<String, Color> colorMap = new HashMap<>();
        travelTimes.forEach((nodeId, time) ->
                colorMap.put(nodeId, travelTimeToColor(time))
        );
        return colorMap;
    }

}
