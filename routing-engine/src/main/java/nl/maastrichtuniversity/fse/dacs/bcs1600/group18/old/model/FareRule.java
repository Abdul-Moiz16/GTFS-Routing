package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

public class FareRule {
    private final String fareId;
    private final String routeId;
    private final String originId;
    private final String destinationId;
    private final String containsId; // optional

    public FareRule(String fareId, String routeId, String originId,
                    String destinationId, String containsId) {
        this.fareId = fareId;
        this.routeId = routeId;
        this.originId = originId;
        this.destinationId = destinationId;
        this.containsId = containsId;
    }
    public String getFareId() {
        return fareId;
    }
    public String getRouteId() {
        return routeId;
    }
    public String getOriginId() {
        return originId;
    }
    public String getDestinationId() {
        return destinationId;
    }
    public String getContainsId() {
        return containsId;
    }

    @Override
    public String toString() {
        return "FareRule{" +
                "fareId='" + fareId + '\'' +
                ", routeId='" + routeId + '\'' +
                ", originId='" + originId + '\'' +
                ", destinationId='" + destinationId + '\'' +
                ", containsId='" + containsId + '\'' +
                '}';
    }
}


