package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms;

import java.util.*;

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

    /**
     * A simple helper class to store 2D coordinates for your graph’s nodes (useful for A*).
     */
    public static class Coordinate {
        public double x;
        public double y;

        public Coordinate(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    // ==========================================================================
    // DIJKSTRA ALGORITHM
    // ==========================================================================

    /**
     * Performs Dijkstra’s algorithm to find the shortest path from a source to a target.
     *
     * @param graph  adjacency list: node -> list of edges
     * @param source the start node
     * @param target the end (goal) node
     * @return       the list of node IDs representing the shortest path from source to target
     */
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
        return reconstructPath(parent, source, target);
    }

    // ==========================================================================
    // A* ALGORITHM
    // ==========================================================================

    /**
     * Performs the A* algorithm to find the shortest path from a source to a target.
     *
     * @param graph        adjacency list: node -> list of edges
     * @param source       the start node
     * @param target       the end (goal) node
     * @param coordinates  mapping of node IDs to their (x, y) coordinates
     * @return             the list of node IDs representing the shortest path from source to target
     */
    public static List<Integer> aStar(Map<Integer, List<Edge>> graph, 
                                      int source, 
                                      int target,
                                      Map<Integer, Coordinate> coordinates) {
        // gScore holds the cost of getting from the source to a given node
        Map<Integer, Double> gScore = new HashMap<>();
        // fScore holds the total cost of getting from the source to the target, i.e. gScore + heuristic
        Map<Integer, Double> fScore = new HashMap<>();
        // We'll track parents for path reconstruction
        Map<Integer, Integer> parent = new HashMap<>();

        for (Integer node : graph.keySet()) {
            gScore.put(node, Double.POSITIVE_INFINITY);
            fScore.put(node, Double.POSITIVE_INFINITY);
        }

        gScore.put(source, 0.0);
        fScore.put(source, heuristicCost(source, target, coordinates));

        // Priority queue based on the lowest fScore
        PriorityQueue<Integer> openSet = new PriorityQueue<>((a, b) -> Double.compare(fScore.get(a), fScore.get(b)));
        openSet.add(source);

        while (!openSet.isEmpty()) {
            int current = openSet.poll();

            // If we reached the target, we can reconstruct and return the path
            if (current == target) {
                return reconstructPath(parent, source, target);
            }

            // For each neighbor of current
            for (Edge edge : graph.getOrDefault(current, Collections.emptyList())) {
                double tentativeGScore = gScore.get(current) + edge.cost;
                if (tentativeGScore < gScore.get(edge.neighbor)) {
                    // This path to neighbor is better than any previous one
                    parent.put(edge.neighbor, current);
                    gScore.put(edge.neighbor, tentativeGScore);
                    fScore.put(edge.neighbor, tentativeGScore + heuristicCost(edge.neighbor, target, coordinates));

                    // If neighbor is not in openSet, add it (or update priority)
                    if (!openSet.contains(edge.neighbor)) {
                        openSet.add(edge.neighbor);
                    }
                }
            }
        }

        // If we get here, no path was found
        return Collections.emptyList();
    }

    /**
     * An example of a simple heuristic function for 2D coordinate geometry.
     * 
     * @param node       the current node
     * @param goal       the target node
     * @param coordinates node -> coordinate mapping
     * @return          the Euclidean distance between the current node and the goal
     */
    private static double heuristicCost(int node, int goal, Map<Integer, Coordinate> coordinates) {
        Coordinate c1 = coordinates.get(node);
        Coordinate c2 = coordinates.get(goal);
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
    private static List<Integer> reconstructPath(Map<Integer, Integer> parent, int source, int target) {
        List<Integer> path = new ArrayList<>();
        int current = target;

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
