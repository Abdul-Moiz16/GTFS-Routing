package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PathwaysProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO pathways (pathway_id, from_stop_id, to_stop_id, pathway_mode, is_bidirectional, length, traversal_time, stair_count, max_slope, min_width, signposted_as, reversed_signposted_as) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // pathway_id
                stmt.setString(2, parts[1]); // from_stop_id
                stmt.setString(3, parts[2]); // to_stop_id
                stmt.setInt(4, Integer.parseInt(parts[3])); // pathway_mode
                stmt.setInt(5, Integer.parseInt(parts[4])); // is_bidirectional
                stmt.setDouble(6, parts[5].isEmpty() ? 0.0 : Double.parseDouble(parts[5])); // length
                stmt.setInt(7, parts[6].isEmpty() ? 0 : Integer.parseInt(parts[6])); // traversal_time
                stmt.setInt(8, parts[7].isEmpty() ? 0 : Integer.parseInt(parts[7])); // stair_count
                stmt.setDouble(9, parts[8].isEmpty() ? 0.0 : Double.parseDouble(parts[8])); // max_slope
                stmt.setDouble(10, parts[9].isEmpty() ? 0.0 : Double.parseDouble(parts[9])); // min_width
                stmt.setString(11, parts[10]); // signposted_as
                stmt.setString(12, parts[11]); // reversed_signposted_as
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading pathways file", e);
        }
    }
}