package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * GTFS route_type enumeration: core (0-7, 11-12) plus the
 * full Hierarchical Vehicle Type (HVT) extension (100-1702).
 */
public enum RouteType {
    TRANSIT(-2),
    WALK(-1),
    // --- Core GTFS -----------------------------------------------------------
    TRAM(0),
    SUBWAY(1),
    RAIL(2),
    BUS(3),
    FERRY(4),
    CABLE_TRAM(5),
    AERIAL_LIFT(6),
    FUNICULAR(7),
    TROLLEYBUS(11),
    MONORAIL(12),

    // --- Extended / HVT ------------------------------------------------------
    /* 100-117 : railway family */
    RAILWAY_SERVICE(100),
    HIGH_SPEED_RAIL_SERVICE(101),
    LONG_DISTANCE_TRAINS(102),
    INTER_REGIONAL_RAIL_SERVICE(103),
    CAR_TRANSPORT_RAIL_SERVICE(104),
    SLEEPER_RAIL_SERVICE(105),
    REGIONAL_RAIL_SERVICE(106),
    TOURIST_RAILWAY_SERVICE(107),
    RAIL_SHUTTLE_WITHIN_COMPLEX(108),
    SUBURBAN_RAILWAY(109),
    REPLACEMENT_RAIL_SERVICE(110),
    SPECIAL_RAIL_SERVICE(111),
    LORRY_TRANSPORT_RAIL_SERVICE(112),
    ALL_RAIL_SERVICES(113),
    CROSS_COUNTRY_RAIL_SERVICE(114),
    VEHICLE_TRANSPORT_RAIL_SERVICE(115),
    RACK_AND_PINION_RAILWAY(116),
    ADDITIONAL_RAIL_SERVICE(117),

    /* 200-209 : coach family */
    COACH_SERVICE(200),
    INTERNATIONAL_COACH_SERVICE(201),
    NATIONAL_COACH_SERVICE(202),
    SHUTTLE_COACH_SERVICE(203),
    REGIONAL_COACH_SERVICE(204),
    SPECIAL_COACH_SERVICE(205),
    SIGHTSEEING_COACH_SERVICE(206),
    TOURIST_COACH_SERVICE(207),
    COMMUTER_COACH_SERVICE(208),
    ALL_COACH_SERVICES(209),

    /* 400-405 : urban rail / metro */
    URBAN_RAILWAY_SERVICE(400),
    METRO_SERVICE(401),
    UNDERGROUND_SERVICE(402),
    URBAN_RAILWAY_SERVICE_VARIANT(403),
    ALL_URBAN_RAILWAY_SERVICES(404),
    MONORAIL_HVT(405),

    /* 700-716 : bus family */
    BUS_SERVICE(700),
    REGIONAL_BUS_SERVICE(701),
    EXPRESS_BUS_SERVICE(702),
    STOPPING_BUS_SERVICE(703),
    LOCAL_BUS_SERVICE(704),
    NIGHT_BUS_SERVICE(705),
    POST_BUS_SERVICE(706),
    SPECIAL_NEEDS_BUS(707),
    MOBILITY_BUS_SERVICE(708),
    MOBILITY_BUS_FOR_REGISTERED_DISABLED(709),
    SIGHTSEEING_BUS(710),
    SHUTTLE_BUS(711),
    SCHOOL_BUS(712),
    SCHOOL_AND_PUBLIC_SERVICE_BUS(713),
    RAIL_REPLACEMENT_BUS_SERVICE(714),
    DEMAND_AND_RESPONSE_BUS_SERVICE(715),
    ALL_BUS_SERVICES(716),

    /* 800 : trolleybus (generic) */
    TROLLEYBUS_SERVICE(800),

    /* 900-906 : tram family */
    TRAM_SERVICE(900),
    CITY_TRAM_SERVICE(901),
    LOCAL_TRAM_SERVICE(902),
    REGIONAL_TRAM_SERVICE(903),
    SIGHTSEEING_TRAM_SERVICE(904),
    SHUTTLE_TRAM_SERVICE(905),
    ALL_TRAM_SERVICES(906),

