package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms;

import java.util.*;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.ConnectionEdge;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.Graph;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.StopNode;

/**
 * A utility class that provides implementations for Dijkstra's and A* shortest path algorithms.
 */
public class ShortestPathAlgorithms {

    /**
     * A simple helper class to represent an edge to a neighbor node and its associated cost.
     */
    public static class Edge {
        public int neighbor;
        public double cost;

        public Edge(int neighbor, double cost) {
            this.neighbor = neighbor;
            this.cost = cost;
        }
    }
    public static class Coordinate {
        public double x;
        public double y;

        public Coordinate(double x, double y) {
            this.x = x;
            this.x = y;
        }
    }

    // ==========================================================================
    // DIJKSTRA ALGORITHM
    // ==========================================================================

    public static List<Integer> dijkstra(Map<Integer, List<Edge>> graph, int source, int target) {
        // Distance map will store the best known distance from 'source' to every node
        Map<Integer, Double> distance = new HashMap<>();
        // This will store the parent of each node in the path to reconstruct the route later
        Map<Integer, Integer> parent = new HashMap<>();

        // Initialize distances to "infinity" except for the source
        for (Integer node : graph.keySet()) {
            distance.put(node, Double.POSITIVE_INFINITY);
        }
        distance.put(source, 0.0);

        // A priority queue to pick the next edge with the minimal distance
        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> Double.compare(distance.get(a), distance.get(b)));
        pq.offer(source);

        while (!pq.isEmpty()) {
            int current = pq.poll();

            // If we reach the target, we can stop early
            if (current == target) {
                break;
            }

            // Explore neighbors
            for (Edge edge : graph.getOrDefault(current, Collections.emptyList())) {
                double altDist = distance.get(current) + edge.cost;
                if (altDist < distance.get(edge.neighbor)) {
                    distance.put(edge.neighbor, altDist);
                    parent.put(edge.neighbor, current);
                    pq.remove(edge.neighbor);  // Force priority queue to re-check priorities
                    pq.offer(edge.neighbor);
                }
            }
        }

        // Reconstruct path from source to target
        return List.of(0,0);//reconstructPath(parent, source, target);
    }

    // ==========================================================================
    // A* ALGORITHM
    // ==========================================================================

    public static List<String> aStarOnGraph(Graph graph, String source, String target) {
        StopNode source_node=graph.getNodes().get(source);
        StopNode target_node=graph.getNodes().get(target);
        // gScore holds the cost of getting from the source to a given node
        Map<String, Double> gScore = new HashMap<>();
        // fScore holds the total cost of getting from the source to the target, i.e. gScore + heuristic
        Map<String, Double> fScore = new HashMap<>();
        // We'll track parents for path reconstruction
        Map<String, String> parent = new HashMap<>();

        for (StopNode node : graph.getNodes().values()) {
            gScore.put(node.getId(), Double.POSITIVE_INFINITY);
            fScore.put(node.getId(), Double.POSITIVE_INFINITY);
        }

        gScore.put(source_node.getId(), 0.0);
        fScore.put(source_node.getId(), heuristicCost(source_node, target_node));

        // Priority queue based on the lowest fScore
        PriorityQueue<String> openSet = new PriorityQueue<>((a, b) -> Double.compare(fScore.get(a), fScore.get(b)));
        openSet.add(source);

        while (!openSet.isEmpty()) {
            String current_id = openSet.poll();

            // If we reached the target, we can reconstruct and return the path
            if (current_id == target) {
                return reconstructPath(parent, source, target);
            }

            // For each neighbor of current
            for (ConnectionEdge edge : graph.getConnectionEdges().getOrDefault(current_id, Collections.emptyList())) {
                double tentativeGScore = gScore.get(current_id) + edge.getDistance();
                if (tentativeGScore < gScore.get(edge.getToStopId())) {
                    // This path to neighbor is better than any previous one
                    parent.put(edge.getToStopId(), current_id);
                    gScore.put(edge.getToStopId(), tentativeGScore);

                    StopNode stop_to=graph.getNodes().get(edge.getToStopId());
                    fScore.put(edge.getToStopId(), tentativeGScore + heuristicCost(stop_to, target_node));

                    // If neighbor is not in openSet, add it (or update priority)
                    if (!openSet.contains(edge.getToStopId())) {
                        openSet.add(edge.getToStopId());
                    }
                }
            }
        }

        // If we get here, no path was found
        return Collections.emptyList();
    }

    private static double heuristicCost(StopNode start_node, StopNode goal_node) {
        Coordinate c1 =new Coordinate(start_node.getLatitude(), start_node.getLongitude());
        Coordinate c2 = new Coordinate(goal_node.getLatitude(), goal_node.getLongitude());
        if (c1 == null || c2 == null) {
            return 0.0; // fallback to zero if unknown
        }
        double dx = c1.x - c2.x;
        double dy = c1.y - c2.y;
        return Math.sqrt(dx * dx + dy * dy); // Euclidean distance
    }

    /**
     * Reconstructs the path from source to target using the 'parent' map built during the
     * shortest-path search.
     *
     * @param parent map of node -> parent node
     * @param source start node
     * @param target end node
     * @return       a list of node IDs representing the path from source to target
     */
    private static List<String> reconstructPath(Map<String, String> parent, String source, String target) {
        List<String> path = new ArrayList<>();
        String current = target;

        // Move backwards from target to source using the parent map
        while (parent.containsKey(current) || current == source) {
            path.add(current);
            if (current == source) {
                break;
            }
            current = parent.get(current);
        }

        // Reverse it to get source -> target
        Collections.reverse(path);
        // If the path doesn't start with the source, it means there was no valid route
        if (path.isEmpty() || path.get(0) != source) {
            return Collections.emptyList();
        }

        return path;
    }
}
