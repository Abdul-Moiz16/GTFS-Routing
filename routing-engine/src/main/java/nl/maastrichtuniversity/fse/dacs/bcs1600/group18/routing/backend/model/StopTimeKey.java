package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class StopTimeKey{
    private String tripId;
    private int stopSequence;

    public StopTimeKey(String tripId,int stopSequence){
        this.tripId=tripId;
        this.stopSequence=stopSequence;
    }

    public String getTripId() {
        return tripId;
    }
    public int getStopSequence() {
        return stopSequence;
    }
}