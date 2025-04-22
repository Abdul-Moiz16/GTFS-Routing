package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Stop {
    public final String stopId;
    public final String stopCode;
    public final String stopName;
    public final String stopDesc;
    public final double stopLat;
    public final double stopLon;
    public final String zoneId;
    public final String stopUrl;
    public final int locationType;
    public final String parentStation;
    public final int wheelchairBoarding;
    public final String platformCode;
    public final String vehicleType;
    public final double radius;

    public Stop(String stopId, String stopCode, String stopName, String stopDesc,
                double stopLat, double stopLon, String zoneId, String stopUrl,
                int locationType, String parentStation, int wheelchairBoarding,
                String platformCode, String vehicleType, double radius) {
        this.stopId = stopId;
        this.stopCode = stopCode;
        this.stopName = stopName;
        this.stopDesc = stopDesc;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
        this.zoneId = zoneId;
        this.stopUrl = stopUrl;
        this.locationType = locationType;
        this.parentStation = parentStation;
        this.wheelchairBoarding = wheelchairBoarding;
        this.platformCode = platformCode;
        this.vehicleType = vehicleType;
        this.radius = radius;
    }

    @Override
    public String toString() {
        return "Stop{" +
               "stopId='" + stopId + '\'' +
               ", stopCode='" + stopCode + '\'' +
               ", stopName='" + stopName + '\'' +
               ", stopDesc='" + stopDesc + '\'' +
               ", stopLat=" + stopLat +
               ", stopLon=" + stopLon +
               ", zoneId='" + zoneId + '\'' +
               ", stopUrl='" + stopUrl + '\'' +
               ", locationType=" + locationType +
               ", parentStation='" + parentStation + '\'' +
               ", wheelchairBoarding=" + wheelchairBoarding +
               ", platformCode='" + platformCode + '\'' +
               ", vehicleType='" + vehicleType + '\'' +
               ", radius=" + radius +
               '}';
    }
}
