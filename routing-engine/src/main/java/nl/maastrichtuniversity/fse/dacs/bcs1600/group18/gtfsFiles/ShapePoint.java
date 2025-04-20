package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class ShapePoint {
    public final String shapeId;
    public final double lat;
    public final double lon;
    public final int sequence;

    public ShapePoint(String shapeId, double lat, double lon, int sequence) {
        this.shapeId = shapeId;
        this.lat = lat;
        this.lon = lon;
        this.sequence = sequence;
    }

    @Override
    public String toString() {
        return shapeId + " -> (" + lat + ", " + lon + ") #" + sequence;
    }
}
