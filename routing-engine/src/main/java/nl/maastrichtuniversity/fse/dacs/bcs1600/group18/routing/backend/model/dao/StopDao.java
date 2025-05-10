package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;

public class StopDao implements Dao<Stop, String> {

    protected final DataSource ds;
    
    public StopDao(DataSource ds) {
        this.ds = ds;
    }
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        Connection connection= ds.getConnection();

        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE stops " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(stop_id, stop_code, stop_name, stop_desc, stop_lat, stop_lon, zone_id, stop_url, location_type, parent_station, stop_timezone, wheelchair_boarding);";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded stops from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading stops file: " + e.getMessage(), e);
        }
        
        

    }

    @Override
    public Stop findById(String id) throws SQLException {
        Connection connection= ds.getConnection();
                String sql = "SELECT * FROM stops WHERE stop_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Stop(
                    rs.getString("stop_id"),
                    rs.getString("stop_name"),
                    rs.getDouble("stop_lat"),
                    rs.getDouble("stop_lon")
                );
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding stop with ID "+id+" : " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<Stop> findAll() throws SQLException {
        Connection connection= ds.getConnection();
        List<Stop> stops = new ArrayList<>();
        String sql = "SELECT * FROM stops";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                stops.add(new Stop(
                    rs.getString("stop_id"),
                    rs.getString("stop_name"),
                    rs.getDouble("stop_lat"),
                    rs.getDouble("stop_lon")
                ));
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding all stops: " + e.getMessage(), e);
        }
        return stops;
    }


}