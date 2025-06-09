package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.ConnectionEdge;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.RouteInfo;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Trip;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class TripDao implements Dao<Trip, String> {
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"trips" , Set.of("route_id","service_id","trip_id","trip_headsign"));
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
                        rs.getString("trip_headsign")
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
                        rs.getString("trip_headsign")
                        ));

            }
        } catch (SQLException e) {
            throw new SQLException("Error finding all stops: " + e.getMessage(), e);
        }
        return trips;
    }
    public List<ConnectionEdge> findConnectionsFromStop(String stopId) throws SQLException {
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
            "WHERE from_stop = ? " +
            "ORDER BY dep, duration";
    
        List<ConnectionEdge> result = new ArrayList<>();
    
        try (PreparedStatement ps = DbConnection.getInstance().prepareStatement(sql)) {
            ps.setString(1, stopId);
    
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
                            rs.getString("from_stop_id"),
                            rs.getString("to_stop_id"),
                            rs.getDouble("duration"),
                            routeType,
                            rInfo));
                }
            }
        }
        return result;
    }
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
                        rs.getString("from_stop_id"),
                        rs.getString("to_stop_id"),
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
                        rs.getString("from_stop_id"),
                        rs.getString("to_stop_id"),
                        rs.getDouble("duration"),
                        routeType,
                        rInfo));
            }
        }
    }
    return result;
}

}
