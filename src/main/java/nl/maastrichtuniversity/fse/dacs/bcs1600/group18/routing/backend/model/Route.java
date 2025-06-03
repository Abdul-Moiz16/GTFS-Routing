package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

public class Route {
    public final String routeId;
    public final String agencyId;
    public final String routeShortName;
    public final String routeLongName;
    public String routeDesc;
    public int routeType;
    public String routeUrl;

    public Route(String routeId, String agencyId, String routeShortName, String routeLongName) {
        this.routeId = routeId;
        this.agencyId = agencyId;
        this.routeShortName = routeShortName;
        this.routeLongName = routeLongName;
    }
    public String getRouteId() {
        return this.routeId;
    }
    
    public String getShortName() {
        return this.routeShortName; // or routeShortName if you followed GTFS field names
    }
    
    public String getLongName() {
        return this.routeLongName; // or routeLongName
    }
    
    public String getAgencyId() {
        return this.agencyId;
    }
    

    @Override
    public String toString() {
        return "Route{" +
                "routeId='" + routeId + '\'' +
                ", agencyId='" + agencyId + '\'' +
                ", routeShortName='" + routeShortName + '\'' +
                ", routeLongName='" + routeLongName + '\'' +
                ", routeType=" + routeType +
                ", routeUrl='" + routeUrl + '\'' +
                '}';
    }
}

