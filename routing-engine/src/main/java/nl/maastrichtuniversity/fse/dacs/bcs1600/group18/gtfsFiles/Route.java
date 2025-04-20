package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Route {
    public final String routeId;
    public final String agencyId;
    public final String routeShortName;
    public final String routeLongName;
    public final String routeDesc;
    public final int routeType;
    public final String routeUrl;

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

