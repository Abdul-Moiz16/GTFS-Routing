package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.enums;

/**
 * Enum representing the expected columns in routes.txt
 */
public enum RouteFields {
    ROUTE_ID("route_id"),
    AGENCY_ID("agency_id"),
    ROUTE_SHORT_NAME("route_short_name"),
    ROUTE_LONG_NAME("route_long_name"),
    ROUTE_DESC("route_desc"),
    ROUTE_TYPE("route_type"),
    ROUTE_URL("route_url");

    private final String columnName;

    RouteFields(String columnName) {
        this.columnName = columnName;
    }

    public String getColumnName() {
        return columnName;
    }

    @Override
    public String toString() {
        return columnName;
    }
}
