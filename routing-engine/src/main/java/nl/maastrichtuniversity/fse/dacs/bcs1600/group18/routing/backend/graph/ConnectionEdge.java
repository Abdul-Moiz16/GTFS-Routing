package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

public class ConnectionEdge {
    private final int fromStopId;
    private final int toStopId;
    private final double distance;
    private final String mode;
    
    public ConnectionEdge(int fromStopId, int toStopId, double distance) {
        this(fromStopId, toStopId, distance, "TRANSIT");
    }
    
    public ConnectionEdge(int fromStopId, int toStopId, double distance, String mode) {
        this.fromStopId = fromStopId;
        this.toStopId = toStopId;
        this.distance = distance;
        this.mode = mode;
    }
    
    public String getMode() {
        return mode;
    }
    

    public int getFromStopId() {
        return fromStopId;
    }

    public int getToStopId() {
        return toStopId;
    }

    public double getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        return "ConnectionEdge{" +
                "fromStopId=" + fromStopId +
                ", toStopId=" + toStopId +
                ", distance=" + distance +
                '}';
    }
    
}
