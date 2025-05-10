package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Trip;

public class TripDao implements Dao<Trip,String>{
    protected final DataSource ds;

    public TripDao(DataSource ds) {
        this.ds = ds;
    }
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        String path=filePath.replace("\\", "/");
        Connection connection= ds.getConnection();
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
        Connection connection= ds.getConnection();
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
        }catch (SQLException e) {
            throw new SQLException("Error finding trip with ID "+id+" : " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<Trip> findAll() throws SQLException {
        Connection connection= ds.getConnection();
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
        }catch (SQLException e) {
            throw new SQLException("Error finding all stops: " + e.getMessage(), e);
        }
        return trips;
    }
}
