package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class StopTimesProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO stop_times (trip_id, arrival_time, departure_time, stop_id, stop_sequence, stop_headsign, pickup_type, drop_off_type, shape_dist_traveled, timepoint) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]);
                stmt.setString(2, parts[1]);
                stmt.setString(3, parts[2]);
                stmt.setString(4, parts[3]);
                stmt.setInt(5, Integer.parseInt(parts[4]));
                stmt.setString(6, parts[5]);
                stmt.setInt(7, Integer.parseInt(parts[6]));
                stmt.setInt(8, Integer.parseInt(parts[7]));
                stmt.setDouble(9, parts[8].isEmpty() ? 0.0 : Double.parseDouble(parts[8]));
                stmt.setInt(10, Integer.parseInt(parts[9]));
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading stop_times file", e);
        }
    }
}