package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.StopTime;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.StopTimeKey;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class StopTimeDao implements Dao<StopTime,StopTimeKey> {

    @Override
    public void bulkLoad(String filePath) throws SQLException {
        // Connection connection = DbConnection.getInstance();
        // String LOAD = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
        //              "INTO TABLE stop_times " +
        //              "FIELDS TERMINATED BY ',' " +
        //              "ENCLOSED BY '\"' " +
        //              "LINES TERMINATED BY '\\n' " +
        //              "IGNORE 1 ROWS " + // Skip the header row
        //              "(trip_id, arrival_time, departure_time, stop_id, stop_sequence);";//, stop_headsign, pickup_type, drop_off_type, shape_dist_traveled, timepoint);";
        
        //     try (Statement createStmt = connection.createStatement()) {

        //     createStmt.execute("SET foreign_key_checks = 0;");
        //     createStmt.execute(LOAD);
        //     createStmt.execute("SET foreign_key_checks = 1;");
        // }
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"stop_times" , Set.of("trip_id","arrival_time","departure_time","stop_id","stop_sequence"));
        }catch(Exception e){
            e.printStackTrace();
        }
        

    }

    @Override
    public StopTime findById(StopTimeKey id) throws SQLException {
        Connection connection = DbConnection.getInstance();
                String sql = "SELECT * FROM stop_times WHERE (trip_id,stop_sequence) = (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id.getTripId());
            stmt.setInt(2, id.getStopSequence());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new StopTime(
                    rs.getString("trip_id"),
                    rs.getString("arrival_time"),
                    rs.getString("departure_time"),
                    rs.getString("stop_id"),
                    rs.getInt("stop_sequence")
                );
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding stop time with ID "+id+" : " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<StopTime> findAll() throws SQLException {
        Connection connection = DbConnection.getInstance();
        List<StopTime> stopTimes = new ArrayList<>();
        String sql = "SELECT * FROM stop_times";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                stopTimes.add(new StopTime(
                    rs.getString("trip_id"),
                    rs.getString("arrival_time"),
                    rs.getString("departure_time"),
                    rs.getString("stop_id"),
                    rs.getInt("stop_sequence")
                ));
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding all stop_times: " + e.getMessage(), e);
        }
        return stopTimes;
    }

    public List<StopTime> findListByTripId(String tripId) throws SQLException{
        Connection connection = DbConnection.getInstance();
        List<StopTime> stopTimes = new ArrayList<>();
        String sql="SELECT * FROM stop_times WHERE trip_id = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)){
            stmt.setString(1, tripId);
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                stopTimes.add(new StopTime(
                    rs.getString("trip_id"),
                    rs.getString("arrival_time"),
                    rs.getString("departure_time"),
                    rs.getString("stop_id"),
                    rs.getInt("stop_sequence")
                ));
            }
        }
        return stopTimes;
    }
}
