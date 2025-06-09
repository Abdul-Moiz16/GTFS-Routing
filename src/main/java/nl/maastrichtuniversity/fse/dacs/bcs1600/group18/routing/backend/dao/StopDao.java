package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class StopDao implements Dao<Stop, String> {

    @Override
    public void bulkLoad(String filePath) throws SQLException {
        // Connection connection = DbConnection.getInstance();

        // String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
        //              "INTO TABLE stops " +
        //              "FIELDS TERMINATED BY ',' " +
        //              "ENCLOSED BY '\"' " +
        //              "LINES TERMINATED BY '\\n' " +
        //              "IGNORE 1 ROWS " + // Skip the header row
        //              "(stop_id, stop_name, stop_lat, stop_lon);";

        // try (Statement stmt = connection.createStatement()) {
        //     stmt.execute(sql);
        // } catch (SQLException e) {
        //     throw new SQLException("Error loading stops file: " + e.getMessage(), e);
        // }
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"stops" , Set.of("stop_id","stop_name","stop_lat","stop_lon"));
        }catch(Exception e){
            e.printStackTrace();
        }
        

    }

    @Override
    public Stop findById(String id) throws SQLException {
        Connection connection = DbConnection.getInstance();
                String sql = "SELECT * FROM stops WHERE stop_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Stop(
                    rs.getString("stop_id"),
                    rs.getString("stop_name"),
                    rs.getDouble("stop_lat"),
                    rs.getDouble("stop_lon"),
                    rs.getInt("vehicle_type")
                );
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding stop with ID "+id+" : " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<Stop> findAll() throws SQLException {
        Connection connection = DbConnection.getInstance();
        List<Stop> stops = new ArrayList<>();
        String sql = "SELECT * FROM stops";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                stops.add(new Stop(
                    rs.getString("stop_id"),
                    rs.getString("stop_name"),
                    rs.getDouble("stop_lat"),
                    rs.getDouble("stop_lon"),
                    rs.getInt("vehicle_type")
                ));
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding all stops: " + e.getMessage(), e);
        }
        return stops;
    }
    public List<Stop> findStopsNear(double lat, double lon, double maxDistanceKm) throws SQLException {
        List<Stop> nearbyStops = new ArrayList<>();
        Connection connection = DbConnection.getInstance();
        
        // Find stops within walking distance using Haversine formula
        String sql = "SELECT stop_id, stop_name, stop_lat, stop_lon, " +
                     "6371 * ACOS(COS(RADIANS(?)) * COS(RADIANS(stop_lat)) * " +
                     "COS(RADIANS(stop_lon) - RADIANS(?)) + SIN(RADIANS(?)) * " +
                     "SIN(RADIANS(stop_lat))) AS distance " +
                     "FROM stops " +
                     "HAVING distance < ? " +
                     "ORDER BY distance";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, lat);
            stmt.setDouble(2, lon);
            stmt.setDouble(3, lat);
            stmt.setDouble(4, maxDistanceKm);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    nearbyStops.add(new Stop(
                        rs.getString("stop_id"),
                        rs.getString("stop_name"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon"),
                        0
                    ));
                }
            }
        }
        
        return nearbyStops;
    }

    public List<Stop> findByRouteType(RouteType... types) throws SQLException {
        if (types == null || types.length == 0) {
            throw new IllegalArgumentException("At least one RouteType required");
        }

        // Build a dynamic IN-clause like "(?, ?, ?, …)"
        StringBuilder placeholders = new StringBuilder("(");
        for (int i = 0; i < types.length; i++) {
            placeholders.append("?");
            if (i < types.length - 1) placeholders.append(", ");
        }
        placeholders.append(")");

        String sql =
            "SELECT stop_id, stop_name, stop_lat, stop_lon, vehicle_type " +
            "FROM stops " +
            "WHERE vehicle_type IN " + placeholders;

        List<Stop> result = new ArrayList<>();
        Connection connection = DbConnection.getInstance();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (int i = 0; i < types.length; i++) {
                stmt.setInt(i + 1, types[i].gtfsCode);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new Stop(
                        rs.getString("stop_id"),
                        rs.getString("stop_name"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon"),
                        rs.getInt("vehicle_type")
                    ));
                }
            }
        }

        return result;
    }

public List<Stop> findStopsWithinTransferDistance(String stopId, double maxDistanceKm) throws SQLException {
    Connection connection = DbConnection.getInstance();
    List<Stop> nearbyStops = new ArrayList<>();
    
    String sql = """
        SELECT s2.stop_id, s2.stop_name, s2.stop_lat, s2.stop_lon, s2.vehicle_type
        FROM stops s1
        CROSS JOIN stops s2
        WHERE s1.stop_id = ?
        AND s2.stop_id != s1.stop_id
        AND (
            6371 * acos(
                cos(radians(s1.stop_lat)) * cos(radians(s2.stop_lat)) *
                cos(radians(s2.stop_lon) - radians(s1.stop_lon)) +
                sin(radians(s1.stop_lat)) * sin(radians(s2.stop_lat))
            )
        ) <= ?
        """;
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setString(1, stopId);
        stmt.setDouble(2, maxDistanceKm);
        
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            nearbyStops.add(new Stop(
                rs.getString("stop_id"),
                rs.getString("stop_name"),
                rs.getDouble("stop_lat"),
                rs.getDouble("stop_lon"),
                rs.getInt("vehicle_type")
            ));
        }
    }
    
    return nearbyStops;
}

// Alternative batch method for better performance
public Map<String, List<Stop>> findAllStopsWithinTransferDistance(double maxDistanceKm) throws SQLException {
    Connection connection = DbConnection.getInstance();
    Map<String, List<Stop>> transferMap = new HashMap<>();
    
    String sql = """
        SELECT 
            s1.stop_id as from_stop_id,
            s2.stop_id as to_stop_id, 
            s2.stop_name as to_stop_name,
            s2.stop_lat as to_stop_lat, 
            s2.stop_lon as to_stop_lon,
            s2.vehicle_type as vehicle_type,
            (
                6371 * acos(
                    cos(radians(s1.stop_lat)) * cos(radians(s2.stop_lat)) *
                    cos(radians(s2.stop_lon) - radians(s1.stop_lon)) +
                    sin(radians(s1.stop_lat)) * sin(radians(s2.stop_lat))
                )
            ) as distance_km
        FROM stops s1
        CROSS JOIN stops s2
        WHERE s2.stop_id != s1.stop_id
        AND (
            6371 * acos(
                cos(radians(s1.stop_lat)) * cos(radians(s2.stop_lat)) *
                cos(radians(s2.stop_lon) - radians(s1.stop_lon)) +
                sin(radians(s1.stop_lat)) * sin(radians(s2.stop_lat))
            )
        ) <= ?
        ORDER BY s1.stop_id, distance_km
        """;
    
    try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        stmt.setDouble(1, maxDistanceKm);
        
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            String fromStopId = rs.getString("from_stop_id");
            Stop toStop = new Stop(
                rs.getString("to_stop_id"),
                rs.getString("to_stop_name"),
                rs.getDouble("to_stop_lat"),
                rs.getDouble("to_stop_lon"),
                rs.getInt("vehicle_type")

            );
            
            transferMap.computeIfAbsent(fromStopId, k -> new ArrayList<>()).add(toStop);
        }
    }
    
    return transferMap;
}

}