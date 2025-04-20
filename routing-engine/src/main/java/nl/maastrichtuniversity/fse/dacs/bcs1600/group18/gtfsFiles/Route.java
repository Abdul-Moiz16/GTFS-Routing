package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Route {
    public final String routeId;
    public final String agencyId;
    public final String routeShortName;
    public final String routeLongName;
    public final String routeType;

    public Route(String routeId, String agencyId, String shortName, String longName, String type) {
        this.routeId = routeId;
        this.agencyId = agencyId;
        this.routeShortName = shortName;
        this.routeLongName = longName;
        this.routeType = type;
    }

    @Override
    public String toString() {
        return routeShortName + " - " + routeLongName;
    }
}
