package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class ShapePoint {
    public final String shapeId;
    public final double latitude;
    public final double longitude;
    public final int sequence;
    public final double distanceTraveled;

    public ShapePoint(String shapeId, double latitude, double longitude, int sequence, double distanceTraveled) {
        this.shapeId = shapeId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.sequence = sequence;
        this.distanceTraveled = distanceTraveled;
    }

    @Override
    public String toString() {
        return "ShapePoint{" +
                "shapeId='" + shapeId + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", sequence=" + sequence +
                ", distanceTraveled=" + distanceTraveled +
                '}';
    }
}
