package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class StopTimesProcessor implements GtfsFileProcessor {

    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        throw new UnsupportedOperationException("BufferedReader is not supported for this processor. Use the file path directly.");
    }

    public void process(Connection conn, String filePath) throws SQLException {
        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE stop_times " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(trip_id, arrival_time, departure_time, stop_id, stop_sequence, stop_headsign, pickup_type, drop_off_type, shape_dist_traveled, timepoint);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded stop_times from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading stop_times file: " + e.getMessage(), e);
        }
    }
}