package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class FareRule {
    public final String fareId;
    public final String routeId;
    public final String originId;
    public final String destinationId;
    public final String containsId; // optional

    public FareRule(String fareId, String routeId, String originId,
                    String destinationId, String containsId) {
        this.fareId = fareId;
        this.routeId = routeId;
        this.originId = originId;
        this.destinationId = destinationId;
        this.containsId = containsId;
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


