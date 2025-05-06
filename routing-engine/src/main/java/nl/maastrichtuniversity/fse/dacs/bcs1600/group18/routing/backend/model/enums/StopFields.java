package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.enums;

/**
 * Enum representing the expected columns in stops.txt
 * Matches the dataset structure you uploaded.
 */
public enum StopFields {
    STOP_ID("stop_id"),
    STOP_CODE("stop_code"),
    STOP_NAME("stop_name"),
    STOP_DESC("stop_desc"),
    
    STOP_LAT("stop_lat"),
    STOP_LON("stop_lon"),
    ZONE_ID("zone_id"),
    STOP_URL("stop_url"),
    LOCATION_TYPE("location_type"),
    PARENT_STATION("parent_station"),
    WHEELCHAIR_BOARDING("wheelchair_boarding"),
    PLATFORM_CODE("platform_code"),
    VEHICLE_TYPE("vehicle_type"),
    RADIUS("radius");

    private final String columnName;

    StopFields(String columnName) {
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
