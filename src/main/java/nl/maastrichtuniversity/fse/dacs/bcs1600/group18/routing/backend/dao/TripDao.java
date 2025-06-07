package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.ConnectionEdge;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.RouteInfo;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Trip;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class TripDao implements Dao<Trip, String> {
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        // String path = filePath.replace("\\", "/");
        // Connection connection = DbConnection.getInstance();
        // String sql = "LOAD DATA LOCAL INFILE ? " +
        //         "INTO TABLE trips " +
        //         "FIELDS TERMINATED BY ',' " +
        //         "ENCLOSED BY '\"' " +
        //         "LINES TERMINATED BY '\\n' " +
        //         "IGNORE 1 ROWS " + // Skip the header row
        //         "(route_id, service_id, trip_id, trip_headsign, direction_id, shape_id);";

        // try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        //     stmt.setString(1, path);
        //     stmt.execute();
        // } catch (SQLException e) {
        //     throw new SQLException("Error loading trips file: " + e.getMessage(), e);
        // }
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"trips" , Set.of("route_id","service_id","trip_id","trip_headsign","direction_id","shape_id"));
        }catch(Exception e){
            e.printStackTrace();
        }

    }

    @Override
    public Trip findById(String id) throws SQLException {
        Connection connection = DbConnection.getInstance();
        String sql = "SELECT * FROM trips WHERE trip_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Trip(
                        rs.getString("route_id"),
                        rs.getString("service_id"),
                        rs.getString("trip_id"),
                        rs.getString("trip_headsign"),
                        rs.getInt("direction_id"),
                        rs.getString("shape_id")
                        );
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding trip with ID " + id + " : " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Trip> findAll() throws SQLException {
        Connection connection = DbConnection.getInstance();
        List<Trip> trips = new ArrayList<>();
        String sql = "SELECT * FROM trips";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                trips.add(new Trip(
                        rs.getString("route_id"),
                        rs.getString("service_id"),
                        rs.getString("trip_id"),
                        rs.getString("trip_headsign"),
                        rs.getInt("direction_id"),
                        rs.getString("shape_id")
                        ));

            }
        } catch (SQLException e) {
            throw new SQLException("Error finding all stops: " + e.getMessage(), e);
        }
        return trips;
    }

    /**
     * Retrieves all connection edges directly from the database.
     * This method performs time calculations in SQL for better performance.
     * 
     * @return List of pre-calculated connection edges ready for graph building
     * @throws SQLException if a database access error occurs
     */
    public List<ConnectionEdge> findAllConnectionEdges() throws SQLException {
    List<ConnectionEdge> connections = new ArrayList<>();
    Connection connection = DbConnection.getInstance();

    // Enhanced query that joins with routes and trips tables
    String sql = "SELECT " +
            "CAST(s1.stop_id AS SIGNED) AS from_stop_id, " +
            "CAST(s2.stop_id AS SIGNED) AS to_stop_id, " +
            "TIMESTAMPDIFF(MINUTE, " +
            "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
            "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) AS duration, " +
            "t.trip_id, t.trip_headsign, t.route_id, " + 
            "r.route_short_name, r.route_long_name, r.route_type, " +
            "a.agency_name AS operator " +
            "FROM stop_times st1 " +
            "JOIN stop_times st2 ON st1.trip_id = st2.trip_id AND st1.stop_sequence + 1 = st2.stop_sequence " +
            "JOIN stops s1 ON st1.stop_id = s1.stop_id " +
            "JOIN stops s2 ON st2.stop_id = s2.stop_id " +
            "JOIN trips t ON st1.trip_id = t.trip_id " +
            "JOIN routes r ON t.route_id = r.route_id " +
            "LEFT JOIN agency a ON r.agency_id = a.agency_id " +
            "WHERE TIMESTAMPDIFF(MINUTE, " +
            "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
            "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) >= 0";

    try (Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {

        while (rs.next()) {
            // Create and set route info
            RouteInfo routeInfo = new RouteInfo(
                    rs.getString("operator"),
                    rs.getString("route_short_name"), 
                    rs.getString("route_long_name"),
                    rs.getString("trip_headsign")
            );
            
            // Convert route_type to RouteType enum
            int routeTypeCode = rs.getInt("route_type");
            RouteType routeType;
            try {
                routeType = RouteType.of(routeTypeCode); 
            } catch (IllegalArgumentException e) {
                routeType = RouteType.TRANSIT; // Default if not found
            }
            
            // Create the complete edge with all info
            connections.add(new ConnectionEdge(
                    rs.getInt("from_stop_id"),
                    rs.getInt("to_stop_id"),
                    rs.getDouble("duration"),
                    routeType,
                    routeInfo
            ));
        }
    } catch (SQLException e) {
        throw new SQLException("Error finding connection edges: " + e.getMessage(), e);
    }

    return connections;
}
/**
 * Finds all transit connections available from a given start time.
 * 
 * @param stopIds List of stop IDs to consider, or empty list for all stops
 * @param startTime The starting time for the connections
 * @return List of connection edges available after the given time
 * @throws SQLException if a database access error occurs
 */
// public List<ConnectionEdge> findConnectionsAtTime(List<Integer> stopIds, LocalTime startTime) throws SQLException {
//     List<ConnectionEdge> connections = new ArrayList<>();
    
//     // Format time for MySQL (HH:MM:SS)
//     String timeStr = String.format("%02d:%02d:%02d",
//             startTime.getHour(),
//             startTime.getMinute(),
//             startTime.getSecond());
            
//     StringBuilder sql = new StringBuilder(
//             "SELECT " +
//             "CAST(s1.stop_id AS SIGNED) AS from_stop_id, " +
//             "CAST(s2.stop_id AS SIGNED) AS to_stop_id, " +
//             "TIMESTAMPDIFF(MINUTE, " +
//             "st1.departure_time, " + // Remove STR_TO_DATE function calls that can interfere with partition optimization
//             "st2.arrival_time) AS duration, " +
//             "t.trip_id, t.trip_headsign, t.route_id, " + 
//             "r.route_short_name, r.route_long_name, r.route_type, " +
//             "a.agency_name AS operator, " +
//             "st1.departure_time " +
//             "FROM stop_times st1 " +
//             "STRAIGHT_JOIN stop_times st2 ON st1.trip_id = st2.trip_id AND st1.stop_sequence + 1 = st2.stop_sequence " +
//             "INNER JOIN stops s1 ON st1.stop_id = s1.stop_id " +
//             "INNER JOIN stops s2 ON st2.stop_id = s2.stop_id " +
//             "INNER JOIN trips t ON st1.trip_id = t.trip_id " +
//             "INNER JOIN routes r ON t.route_id = r.route_id " +
//             "LEFT JOIN agency a ON r.agency_id = a.agency_id " +
//             "WHERE st1.departure_time >= ? ");
    
//     if (stopIds != null && !stopIds.isEmpty()) {
//         sql.append("AND CAST(s1.stop_id AS SIGNED) IN (");
//         for (int i = 0; i < stopIds.size(); i++) {
//             if (i > 0) sql.append(",");
//             sql.append("?");
//         }
//         sql.append(") ");
//     }
    
//     sql.append("AND TIMESTAMPDIFF(MINUTE, st1.departure_time, st2.arrival_time) >= 0 " +
//             "ORDER BY st1.departure_time " +
//             "LIMIT 5000"); // Prevent runaway result sets

//     try (PreparedStatement stmt = DbConnection.getInstance().prepareStatement(sql.toString())) {
//         int paramIndex = 1;
//         stmt.setString(paramIndex++, timeStr);
        
//         if (stopIds != null && !stopIds.isEmpty()) {
//             for (Integer stopId : stopIds) {
//                 stmt.setInt(paramIndex++, stopId);
//             }
//         }
        
//         try (ResultSet rs = stmt.executeQuery()) {
//             // Rest of your code remains the same
//             while (rs.next()) {
//                 // Create route info
//                 RouteInfo routeInfo = new RouteInfo(
//                         rs.getString("operator"),
//                         rs.getString("route_short_name"), 
//                         rs.getString("route_long_name"),
//                         rs.getString("trip_headsign")
//                 );
                
//                 int routeTypeCode = rs.getInt("route_type");
//                 RouteType routeType = RouteType.TRANSIT;
//                 try {
//                     routeType = RouteType.of(routeTypeCode); 
//                 } catch (IllegalArgumentException e) {
//                     // Keep default
//                 }
                
//                 connections.add(new ConnectionEdge(
//                         rs.getInt("from_stop_id"),
//                         rs.getInt("to_stop_id"),
//                         rs.getDouble("duration"),
//                         routeType,
//                         routeInfo
//                 ));
//             }
//         }
//     }

//     return connections;
// }
public List<ConnectionEdge> findConnectionsBetweenAreas(
        List<Integer> sourceStopIds,
        List<Integer> destStopIds,
        int maxTransfers,            // still here, but ignored (0-transfer)
        LocalTime startTime) throws SQLException {

    if (sourceStopIds.isEmpty() || destStopIds.isEmpty()) return List.of();

    /* 2.1  Build the two IN-lists as placeholders (?,?,?) so we stay safe */
    String srcPh = sourceStopIds.stream().map(id -> "?")
                                .collect(Collectors.joining(","));
    String dstPh = destStopIds.stream().map(id -> "?")
                                .collect(Collectors.joining(","));

    /* 2.2  The query now targets v_leg – only 15 lines, no joins */
    String sql =
        "SELECT " +
        "  from_stop  AS from_stop_id, " +
        "  to_stop    AS to_stop_id, " +
        "  TIMESTAMPDIFF(MINUTE, dep, arr) AS duration, " +
        "  trip_headsign, " +
        "  route_short_name, " +
        "  route_long_name, " +
        "  route_type, " +
        "  operator " +
        "FROM v_leg " +
        "WHERE from_stop IN (" + srcPh + ") " +
        "  AND to_stop   IN (" + dstPh + ") " +
        "  AND dep >= ? " +
        "  AND dep <  DATE_ADD(?, INTERVAL 2 HOUR) " +   /* two-hour window */
        "ORDER BY dep, duration ";

    List<ConnectionEdge> result = new ArrayList<>();

    try (PreparedStatement ps = DbConnection.getInstance().prepareStatement(sql)) {

        int idx = 1;
        for (int id : sourceStopIds) ps.setInt(idx++, id);
        for (int id : destStopIds)   ps.setInt(idx++, id);

        /* one time literal twice – avoids DATE_ADD’s ‘cannot be prepared’ quirk */
        String timeStr = startTime.toString();            // "HH:mm:ss"
        ps.setString(idx++, timeStr);
        ps.setString(idx++, timeStr);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RouteType routeType;
                try {
                    routeType = RouteType.of(rs.getInt("route_type"));
                } catch (IllegalArgumentException _ignored) {
                    routeType = RouteType.TRANSIT;
                }

                RouteInfo rInfo = new RouteInfo(
                        rs.getString("operator"),
                        rs.getString("route_short_name"),
                        rs.getString("route_long_name"),
                        rs.getString("trip_headsign"));

                result.add(new ConnectionEdge(
                        rs.getInt("from_stop_id"),
                        rs.getInt("to_stop_id"),
                        rs.getDouble("duration"),
                        routeType,
                        rInfo));
            }
        }
    }
    return result;
}
/**
 * Finds all transit connections starting from the specified stops after a given time.
 * This allows for multi-leg journeys with transfers.
 */
