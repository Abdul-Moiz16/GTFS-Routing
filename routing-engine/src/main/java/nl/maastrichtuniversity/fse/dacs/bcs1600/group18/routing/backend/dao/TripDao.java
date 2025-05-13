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

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.ConnectionEdge;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Trip;

public class TripDao implements Dao<Trip, String> {
    protected final DataSource ds;

    public TripDao(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public void bulkLoad(String filePath) throws SQLException {
        String path = filePath.replace("\\", "/");
        Connection connection = ds.getConnection();
        String sql = "LOAD DATA LOCAL INFILE ? " +
                "INTO TABLE trips " +
                "FIELDS TERMINATED BY ',' " +
                "ENCLOSED BY '\"' " +
                "LINES TERMINATED BY '\\n' " +
                "IGNORE 1 ROWS " + // Skip the header row
                "(route_id, service_id, trip_id, trip_headsign, direction_id, shape_id, wheelchair_accessible, bikes_allowed, max_delay);";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, path);
            stmt.execute();
            System.out.println("Successfully loaded trips from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading trips file: " + e.getMessage(), e);
        }

    }

    @Override
    public Trip findById(String id) throws SQLException {
        Connection connection = ds.getConnection();
        String sql = "SELECT * FROM trips WHERE trip_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Trip(
                        rs.getString("route_id"),
                        rs.getString("service_id"),
                        rs.getString("trip_id"),
                        rs.getString("trip_headsign"));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding trip with ID " + id + " : " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Trip> findAll() throws SQLException {
        Connection connection = ds.getConnection();
        List<Trip> trips = new ArrayList<>();
        String sql = "SELECT * FROM trips";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                trips.add(new Trip(
                        rs.getString("route_id"),
                        rs.getString("service_id"),
                        rs.getString("trip_id"),
                        rs.getString("trip_headsign")));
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
        Connection connection = ds.getConnection();

        // This query:
        // 1. Joins consecutive stops in each trip
        // 2. Calculates time difference in minutes
        // 3. Filters out invalid connections (negative duration)
        // 4. Returns only the data needed for graph edges
        String sql = "SELECT " +
                "CAST(s1.stop_id AS SIGNED) AS from_stop_id, " +
                "CAST(s2.stop_id AS SIGNED) AS to_stop_id, " +
                "TIMESTAMPDIFF(MINUTE, " +
                "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
                "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) AS duration " +
                "FROM " +
                "stop_times st1 " +
                "JOIN " +
                "stop_times st2 ON st1.trip_id = st2.trip_id AND st1.stop_sequence + 1 = st2.stop_sequence " +
                "JOIN " +
                "stops s1 ON st1.stop_id = s1.stop_id " +
                "JOIN " +
                "stops s2 ON st2.stop_id = s2.stop_id " +
                "WHERE " +
                "TIMESTAMPDIFF(MINUTE, " +
                "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
                "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) >= 0";

        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                connections.add(new ConnectionEdge(
                        rs.getInt("from_stop_id"),
                        rs.getInt("to_stop_id"),
                        rs.getDouble("duration")));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding connection edges: " + e.getMessage(), e);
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
    Connection connection = null;
    
    try {
        connection = ds.getConnection();
        
        // Simplified non-recursive query for direct connections
        String sql = "SELECT " +
                "CAST(s1.stop_id AS SIGNED) AS from_stop_id, " +
                "CAST(s2.stop_id AS SIGNED) AS to_stop_id, " +
                "TIMESTAMPDIFF(MINUTE, " +
                "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
                "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) AS min_duration " +
                "FROM stop_times st1 " +
                "JOIN stop_times st2 ON st1.trip_id = st2.trip_id " +
                "  AND st1.stop_sequence < st2.stop_sequence " +
                "JOIN stops s1 ON st1.stop_id = s1.stop_id " +
                "JOIN stops s2 ON st2.stop_id = s2.stop_id " +
                "WHERE CAST(s1.stop_id AS SIGNED) IN " + sourceStopsIn +
                " AND CAST(s2.stop_id AS SIGNED) IN " + destStopsIn +
                " AND st1.departure_time >= ? " +
                " AND TIMESTAMPDIFF(MINUTE, " +
                "STR_TO_DATE(st1.departure_time, '%H:%i:%s'), " +
                "STR_TO_DATE(st2.arrival_time, '%H:%i:%s')) >= 0 " +
                "ORDER BY min_duration";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, timeStr);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    connections.add(new ConnectionEdge(
                            rs.getInt("from_stop_id"),
                            rs.getInt("to_stop_id"),
                            rs.getDouble("min_duration"),
                            "TRANSIT"));
                }
            }
        }
    } catch (SQLException e) {
        System.err.println("Error in findConnectionsBetweenAreas: " + e.getMessage());
        e.printStackTrace();
        throw e;
    } finally {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }

    return connections;
}
}
