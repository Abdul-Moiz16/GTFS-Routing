package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class StopTime {
    public final String tripId;
    public final String arrivalTime;
    public final String departureTime;
    public final String stopId;
    public final int stopSequence;

    public StopTime(String tripId, String arrivalTime, String departureTime, String stopId, int stopSequence) {
        this.tripId = tripId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopId = stopId;
        this.stopSequence = stopSequence;
    }

    @Override
    public String toString() {
        return "Trip " + tripId + " - Stop " + stopId + " at " + arrivalTime;
    }
}