public List<ConnectionEdge> findConnectionsFromStops(
        List<String> sourceStopIds,
        LocalTime startTime) throws SQLException {

    if (sourceStopIds.isEmpty()) return List.of();

    // Create placeholders for the IN clause
    String srcPh = sourceStopIds.stream().map(id -> "?")
                                .collect(Collectors.joining(","));

    // Query for all connections starting from our source stops
    String sql =
    "SELECT " +
    "  from_stop  AS from_stop_id, " +
    "  to_stop    AS to_stop_id, " +
    "  TIMESTAMPDIFF(MINUTE, " +
    "    CONCAT(CURDATE(), ' ', dep), " +  // Add current date to dep time
    "    CONCAT(CURDATE(), ' ', arr)" +    // Add current date to arr time
    "  ) AS duration, " +
    "  trip_headsign, " +
    "  route_short_name, " +
    "  route_long_name, " +
    "  route_type, " +
    "  operator " +
    "FROM v_leg " +
    "WHERE from_stop IN (" + srcPh + ") " +
    "  AND dep >= ? " +
    "  AND dep < ? " +
    "ORDER BY dep, duration ";

    List<ConnectionEdge> result = new ArrayList<>();

    try (PreparedStatement ps = DbConnection.getInstance().prepareStatement(sql)) {
        int idx = 1;
        for (String id : sourceStopIds) ps.setString(idx++, id);
        
        String timeStr = startTime.toString();
        String timeStrPlus2Hours = startTime.plusHours(3).toString();
        ps.setString(idx++, timeStr);
        ps.setString(idx++, timeStrPlus2Hours);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RouteType routeType;
                try {
                    routeType = RouteType.of(rs.getInt("route_type"));
                } catch (IllegalArgumentException _ignored) {
                    routeType = RouteType.TRANSIT;
                }

                RouteInfo rInfo = new RouteInfo(
                        rs.getString("operator"),
                        rs.getString("route_short_name"),
                        rs.getString("route_long_name"),
                        rs.getString("trip_headsign"));

                result.add(new ConnectionEdge(
                        Integer.parseInt(rs.getString("from_stop_id")),
                        Integer.parseInt(rs.getString("to_stop_id")),
                        rs.getDouble("duration"),
                        routeType,
                        rInfo));
            }
        }
    }
    return result;
}
}
