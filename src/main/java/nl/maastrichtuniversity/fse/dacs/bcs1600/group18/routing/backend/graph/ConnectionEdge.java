package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;

public class ConnectionEdge {
    private final String fromStopId;
    private final String toStopId;
    private final double distance;
    private final RouteType mode;
    private RouteInfo info;

    
    public ConnectionEdge(String fromStopId, String toStopId, double distance,RouteType mode) {
        this.fromStopId=fromStopId;
        this.toStopId=toStopId;
        this.distance=distance;
        this.mode=mode;
    }
    public ConnectionEdge(String fromStopId, String toStopId, double distance,RouteType mode, RouteInfo info) {
        this.fromStopId=fromStopId;
        this.toStopId=toStopId;
        this.distance=distance;
        this.mode=mode;
        this.info=info;
    }
    
    public RouteType getMode() {
        return mode;
    }
    

    public String getFromStopId() {
        return fromStopId;
    }

    public String getToStopId() {
        return toStopId;
    }

    public double getDistance() {
        return distance;
    }
    public RouteInfo getInfo(){
        return info;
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
