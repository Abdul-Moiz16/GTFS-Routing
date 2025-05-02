package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.graph;

public class Graph {
    private final StopNode[] stopNodes;
    private final ConnectionEdge[] connectionEdges;

    public Graph(StopNode[] stopNodes, ConnectionEdge[] connectionEdges) {
        this.stopNodes = stopNodes;
        this.connectionEdges = connectionEdges;
    }

    public StopNode[] getStopNodes() {
        return stopNodes;
    }

    public ConnectionEdge[] getConnectionEdges() {
        return connectionEdges;
    }

    @Override
    public String toString() {
        return "Graph{" +
                "stopNodes=" + stopNodes.length +
                ", connectionEdges=" + connectionEdges.length +
                '}';
    }
    
}
