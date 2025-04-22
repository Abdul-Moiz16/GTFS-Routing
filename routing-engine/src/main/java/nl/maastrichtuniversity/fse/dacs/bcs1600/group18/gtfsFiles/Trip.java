package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Trip {
    public final String routeId;
    public final String serviceId;
    public final String tripId;
    public final String tripHeadsign;
    public final int directionId;
    public final String shapeId;
    public final int wheelchairAccessible;
    public final int bikesAllowed;
    public final int maxDelay;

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

