package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms.ShortestPathAlgorithms.Coordinate;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms.ShortestPathAlgorithms.Edge;

public class ShortestPathAlgorithmsTest {

    @Test
    void testDijkstraFindsCorrectPath() {
        Map<Integer, List<Edge>> graph = new HashMap<>();
        graph.put(0, List.of(new Edge(1, 2.0), new Edge(2, 5.0)));
        graph.put(1, List.of(new Edge(2, 1.0)));
        graph.put(2, List.of());

        List<Integer> expected = List.of(0, 1, 2);
        List<Integer> actual = ShortestPathAlgorithms.dijkstra(graph, 0, 2);

        assertEquals(expected, actual, "Dijkstra should return shortest path [0, 1, 2]");
    }

    @Test
    void testDijkstraNoPathExists() {
        Map<Integer, List<Edge>> graph = new HashMap<>();
        graph.put(0, List.of(new Edge(1, 2.0)));
        graph.put(1, List.of());
        graph.put(2, List.of());  // 2 is unreachable

        List<Integer> result = ShortestPathAlgorithms.dijkstra(graph, 0, 2);

        assertTrue(result.isEmpty(), "Dijkstra should return empty list when no path exists");
    }

    @Test
    void testDijkstraSameSourceAndTarget() {
        Map<Integer, List<Edge>> graph = new HashMap<>();
        graph.put(0, List.of(new Edge(1, 1.0)));
        graph.put(1, List.of(new Edge(2, 2.0)));
        graph.put(2, List.of());

        List<Integer> result = ShortestPathAlgorithms.dijkstra(graph, 1, 1);

        assertEquals(List.of(1), result, "Path from node to itself should be [1]");
    }

    @Test
    void testAStarFindsCorrectPath() {
        Map<Integer, List<Edge>> graph = new HashMap<>();
        graph.put(0, List.of(new Edge(1, 2.0), new Edge(2, 5.0)));
        graph.put(1, List.of(new Edge(2, 1.0)));
        graph.put(2, List.of());

        Map<Integer, Coordinate> coords = new HashMap<>();
        coords.put(0, new Coordinate(0, 0));
        coords.put(1, new Coordinate(1, 0));
        coords.put(2, new Coordinate(2, 0));

        List<Integer> expected = List.of(0, 1, 2);
        List<Integer> actual = ShortestPathAlgorithms.aStar(graph, 0, 2, coords);

        assertEquals(expected, actual, "A* should return shortest path [0, 1, 2]");
    }

    @Test
    void testAStarNoPathExists() {
        Map<Integer, List<Edge>> graph = new HashMap<>();
        graph.put(0, List.of());
        graph.put(1, List.of());
        graph.put(2, List.of());

        Map<Integer, Coordinate> coords = new HashMap<>();
        coords.put(0, new Coordinate(0, 0));
        coords.put(1, new Coordinate(1, 1));
        coords.put(2, new Coordinate(2, 2));

        List<Integer> result = ShortestPathAlgorithms.aStar(graph, 0, 2, coords);

        assertTrue(result.isEmpty(), "A* should return empty list when no path exists");
    }
    @Test
    void testAStarSameSourceAndTarget() {
        Map<Integer, List<Edge>> graph = new HashMap<>();
        graph.put(0, List.of(new Edge(1, 2.0)));
        graph.put(1, List.of(new Edge(2, 1.0)));
        graph.put(2, List.of());

        Map<Integer, Coordinate> coords = new HashMap<>();
        coords.put(0, new Coordinate(0, 0));
        coords.put(1, new Coordinate(1, 0));
        coords.put(2, new Coordinate(2, 0));

        List<Integer> result = ShortestPathAlgorithms.aStar(graph, 2, 2, coords);
        assertEquals(List.of(2), result, "A* path from node to itself should be [2]");
    }
}