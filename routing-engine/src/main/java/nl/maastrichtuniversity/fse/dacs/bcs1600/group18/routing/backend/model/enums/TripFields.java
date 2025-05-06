package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.enums;

/**
 * Enum representing the expected columns in trips.txt
 * Based on the dataset you provided.
 */
public enum TripFields {
    ROUTE_ID("route_id"),
    SERVICE_ID("service_id"),
    TRIP_ID("trip_id"),
    TRIP_HEADSIGN("trip_headsign"),
    DIRECTION_ID("direction_id"),
    SHAPE_ID("shape_id"),
    WHEELCHAIR_ACCESSIBLE("wheelchair_accessible"),
    BIKES_ALLOWED("bikes_allowed"),
    MAX_DELAY("max_delay");

    private final String columnName;

    TripFields(String columnName) {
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
