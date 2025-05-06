package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.enums;

/**
 * Enum representing the expected columns in stop_times.txt
 */
public enum StopTimeFields {
    TRIP_ID("trip_id"),
    ARRIVAL_TIME("arrival_time"),
    DEPARTURE_TIME("departure_time"),
    STOP_ID("stop_id"),
    STOP_SEQUENCE("stop_sequence"),
    STOP_HEADSIGN("stop_headsign"),
    PICKUP_TYPE("pickup_type"),
    DROP_OFF_TYPE("drop_off_type"),
    SHAPE_DIST_TRAVELED("shape_dist_traveled"),
    TIMEPOINT("timepoint");

    private final String columnName;

    StopTimeFields(String columnName) {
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
