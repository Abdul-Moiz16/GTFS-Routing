package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Trip {
    public final String routeId;
    public final String serviceId;
    public final String tripId;
    public final String headsign;

    public Trip(String routeId, String serviceId, String tripId, String headsign) {
        this.routeId = routeId;
        this.serviceId = serviceId;
        this.tripId = tripId;
        this.headsign = headsign;
    }

    @Override
    public String toString() {
        return "Trip " + tripId + " (" + headsign + ") on Route " + routeId;
    }
}

