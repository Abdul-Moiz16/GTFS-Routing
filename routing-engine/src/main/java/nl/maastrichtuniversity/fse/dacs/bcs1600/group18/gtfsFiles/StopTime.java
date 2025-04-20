package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class StopTime {
    public final String tripId;
    public final String arrivalTime;
    public final String departureTime;
    public final String stopId;
    public final int stopSequence;
    public final String stopHeadsign;
    public final int pickupType;
    public final int dropOffType;
    public final double shapeDistTraveled;
    public final int timepoint;

    public StopTime(String tripId, String arrivalTime, String departureTime, String stopId, int stopSequence,
                    String stopHeadsign, int pickupType, int dropOffType, double shapeDistTraveled, int timepoint) {
        this.tripId = tripId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopId = stopId;
        this.stopSequence = stopSequence;
        this.stopHeadsign = stopHeadsign;
        this.pickupType = pickupType;
        this.dropOffType = dropOffType;
        this.shapeDistTraveled = shapeDistTraveled;
        this.timepoint = timepoint;
    }

    @Override
    public String toString() {
        return "StopTime{" +
                "tripId='" + tripId + '\'' +
                ", arrivalTime='" + arrivalTime + '\'' +
                ", departureTime='" + departureTime + '\'' +
                ", stopId='" + stopId + '\'' +
                ", stopSequence=" + stopSequence +
                ", stopHeadsign='" + stopHeadsign + '\'' +
                ", pickupType=" + pickupType +
                ", dropOffType=" + dropOffType +
                ", shapeDistTraveled=" + shapeDistTraveled +
                ", timepoint=" + timepoint +
                '}';
    }
    
}