package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;



public class StopTime {
    private final String tripId;
    private final String arrivalTime;
    private final String departureTime;
    private final String stopId;
    private final int stopSequence;
    private final String stopHeadsign;
    private final int pickupType;
    private final int dropOffType;
    private final double shapeDistTraveled;
    private final int timepoint;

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

    public int getStopSequence() {
         return this.stopSequence; 
    }

    public String getStopId() {
         return this.stopId; 
    }
    public String getTripId() {
        return this.tripId;
    }
    public String getDepartureTime() {
        return this.departureTime;
    }

    public String getArrivalTime() {
        return this.arrivalTime;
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