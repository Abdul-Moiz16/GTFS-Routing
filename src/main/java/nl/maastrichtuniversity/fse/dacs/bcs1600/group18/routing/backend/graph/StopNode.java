package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

public class StopNode {
    private final String id;
    private final String stop_name;
    private final double latitude;
    private final double longitude;

    public StopNode(String id, String stop_name, double latitude, double longitude) {
        this.id = id;
        this.stop_name = stop_name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return stop_name;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return "StopNode{" +
                "id=" + id +
                ", name='" + stop_name + '\'' +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                '}';
    }
    
}
