package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.model;

public class Point {
    private final double lat;
    private final double lon;

    public Point(double lat, double lon) {
        this.lat = lat;
        this.lon = lon;
    }
    public double getLat() { return lat; }
    public double getLon() { return lon; }
}