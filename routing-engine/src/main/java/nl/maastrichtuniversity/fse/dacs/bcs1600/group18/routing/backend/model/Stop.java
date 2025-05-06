package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class Stop {
    private final String stopId;
    private final String stopCode;
    private final String stopName;
    private final String stopDesc;
    private final double stopLat;
    private final double stopLon;
    private final String zoneId;
    private final String stopUrl;
    private final int locationType;
    private final String parentStation;
    private final int wheelchairBoarding;
    private final String platformCode;
    private final String vehicleType;
    private final double radius;

    public Stop(String stopId, String stopCode, String stopName, String stopDesc,
                double stopLat, double stopLon, String zoneId, String stopUrl,
                int locationType, String parentStation, int wheelchairBoarding,
                String platformCode, String vehicleType, double radius) {
        this.stopId = stopId;
        this.stopCode = stopCode;
        this.stopName = stopName;
        this.stopDesc = stopDesc;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
        this.zoneId = zoneId;
        this.stopUrl = stopUrl;
        this.locationType = locationType;
        this.parentStation = parentStation;
        this.wheelchairBoarding = wheelchairBoarding;
        this.platformCode = platformCode;
        this.vehicleType = vehicleType;
        this.radius = radius;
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
               ", stopCode='" + stopCode + '\'' +
               ", stopName='" + stopName + '\'' +
               ", stopDesc='" + stopDesc + '\'' +
               ", stopLat=" + stopLat +
               ", stopLon=" + stopLon +
               ", zoneId='" + zoneId + '\'' +
               ", stopUrl='" + stopUrl + '\'' +
               ", locationType=" + locationType +
               ", parentStation='" + parentStation + '\'' +
               ", wheelchairBoarding=" + wheelchairBoarding +
               ", platformCode='" + platformCode + '\'' +
               ", vehicleType='" + vehicleType + '\'' +
               ", radius=" + radius +
               '}';
    }
}

