package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;

public class ConnectionEdge {
    private final int fromStopId;
    private final int toStopId;
    private final double distance;
    private final RouteType mode;
    private RouteInfo info;

    
    public ConnectionEdge(int fromStopId, int toStopId, double distance,RouteType mode) {
        this.fromStopId=fromStopId;
        this.toStopId=toStopId;
        this.distance=distance;
        this.mode=mode;
    }
    public ConnectionEdge(int fromStopId, int toStopId, double distance,RouteType mode, RouteInfo info) {
        this.fromStopId=fromStopId;
        this.toStopId=toStopId;
        this.distance=distance;
        this.mode=mode;
        this.info=info;
    }
    
    public RouteType getMode() {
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
