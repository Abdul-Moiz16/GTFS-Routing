package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.utils;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import io.github.cdimascio.dotenv.Dotenv;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Agency;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Calendar;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.CalendarDate;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Emission;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.FareAttribute;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.FareRule;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.FeedInfo;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Route;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.ShapePoint;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.StopTime;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Transfer;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Translation;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Trip;

// DB connection setup
public class DBInitializer {
    Dotenv dotenv=Dotenv.configure().filename("config.env").load();
    
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/routing_engine";
    private static final String USER     = "routingengine";
    private static final String PASSWORD = "Secur3passWord";

    public static void main(String[] args) {
        try{
            DBInitializer db=new DBInitializer();
            db.connect();    
            db.initializeDatabase(null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        }catch (SQLException ex) {
            System.out.println(ex.getMessage());
        };

    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
    }

    /** Call once, e.g. in Application.start() **/
    public static void initializeDatabase(
        List<Agency>           agencies,
        List<Calendar>         calendars,
        List<CalendarDate>     calendarDates,
        List<FareAttribute>    fareAttrs,
        List<FareRule>         fareRules,
        List<FeedInfo>         feedInfos,
        List<Route>            routes,
        List<ShapePoint>       shapes,
        List<Stop>             stops,
        List<StopTime>         stopTimes,
        List<Transfer>         transfers,
        List<Translation>      translations,
        List<Trip>             trips,
        List<Emission>         emissions
    ) {
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            createTables(conn);

            insertAgencies(conn, agencies);
            insertCalendars(conn, calendars);
            insertCalendarDates(conn, calendarDates);
            insertFareAttributes(conn, fareAttrs);
            insertFareRules(conn, fareRules);
            insertFeedInfo(conn, feedInfos);
            insertRoutes(conn, routes);
            insertShapes(conn, shapes);
            insertStops(conn, stops);
            insertStopTimes(conn, stopTimes);
            insertTransfers(conn, transfers);
            insertTranslations(conn, translations);
            insertTrips(conn, trips);
            insertEmissions(conn, emissions);

            conn.commit();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private static void createTables(Connection c) throws SQLException {
        try (Statement s = c.createStatement()) {
            // agency
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS agency (" +
                  "agency_id        VARCHAR(50) PRIMARY KEY," +
                  "agency_name      VARCHAR(255)," +
                  "agency_url       VARCHAR(255)," +
                  "agency_timezone  VARCHAR(50)," +
                  "agency_lang      VARCHAR(10)," +
                  "agency_phone     VARCHAR(50)," +
                  "agency_fare_url  VARCHAR(255)" +
                ")"
            );

            // calendar
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS calendar (" +
                  "service_id  VARCHAR(50) PRIMARY KEY," +
                  "monday      TINYINT," +
                  "tuesday     TINYINT," +
                  "wednesday   TINYINT," +
                  "thursday    TINYINT," +
                  "friday      TINYINT," +
                  "saturday    TINYINT," +
                  "sunday      TINYINT," +
                  "start_date  DATE," +
                  "end_date    DATE" +
                ")"
            );

            // calendar_dates
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS calendar_dates (" +
                  "service_id      VARCHAR(50)," +
                  "date            DATE," +
                  "exception_type  INT," +
                  "PRIMARY KEY (service_id, date)," +
                  "FOREIGN KEY (service_id) REFERENCES calendar(service_id)" +
                ")"
            );

            // fare_attributes
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fare_attributes (" +
                  "fare_id           VARCHAR(50) PRIMARY KEY," +
                  "price             DECIMAL(10,2)," +
                  "currency_type     CHAR(3)," +
                  "payment_method    TINYINT," +
                  "transfers         INT," +
                  "transfer_duration INT" +
                ")"
            );

            // fare_rules
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS fare_rules (" +
                  "fare_id        VARCHAR(50)," +
                  "route_id       VARCHAR(50)," +
                  "origin_id      VARCHAR(50)," +
                  "destination_id VARCHAR(50)," +
                  "contains_id    VARCHAR(50)," +
                  "FOREIGN KEY (fare_id)        REFERENCES fare_attributes(fare_id)," +
                  "FOREIGN KEY (route_id)       REFERENCES routes(route_id)" +
                ")"
            );

            // feed_info
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS feed_info (" +
                  "feed_publisher_name VARCHAR(255)," +
                  "feed_publisher_url  VARCHAR(255)," +
                  "feed_lang           CHAR(3)," +
                  "feed_start_date     DATE," +
                  "feed_end_date       DATE," +
                  "feed_version        VARCHAR(50)" +
                ")"
            );

            // routes
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS routes (" +
                  "route_id        VARCHAR(50) PRIMARY KEY," +
                  "agency_id       VARCHAR(50)," +
                  "route_short_name VARCHAR(50)," +
                  "route_long_name  VARCHAR(255)," +
                  "route_desc       TEXT," +
                  "route_type       INT," +
                  "route_url        VARCHAR(255)," +
                  "FOREIGN KEY (agency_id) REFERENCES agency(agency_id)" +
                ")"
            );

            // shapes
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS shapes (" +
                  "shape_id           VARCHAR(50)," +
                  "shape_pt_lat       DOUBLE," +
                  "shape_pt_lon       DOUBLE," +
                  "shape_pt_sequence  INT," +
                  "shape_dist_traveled DOUBLE," +
                  "PRIMARY KEY (shape_id, shape_pt_sequence)" +
                ")"
            );

            // stops
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS stops (" +
                  "stop_id              VARCHAR(50) PRIMARY KEY," +
                  "stop_code            VARCHAR(50)," +
                  "stop_name            VARCHAR(255)," +
                  "stop_desc            TEXT," +
                  "stop_lat             DOUBLE," +
                  "stop_lon             DOUBLE," +
                  "zone_id              VARCHAR(50)," +
                  "stop_url             VARCHAR(255)," +
                  "location_type        TINYINT," +
                  "parent_station       VARCHAR(50)," +
                  "wheelchair_boarding  TINYINT," +
                  "platform_code        VARCHAR(50)," +
                  "veichle_type         TINYINT," +
                  "radius              INT," +
                  "FOREIGN KEY (parent_station) REFERENCES stops(stop_id)" +
                ")"
            );

            // stop_times
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS stop_times (" +
                  "trip_id        VARCHAR(50)," +
                  "arrival_time   TIME," +
                  "departure_time TIME," +
                  "stop_id        VARCHAR(50)," +
                  "stop_sequence  INT," +
                  "stop_headsign  VARCHAR(255)," +
                  "pickup_type    TINYINT," +
                  "drop_off_type  TINYINT," +
                  "shape_dist_traveled DOUBLE," +
                  "timepoint     TINYINT," +
                  "PRIMARY KEY (trip_id, stop_sequence)," +
                  "FOREIGN KEY (trip_id) REFERENCES trips(trip_id)," +
                  "FOREIGN KEY (stop_id) REFERENCES stops(stop_id)" +
                ")"
            );

            // transfers
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS transfers (" +
                  "from_stop_id      VARCHAR(50)," +
                  "to_stop_id        VARCHAR(50)," +
                  "transfer_type     TINYINT," +
                  "min_transfer_time INT," +
                  "FOREIGN KEY (from_stop_id) REFERENCES stops(stop_id)," +
                  "FOREIGN KEY (to_stop_id)   REFERENCES stops(stop_id)" +
                ")"
            );

            // translations
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS translations (" +
                  "table_name      VARCHAR(50)," +
                  "field_name      VARCHAR(50)," +
                  "language        CHAR(6)," +
                  "translation     TEXT," +
                  "record_id       VARCHAR(50)," +
                  "record_sub_id   VARCHAR(50)," +
                  "PRIMARY KEY (table_name, field_name, language, record_id, record_sub_id)" +
                ")"
            );

            // trips
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS trips (" +
                  "trip_id               VARCHAR(50) PRIMARY KEY," +
                  "route_id              VARCHAR(50)," +
                  "service_id            VARCHAR(50)," +
                  "trip_headsign         VARCHAR(255)," +
                  "direction_id          TINYINT," +
                  "shape_id              VARCHAR(50)," +
                  "wheelchair_accessible TINYINT," +
                  "bikes_allowed         TINYINT," +
                  "max_delay         TINYINT," +
                  "FOREIGN KEY (route_id)   REFERENCES routes(route_id)," +
                  "FOREIGN KEY (service_id) REFERENCES calendar(service_id)," +
                  "FOREIGN KEY (shape_id)   REFERENCES shapes(shape_id)" +
                ")"
            );

            // emissions (adjust columns to match your Emission class)
            s.executeUpdate(
                "CREATE TABLE IF NOT EXISTS emissions (" +
                  "route_id   VARCHAR(50)," +
                  "agency_id       VARCHAR(50)," +
                  "route_short_name     VARCHAR(100)," +
                  "type     VARCHAR(50)," +
                  "avg_co2_per_vehicle_per_km        DOUBLE," +
                  "avg_passenger_count   DOUBLE," +
                  "FOREIGN KEY (route_id) REFERENCES routes(route_id)" +
                  "FOREIGN KEY (agency_id) REFERENCES agency(agency_id)" +
                ")"
            );
        }
    }

    private static void insertAgencies(Connection c, List<Agency> L) throws SQLException {
        String sql = "INSERT INTO agency VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Agency o : L) {
                p.setString (1, o.getAgencyId());
                p.setString (2, o.getName());
                p.setString (3, o.getUrl());
                p.setString (4, o.getTimezone());
                p.setString (5, o.getAgencyLang());
                p.setString (6, o.getAgencyPhone());
                p.setString (7, o.getAgencyFareUrl());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertCalendars(Connection c, List<Calendar> L) throws SQLException {
        String sql = "INSERT INTO calendar VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Calendar o : L) {
                p.setString(1, o.getServiceId());
                p.setBoolean(2, o.isMonday());
                p.setBoolean(3, o.isTuesday());
                p.setBoolean(4, o.isWednesday());
                p.setBoolean(5, o.isThursday());
                p.setBoolean(6, o.isFriday());
                p.setBoolean(7, o.isSaturday());
                p.setBoolean(8, o.isSunday());
                p.setDate(9, o.getStartDate());
                p.setDate(10, o.getEndDate());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertCalendarDates(Connection c, List<CalendarDate> L) throws SQLException {
        String sql = "INSERT INTO calendar_dates VALUES (?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (CalendarDate o : L) {
                p.setString(1, o.getServiceId());
                p.setDate  (2, o.getDate());
                p.setInt   (3, o.getExceptionType());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertFareAttributes(Connection c, List<FareAttribute> L) throws SQLException {
        String sql = "INSERT INTO fare_attributes VALUES (?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (FareAttribute o : L) {
                p.setString(1, o.getFareId());
                p.setDouble(2, o.getPrice());
                p.setString(3, o.getCurrencyType());
                p.setInt   (4, o.getPaymentMethod());
                p.setInt   (5, o.getTransfers());
                p.setInt   (6, o.getTransferDuration());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertFareRules(Connection c, List<FareRule> L) throws SQLException {
        String sql = "INSERT INTO fare_rules VALUES (?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (FareRule o : L) {
                p.setString(1, o.getFareId());
                p.setString(2, o.getRouteId());
                p.setString(3, o.getOriginId());
                p.setString(4, o.getDestinationId());
                p.setString(5, o.getContainsId());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertFeedInfo(Connection c, List<FeedInfo> L) throws SQLException {
        String sql = "INSERT INTO feed_info VALUES (?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (FeedInfo o : L) {
                p.setString(1, o.getPublisherName());
                p.setString(2, o.getPublisherUrl());
                p.setString(3, o.getLanguage());
                p.setDate  (4, o.getStartDate());
                p.setDate  (5, o.getEndDate());
                p.setString(6, o.getVersion());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertRoutes(Connection c, List<Route> L) throws SQLException {
        String sql = "INSERT INTO routes VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Route o : L) {
                p.setString (1, o.getRouteId());
                p.setString (2, o.getAgencyId());
                p.setString (3, o.getRouteShortName());
                p.setString (4, o.getRouteLongName());
                p.setString (5, o.getRouteDesc());
                p.setInt    (6, o.getRouteType());
                p.setString (7, o.getRouteUrl());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertShapes(Connection c, List<ShapePoint> L) throws SQLException {
        String sql = "INSERT INTO shapes VALUES (?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (ShapePoint o : L) {
                p.setString (1, o.getShapeId());
                p.setDouble (2, o.getLatitude());
                p.setDouble (3, o.getLongitude());
                p.setInt    (4, o.getSequence());
                p.setDouble (5, o.getDistanceTraveled());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertStops(Connection c, List<Stop> L) throws SQLException {
        String sql = "INSERT INTO stops VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Stop o : L) {
                p.setString (1, o.getStopId());
                p.setString (2, o.getStopCode());
                p.setString (3, o.getStopName());
                p.setString (4, o.getStopDesc());
                p.setDouble (5, o.getStopLat());
                p.setDouble (6, o.getStopLon());
                p.setString (7, o.getZoneId());
                p.setString (8, o.getStopUrl());
                p.setInt    (9, o.getLocationType());
                p.setString (10, o.getParentStation());
                p.setInt    (11, o.getWheelchairBoarding());
                p.setInt    (12, o.getPlatformCode());
                p.setInt    (13, o.getWheelchairBoarding());
                p.setInt    (14, o.getWheelchairBoarding());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertStopTimes(Connection c, List<StopTime> L) throws SQLException {
        String sql = "INSERT INTO stop_times VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (StopTime o : L) {
                p.setString(1, o.getTripId());
                p.setTime  (2, o.getArrivalTime());
                p.setTime  (3, o.getDepartureTime());
                p.setString(4, o.getStopId());
                p.setInt   (5, o.getStopSequence());
                p.setString(6, o.getStopHeadsign());
                p.setInt   (7, o.getPickupType());
                p.setInt   (8, o.getDropOffType());
                p.setDouble(9, o.getShapeDistTraveled());
                p.setDouble(10, o.getTimepoint());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertTransfers(Connection c, List<Transfer> L) throws SQLException {
        String sql = "INSERT INTO transfers VALUES (?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Transfer o : L) {
                p.setString(1, o.getFromStopId());
                p.setString(2, o.getToStopId());
                p.setInt   (3, o.getTransferType());
                p.setInt   (4, o.getMinTransferTime());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertTranslations(Connection c, List<Translation> L) throws SQLException {
        String sql = "INSERT INTO translations VALUES (?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Translation o : L) {
                p.setString(1, o.getTableName());
                p.setString(2, o.getFieldName());
                p.setString(3, o.getLanguage());
                p.setString(4, o.getTranslation());
                p.setString(5, o.getRecordId());
                p.setString(6, o.getRecordSubId());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertTrips(Connection c, List<Trip> L) throws SQLException {
        String sql = "INSERT INTO trips VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Trip o : L) {
                p.setString (1, o.getTripId());
                p.setString (2, o.getRouteId());
                p.setString (3, o.getServiceId());
                p.setString (4, o.getTripHeadsign());
                p.setInt    (5, o.getDirectionId());
                p.setString (6, o.getShapeId());
                p.setInt    (7, o.getWheelchairAccessible());
                p.setInt    (8, o.getBikesAllowed());
                p.setInt    (9, o.getMaxDelay());
                p.addBatch();
            }
            p.executeBatch();
        }
    }

    private static void insertEmissions(Connection c, List<Emission> L) throws SQLException {
        String sql = "INSERT INTO emissions VALUES (?,?,?,?,?,?)";
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (Emission o : L) {
                p.setString (1, o.getRouteId());
                p.setString (2, o.getAgencyId());
                p.setString (3, o.getRouteShortName());
                p.setString (4, o.getType());
                p.setDouble (5, o.getAvgCO2PerVehiclePerKm());
                p.setDouble (6, o.getAvgPassengerCount());
                p.addBatch();
            }
            p.executeBatch();
        }
    }
}
