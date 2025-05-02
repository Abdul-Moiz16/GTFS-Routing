package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

public class ShapePoint {
    private final String shapeId;
    private final double latitude;
    private final double longitude;
    private final int sequence;
    private final double distanceTraveled;

    public ShapePoint(String shapeId, double latitude, double longitude, int sequence, double distanceTraveled) {
        this.shapeId = shapeId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.sequence = sequence;
        this.distanceTraveled = distanceTraveled;
    }
    public String getShapeId() {
        return shapeId;
    }
    public double getLatitude() {
        return latitude;
    }
    public double getLongitude() {
        return longitude;
    }
    public int getSequence() {
        return sequence;
    }
    public double getDistanceTraveled() {
        return distanceTraveled;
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
