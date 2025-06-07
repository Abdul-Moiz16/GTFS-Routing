package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Graph {
    private Map<Integer,StopNode> nodes;
    private Map<Integer,List< ConnectionEdge>> adj_listMap;

    public Graph() {
        this.nodes = new HashMap<>();
        this.adj_listMap = new HashMap<>();
    }


    public void addStopNode(StopNode node) {
        nodes.put(node.getId(), node);
        this.adj_listMap.put(node.getId(),new ArrayList<>());
    }

    public void addConnectionEdge(StopNode nodeFrom,StopNode nodeTo, int distance) {
        ConnectionEdge edge=new ConnectionEdge(nodeFrom.getId(),nodeTo.getId() , distance);
        adj_listMap.get(nodeFrom.getId()).add(edge);
    }

    public void printGraph() {
        System.out.println("Number of stops: " + nodes.size());
        int edgeCount = adj_listMap.values().stream().mapToInt(List::size).sum();
        System.out.println("Number of edges: " + edgeCount);

        Set<String> seen = new HashSet<>();
        int printed = 0;

        for (Map.Entry<Integer, List<ConnectionEdge>> entry : adj_listMap.entrySet()) {
            for (ConnectionEdge edge : entry.getValue()) {
                String key = edge.getFromStopId() + "→" + edge.getToStopId();
                if (seen.contains(key)) continue;
                seen.add(key);

                System.out.println("Stop " + edge.getFromStopId() + " to Stop " + edge.getToStopId() +
                                " (time: " + edge.getDistance() + ")");
                printed++;
                if (printed >= 5) break;  // limit to first 10 unique connections
            }
            if (printed >= 10) return;
        }
    }

    
    public int getNodeCount() {
        return nodes.size();
    }
    public Map<Integer,StopNode> getNodes() {
        return nodes;
    }
    public StopNode getNodesByID(int id) {
        return nodes.get(id);
    }
    public List<StopNode> getNodesList() {
        return new ArrayList<>(nodes.values());
    }
    
    public int getEdgeCount() {
        return adj_listMap.values().stream().mapToInt(List::size).sum();
    }
    public Map<Integer,List< ConnectionEdge>> getConnectionEdges() {
        return adj_listMap;
    }
    public void addEdge(ConnectionEdge edge) {
        adj_listMap.get(edge.getFromStopId()).add(edge);
    }

    public Map<Integer,List< ConnectionEdge>> getAdjListMap() {
        return adj_listMap;
    }
    
    
}
