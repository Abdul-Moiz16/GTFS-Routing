package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class FrequenciesProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO frequencies (trip_id, start_time, end_time, headway_secs, exact_times, prior_period) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // trip_id
                stmt.setString(2, parts[1]); // start_time
                stmt.setString(3, parts[2]); // end_time
                stmt.setInt(4, Integer.parseInt(parts[3])); // headway_secs
                stmt.setInt(5, Integer.parseInt(parts[4])); // exact_times
                stmt.setInt(6, parts.length > 5 ? Integer.parseInt(parts[5]) : 0); // prior_period (optional)
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading frequencies file", e);
        }
    }
}