package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class Trip {
    private final String routeId;
    private final String serviceId;
    private final String tripId;
    private final String tripHeadsign;
    private int directionId;
    private String shapeId;
    private int wheelchairAccessible;
    private int bikesAllowed;
    private int maxDelay;

    public Trip(String routeId, String serviceId, String tripId, String tripHeadsign) {
        this.routeId = routeId;
        this.serviceId = serviceId;
        this.tripId = tripId;
        this.tripHeadsign = tripHeadsign;
    }
    public String getTripId() {
        return this.tripId;
    }
    
    public String getRouteId() {
        return this.routeId;
    }
    
    public String getHeadSign() {
        return this.tripHeadsign;
    }
    public String getServiceId() {
        return this.serviceId;
    }
    

    @Override
    public String toString() {
        return "Trip{" +
                "routeId='" + routeId + '\'' +
                ", serviceId='" + serviceId + '\'' +
                ", tripId='" + tripId + '\'' +
                ", headsign='" + tripHeadsign + '\'' +
                ", direction=" + directionId +
                ", shapeId='" + shapeId + '\'' +
                ", wheelchair=" + wheelchairAccessible +
                ", bikes=" + bikesAllowed +
                ", maxDelay=" + maxDelay +
                '}';
    }
}

