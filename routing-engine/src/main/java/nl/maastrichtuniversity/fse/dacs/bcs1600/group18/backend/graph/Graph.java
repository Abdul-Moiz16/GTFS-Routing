package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.graph;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Graph {
    private Map<Integer,StopNode> nodes;
    private Map<Integer,List< ConnectionEdge>> adj_listMap;
    public Graph() {
        this.adj_listMap=new HashMap<>();
    }

    public void addStopNode(StopNode node) {
        nodes.put(node.getId(), node);
        this.adj_listMap.put(node.getId(),new ArrayList<>());
    }

    public void addConnectionEdge(StopNode nodeFrom,StopNode nodeTo, int distance) {
        ConnectionEdge edge=new ConnectionEdge(nodeFrom.getId(),nodeTo.getId() , distance);
        adj_listMap.get(nodeFrom.getId()).add(edge);
    }

    
}
