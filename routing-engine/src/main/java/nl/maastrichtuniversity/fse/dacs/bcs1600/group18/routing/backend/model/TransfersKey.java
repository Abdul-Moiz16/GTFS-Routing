package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class TransfersKey {
    private String fromStopId;
    private String toStopId;
    
    public TransfersKey(String fromStopId, String toStopId) {
        this.fromStopId = fromStopId;
        this.toStopId = toStopId;
    }
    public String getFromStopId() {
        return fromStopId;
    }
    public String getToStopId() {
        return toStopId;
    }
}
