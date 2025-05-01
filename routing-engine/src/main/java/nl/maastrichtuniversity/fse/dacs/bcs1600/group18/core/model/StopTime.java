package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

import java.sql.Time;

public class StopTime {
    private final String tripId;
    private final Time arrivalTime;
    private final Time departureTime;
    private final String stopId;
    private final int stopSequence;
    private final String stopHeadsign;
    private final int pickupType;
    private final int dropOffType;
    private final double shapeDistTraveled;
    private final int timepoint;

    public StopTime(String tripId, Time arrivalTime, Time departureTime, String stopId, int stopSequence,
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
    public String getTripId() {
        return tripId;
    }
    public Time getArrivalTime() {
        return arrivalTime;
    }
    public Time getDepartureTime() {
        return departureTime;
    }
    public String getStopId() {
        return stopId;
    }
    public int getStopSequence() {
        return stopSequence;
    }
    public String getStopHeadsign() {
        return stopHeadsign;
    }
    public int getPickupType() {
        return pickupType;
    }
    public int getDropOffType() {
        return dropOffType;
    }
    public double getShapeDistTraveled() {
        return shapeDistTraveled;
    }
    public int getTimepoint() {
        return timepoint;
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