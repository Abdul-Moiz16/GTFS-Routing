package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms;

import java.util.*;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.ConnectionEdge;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.Graph;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.StopNode;

public class ShortestPathAlgorithms {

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

    // Dijkstra's shortest path algorithm
    public static List<Integer> dijkstra(Map<Integer, List<Edge>> graph, int source, int target) {
        Map<Integer, Double> distance = new HashMap<>();
        Map<Integer, Integer> parent = new HashMap<>();

        for (Integer node : graph.keySet()) {
            distance.put(node, Double.POSITIVE_INFINITY);
        }
        distance.put(source, 0.0);

        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> Double.compare(distance.get(a), distance.get(b)));
        pq.offer(source);

        while (!pq.isEmpty()) {
            int current = pq.poll();

            if (current == target) {
                break;
            }

            for (Edge edge : graph.getOrDefault(current, Collections.emptyList())) {
                double altDist = distance.get(current) + edge.cost;
                if (altDist < distance.get(edge.neighbor)) {
                    distance.put(edge.neighbor, altDist);
                    parent.put(edge.neighbor, current);
                    pq.remove(edge.neighbor);
                    pq.offer(edge.neighbor);
                }
            }
        }

        return List.of(0,0);
    }

    // A* shortest path algorithm
    public static List<String> aStar(Graph graph, String source, String target) {
        StopNode source_node=graph.getNodes().get(source);
        StopNode target_node=graph.getNodes().get(target);
        Map<String, Double> gScore = new HashMap<>();
        Map<String, Double> fScore = new HashMap<>();
        Map<String, String> parent = new HashMap<>();

        for (StopNode node : graph.getNodes().values()) {
            gScore.put(node.getId(), Double.POSITIVE_INFINITY);
            fScore.put(node.getId(), Double.POSITIVE_INFINITY);
        }

        gScore.put(source_node.getId(), 0.0);
        fScore.put(source_node.getId(), heuristicCost(source_node, target_node));

        PriorityQueue<String> openSet = new PriorityQueue<>((a, b) -> Double.compare(fScore.get(a), fScore.get(b)));
        openSet.add(source);

        while (!openSet.isEmpty()) {
            String current_id = openSet.poll();

            if (current_id == target) {
                return reconstructPath(parent, source, target);
            }

            for (ConnectionEdge edge : graph.getConnectionEdges().getOrDefault(current_id, Collections.emptyList())) {
                double tentativeGScore = gScore.get(current_id) + edge.getDistance();
                if (tentativeGScore < gScore.get(edge.getToStopId())) {
                    parent.put(edge.getToStopId(), current_id);
                    gScore.put(edge.getToStopId(), tentativeGScore);

                    StopNode stop_to=graph.getNodes().get(edge.getToStopId());
                    fScore.put(edge.getToStopId(), tentativeGScore + heuristicCost(stop_to, target_node));

                    if (!openSet.contains(edge.getToStopId())) {
                        openSet.add(edge.getToStopId());
                    }
                }
            }
        }

        return Collections.emptyList();
    }

    // Calculate heuristic cost based on euclidean distance
    private static double heuristicCost(StopNode start_node, StopNode goal_node) {
        Coordinate c1 =new Coordinate(start_node.getLatitude(), start_node.getLongitude());
        Coordinate c2 = new Coordinate(goal_node.getLatitude(), goal_node.getLongitude());

        if (c1 == null || c2 == null) {
            return 0.0;
        }

        double dx = c1.x - c2.x;
        double dy = c1.y - c2.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    // Reconstructs the path from source to target using the parent map
    private static List<String> reconstructPath(Map<String, String> parent, String source, String target) {
        List<String> path = new ArrayList<>();
        String current = target;

        while (parent.containsKey(current) || current == source) {
            path.add(current);
            if (current == source) {
                break;
            }
            current = parent.get(current);
        }

        Collections.reverse(path);
        if (path.isEmpty() || path.get(0) != source) {
            return Collections.emptyList();
        }

        return path;
    }
}