    /* 1000 : water transport (generic) */
    WATER_TRANSPORT_SERVICE(1000),

    /* 1100 : air transport (generic) */
    AIR_SERVICE(1100),

    /* 1200 : ferry (generic) */
    FERRY_SERVICE_HVT(1200),

    /* 1300-1307 : aerial-lift family */
    AERIAL_LIFT_SERVICE(1300),
    TELECABIN_SERVICE(1301),
    CABLE_CAR_SERVICE(1302),
    ELEVATOR_SERVICE(1303),
    CHAIR_LIFT_SERVICE(1304),
    DRAG_LIFT_SERVICE(1305),
    SMALL_TELECABIN_SERVICE(1306),
    ALL_TELECABIN_SERVICES(1307),

    /* 1400 : funicular (generic) */
    FUNICULAR_SERVICE_HVT(1400),

    /* 1500-1507 : taxi / hire family */
    TAXI_SERVICE(1500),
    COMMUNAL_TAXI_SERVICE(1501),
    WATER_TAXI_SERVICE(1502),
    RAIL_TAXI_SERVICE(1503),
    BIKE_TAXI_SERVICE(1504),
    LICENSED_TAXI_SERVICE(1505),
    PRIVATE_HIRE_SERVICE_VEHICLE(1506),
    ALL_TAXI_SERVICES(1507),

    /* 1700-1702 : miscellaneous / heritage */
    MISCELLANEOUS_SERVICE(1700),
    HORSE_DRAWN_CARRIAGE(1702);

    // ------------------------------------------------------------------------

    /** The integer value as it appears in routes.txt → route_type */
    public final int gtfsCode;

    RouteType(int code) { this.gtfsCode = code; }

    /**
     * Converts an extended/HVT route type to its core GTFS equivalent.
     * Returns the same route type if it's already a core type or has no core equivalent.
     */
    public RouteType toCoreType() {
        // Core types remain unchanged
        if (gtfsCode <= 12) {
            return this;
        }
        
        // Map extended/HVT types to core types
        if (gtfsCode >= 100 && gtfsCode <= 117) {
            return RAIL; // Railway family
        } else if (gtfsCode >= 200 && gtfsCode <= 209) {
            return BUS; // Coach family
        } else if (gtfsCode >= 400 && gtfsCode <= 405) {
            return gtfsCode == 405 ? MONORAIL : SUBWAY; // Urban rail/metro
        } else if (gtfsCode >= 700 && gtfsCode <= 716) {
            return BUS; // Bus family
        } else if (gtfsCode == 800) {
            return TROLLEYBUS; // Trolleybus
        } else if (gtfsCode >= 900 && gtfsCode <= 906) {
            return TRAM; // Tram family
        } else if (gtfsCode == 1200) {
            return FERRY; // Ferry
        } else if (gtfsCode >= 1300 && gtfsCode <= 1307) {
            return AERIAL_LIFT; // Aerial lift family
        } else if (gtfsCode == 1400) {
            return FUNICULAR; // Funicular
        }
        
        // No core equivalent
        return this;
    }

    /** Fast lookup for sparse integer keys. */
    private static final Map<Integer, RouteType> BY_CODE = new HashMap<>();
    static {
        for (RouteType rt : values()) {
            RouteType clash = BY_CODE.put(rt.gtfsCode, rt);
            if (clash != null) {
                throw new IllegalStateException(
                    "Duplicate GTFS route_type code: "
                    + rt.gtfsCode + " (" + clash + " vs. " + rt + ')');
            }
        }
    }

    /**
     * Returns the enum constant for the given GTFS code.
     *
     * @throws IllegalArgumentException if the code is unknown.
     */
    public static RouteType of(int code) {
        RouteType rt = BY_CODE.get(code);
        if (rt == null) {
            throw new IllegalArgumentException(
                "Unknown GTFS route_type code: " + code);
        }
        return rt;
    }
}
