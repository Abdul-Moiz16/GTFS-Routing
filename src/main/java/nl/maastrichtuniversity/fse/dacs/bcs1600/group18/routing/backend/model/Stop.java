package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class Stop {
    private final String stopId;
    private final String stopName;
    private final double stopLat;
    private final double stopLon;
    private final int vehicleType;

    public Stop(String stopId, String stopName, double stopLat, double stopLon, int vehicleType) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
        this.vehicleType = vehicleType;
    }
    
    public Stop(String stopId, String stopName, double stopLat, double stopLon) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
        this.vehicleType = -1;
    }
    
    public double getLat() {
        return this.stopLat;
    }
    public double getLon() {
        return this.stopLon;
    }
    public String getStopId() {
        return this.stopId;
    }
    public String getStopName() {
        return this.stopName;
    }
    
    @Override
    public String toString() {
        return "Stop{" +
               "stopId='" + stopId + '\'' +
               ", stopName='" + stopName + '\'' +
               ", stopLat=" + stopLat +
               ", stopLon=" + stopLon +
               ", vehicleType='" + vehicleType + '\'' +
               '}';
    }
}

