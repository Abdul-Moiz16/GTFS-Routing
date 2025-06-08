package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Stop {
    // private final String stopId;
    private String stopId;
    private  String stopCode;
    // private final String stopName;
    private String stopName;
    private  String stopDesc;
    private final double stopLat;
    private final double stopLon;
    private  String zoneId;
    private  String stopUrl;
    private  int locationType;
    private  String parentStation;
    private  int wheelchairBoarding;
    private  String platformCode;
    private  String vehicleType;
    private  double radius;
    private Circle marker;
//    private Color color;

    public Stop(String stopId, String stopName, double stopLat, double stopLon) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
    }

    public Stop(double stopLat, double stopLon) {
        this.stopLat = stopLat;
        this.stopLon = stopLon;
    }
    
    public double getLat() {
        return this.stopLat;
    }
    public double getLon() {
        return this.stopLon;
    }
    public String getStopId() {
        return this.stopId;
    }
    public String getStopName() {
        return this.stopName;
    }
    public String getVehicleType() { return this.vehicleType; }
    public int getWheelchairBoarding() { return this.wheelchairBoarding;}
//    public Color getColor() {
//            String colorString = marker.getFill().toString();
//            String[] components=colorString.substring(colorString.indexOf('[')+1,colorString.indexOf(']')).split(",");
//            int r=Integer.parseInt(components[0].replace("r=",""));
//            int g=Integer.parseInt(components[1].replace("g=",""));
//            int b=Integer.parseInt(components[2].replace("b=",""));
//            return(Color.rgb(r, g, b));
//    }
//
//    public void setColor(Color color) { marker.setFill(color); }
    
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

