package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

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
    public String getRouteId() {
        return routeId;
    }
    public String getServiceId() {
        return serviceId;
    }
    public String getTripId() {
        return tripId;
    }
    public String getTripHeadsign() {
        return tripHeadsign;
    }
    public int getDirectionId() {
        return directionId;
    }
    public String getShapeId() {
        return shapeId;
    }
    public int getWheelchairAccessible() {
        return wheelchairAccessible;
    }
    public int getBikesAllowed() {
        return bikesAllowed;
    }
    public int getMaxDelay() {
        return maxDelay;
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

