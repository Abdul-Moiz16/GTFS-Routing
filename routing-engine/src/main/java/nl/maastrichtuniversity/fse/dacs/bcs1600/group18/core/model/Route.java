package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

public class Route {
    private final String routeId;
    private final String agencyId;
    private final String routeShortName;
    private final String routeLongName;
    private final String routeDesc;
    private final int routeType;
    private final String routeUrl;

    public Route(String routeId, String agencyId, String routeShortName, String routeLongName,
                 String routeDesc, int routeType, String routeUrl) {
        this.routeId = routeId;
        this.agencyId = agencyId;
        this.routeShortName = routeShortName;
        this.routeLongName = routeLongName;
        this.routeDesc = routeDesc;
        this.routeType = routeType;
        this.routeUrl = routeUrl;
    }
    public String getRouteId() {
        return routeId;
    }
    public String getAgencyId() {
        return agencyId;
    }
    public String getRouteShortName() {
        return routeShortName;
    }
    public String getRouteLongName() {
        return routeLongName;
    }
    public String getRouteDesc() {
        return routeDesc;
    }
    public int getRouteType() {
        return routeType;
    }
    public String getRouteUrl() {
        return routeUrl;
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

