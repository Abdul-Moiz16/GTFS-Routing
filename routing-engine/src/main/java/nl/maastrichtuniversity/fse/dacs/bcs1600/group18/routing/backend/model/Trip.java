package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class Trip {
    private final String routeId;
    private final String serviceId;
    private final String tripId;
    private final String tripHeadsign;
    private final int directionId;
    private final String shapeId;
    private final int wheelchairAccessible;
    private final int bikesAllowed;
    private final int maxDelay;

    public Trip(String routeId, String serviceId, String tripId, String tripHeadsign,
                int directionId, String shapeId, int wheelchairAccessible,
                int bikesAllowed, int maxDelay) {
        this.routeId = routeId;
        this.serviceId = serviceId;
        this.tripId = tripId;
        this.tripHeadsign = tripHeadsign;
        this.directionId = directionId;
        this.shapeId = shapeId;
        this.wheelchairAccessible = wheelchairAccessible;
        this.bikesAllowed = bikesAllowed;
        this.maxDelay = maxDelay;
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

