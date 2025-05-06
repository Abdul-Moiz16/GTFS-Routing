package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.enums;

public enum RouteType {
    TRAM        (0),
    SUBWAY      (1),
    RAIL        (2),
    BUS         (3),
    FERRY       (4),
    CABLE_TRAM  (5),
    AERIAL_LIFT (6),
    FUNICULAR   (7);

    public final int gtfsCode;
    RouteType(int code) { this.gtfsCode = code; }

    /** Fast lookup when you parse CSV ints. */
    private static final RouteType[] BY_CODE = values();
    public static RouteType of(int code) { return BY_CODE[code]; } //test
}
