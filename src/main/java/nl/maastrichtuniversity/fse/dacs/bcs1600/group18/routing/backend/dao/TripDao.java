package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.ConnectionEdge;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.RouteInfo;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Trip;

public class TripDao implements Dao<Trip, String> {
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        String path = filePath.replace("\\", "/");
        Connection connection = DbConnection.getInstance();
        String sql = "LOAD DATA LOCAL INFILE ? " +
                "INTO TABLE trips " +
                "FIELDS TERMINATED BY ',' " +
                "ENCLOSED BY '\"' " +
                "LINES TERMINATED BY '\\n' " +
                "IGNORE 1 ROWS " + // Skip the header row
                "(route_id, service_id, trip_id, trip_headsign, direction_id, shape_id);";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, path);
            stmt.execute();
        } catch (SQLException e) {
            throw new SQLException("Error loading trips file: " + e.getMessage(), e);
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
public List<ConnectionEdge> findConnectionsAtTime(List<Integer> stopIds, LocalTime startTime) throws SQLException {
    List<ConnectionEdge> connections = new ArrayList<>();
    
    // Format time for MySQL (HH:MM:SS)
    String timeStr = String.format("%02d:%02d:%02d",
            startTime.getHour(),
            startTime.getMinute(),
            startTime.getSecond());
            
    // Build WHERE clause for stop filtering
    String stopFilterClause = "";
    if (stopIds != null && !stopIds.isEmpty()) {
        String stopsIn = stopIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",", "(", ")"));
        stopFilterClause = " AND CAST(s1.stop_id AS SIGNED) IN " + stopsIn;
    }
    
    // Query that finds connections with departure times after the given start time
    String sql = "SELECT " +
            "CAST(s1.stop_id AS SIGNED) AS from_stop_id, " +
            "CAST(s2.stop_id AS SIGNED) AS to_stop_id, " +
            "TIMESTAMPDIFF(MINUTE, " +
            "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
            "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) AS duration, " +
            "t.trip_id, t.trip_headsign, t.route_id, " + 
            "r.route_short_name, r.route_long_name, r.route_type, " +
            "a.agency_name AS operator, " +
            "st1.departure_time " +
            "FROM stop_times st1 " +
            "JOIN stop_times st2 ON st1.trip_id = st2.trip_id AND st1.stop_sequence + 1 = st2.stop_sequence " +
            "JOIN stops s1 ON st1.stop_id = s1.stop_id " +
            "JOIN stops s2 ON st2.stop_id = s2.stop_id " +
            "JOIN trips t ON st1.trip_id = t.trip_id " +
            "JOIN routes r ON t.route_id = r.route_id " +
            "LEFT JOIN agency a ON r.agency_id = a.agency_id " +
            "WHERE st1.departure_time >= ? " +
            stopFilterClause +
            " AND TIMESTAMPDIFF(MINUTE, " +
            "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
            "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) >= 0 " +
            "ORDER BY st1.departure_time";

    try (PreparedStatement stmt = DbConnection.getInstance().prepareStatement(sql)) {
        stmt.setString(1, timeStr);
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                // Create route info
                RouteInfo routeInfo = new RouteInfo(
                        rs.getString("operator"),
                        rs.getString("route_short_name"), 
                        rs.getString("route_long_name"),
                        rs.getString("trip_headsign")
                );
                
                // Convert route_type to RouteType enum
                int routeTypeCode = rs.getInt("route_type");
                RouteType routeType = RouteType.TRANSIT; // Default
                try {
                    routeType = RouteType.of(routeTypeCode); 
                } catch (IllegalArgumentException e) {
                    // Keep default if conversion fails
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
        }
    } catch (SQLException e) {
        throw new SQLException("Error finding connections at time " + startTime + ": " + e.getMessage(), e);
    }

    return connections;
}

public List<ConnectionEdge> findConnectionsBetweenAreas(List<Integer> sourceStopIds,
List<Integer> destStopIds,
int maxTransfers,
LocalTime startTime) throws SQLException {

if (sourceStopIds.isEmpty() || destStopIds.isEmpty()) {
    return Collections.emptyList();
}

// Convert stop IDs to SQL IN clause parameters
String sourceStopsIn = sourceStopIds.stream()
        .map(String::valueOf)
        .collect(Collectors.joining(",", "(", ")"));

String destStopsIn = destStopIds.stream()
        .map(String::valueOf)
        .collect(Collectors.joining(",", "(", ")"));

// Format time for MySQL (HH:MM:SS)
String timeStr = String.format("%02d:%02d:%02d",
        startTime.getHour(),
        startTime.getMinute(),
        startTime.getSecond());

List<ConnectionEdge> connections = new ArrayList<>();

try {
    // Enhanced query for direct connections with route info
    String sql = "SELECT " +
            "CAST(s1.stop_id AS SIGNED) AS from_stop_id, " +
            "CAST(s2.stop_id AS SIGNED) AS to_stop_id, " +
            "TIMESTAMPDIFF(MINUTE, " +
            "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
            "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) AS min_duration, " +
            "t.trip_id, t.trip_headsign, t.route_id, " + 
            "r.route_short_name, r.route_long_name, r.route_type, " +
            "a.agency_name AS operator " +
            "FROM stop_times st1 " +
            "JOIN stop_times st2 ON st1.trip_id = st2.trip_id " +
            "  AND st1.stop_sequence < st2.stop_sequence " +
            "JOIN stops s1 ON st1.stop_id = s1.stop_id " +
            "JOIN stops s2 ON st2.stop_id = s2.stop_id " +
            "JOIN trips t ON st1.trip_id = t.trip_id " +
            "JOIN routes r ON t.route_id = r.route_id " +
            "LEFT JOIN agency a ON r.agency_id = a.agency_id " +
            "WHERE CAST(s1.stop_id AS SIGNED) IN " + sourceStopsIn +
            " AND CAST(s2.stop_id AS SIGNED) IN " + destStopsIn +
            " AND st1.departure_time >= ? " +
            " AND TIMESTAMPDIFF(MINUTE, " +
            "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
            "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) >= 0 " +
            "ORDER BY min_duration";

    try (PreparedStatement stmt = DbConnection.getInstance().prepareStatement(sql)) {
        stmt.setString(1, timeStr);
        
        try (ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                // Create route info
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
                
                // Create edge with all info
                connections.add(new ConnectionEdge(
                        rs.getInt("from_stop_id"),
                        rs.getInt("to_stop_id"),
                        rs.getDouble("min_duration"),
                        routeType,
                        routeInfo
                ));
            }
        }
    }
} catch (SQLException e) {
    System.err.println("Error in findConnectionsBetweenAreas: " + e.getMessage());
    e.printStackTrace();
    throw e;
}

return connections;
}
}
