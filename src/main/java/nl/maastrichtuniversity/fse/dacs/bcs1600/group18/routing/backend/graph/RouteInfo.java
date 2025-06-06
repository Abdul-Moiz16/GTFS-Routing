package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph;

public class RouteInfo{
    public final String operator;
    public final String shortName;
    public final String longName;
    public final String headsign;
    public RouteInfo(String operator, String shortName, String longName, String headsign) {
        this.operator = operator;
        this.shortName = shortName;
        this.longName = longName;
        this.headsign = headsign;
    }
}
