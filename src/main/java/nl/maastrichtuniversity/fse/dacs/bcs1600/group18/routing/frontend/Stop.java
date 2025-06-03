package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

public class Stop {
    private final String name;
    private final double latitude;
    private final double longitude;

    public Stop(String name, double latitude, double longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() { return name; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }

    @Override
    public String toString() {
        return name;
    }
}