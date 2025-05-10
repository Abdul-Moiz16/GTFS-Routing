package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.StopTime;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.StopTimeKey;

public class StopTimeDao implements Dao<StopTime,StopTimeKey> {

    protected final DataSource ds;

    public StopTimeDao(DataSource ds) {
        this.ds = ds;
    }
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        Connection connection= ds.getConnection();
        String CREATE_TEMP= "CREATE TEMPORARY TABLE stop_times_tmp ( "+
                            "trip_id VARCHAR(255), " +
                            "arrival_time TIME, " +
                            "departure_time TIME, " +
                            "stop_id VARCHAR(255), " +
                            "stop_sequence INT, " +
                            "stop_headsign VARCHAR(255), " +
                            "pickup_type INT, " +
                            "drop_off_type INT, " +
                            "shape_dist_traveled DOUBLE, " +
                            "timepoint INT " +
                            ");";
                            
        String LOAD = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE stop_times_tmp " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(trip_id, arrival_time, departure_time, stop_id, stop_sequence, stop_headsign, pickup_type, drop_off_type, shape_dist_traveled, timepoint);";

        String INSERT=  "INSERT INTO stop_times SELECT * FROM stop_times_tmp "+
                        "WHERE EXISTS ( SELECT 1 FROM trips WHERE trips.trip_id = stop_times_tmp.trip_id )"+
                        "AND EXISTS ( SELECT 1 FROM stops WHERE stops.stop_id = stop_times_tmp.stop_id );";
        try (Statement createStmt = connection.createStatement()) {
            createStmt.execute(CREATE_TEMP);
            createStmt.execute(LOAD);

            createStmt.execute("SET foreign_key_checks = 0;");
            createStmt.execute(INSERT);
            createStmt.execute("SET foreign_key_checks = 1;");
        }
        

    }

    @Override
    public StopTime findById(StopTimeKey id) throws SQLException {
        Connection connection= ds.getConnection();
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
        Connection connection= ds.getConnection();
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
        Connection connection= ds.getConnection();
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
