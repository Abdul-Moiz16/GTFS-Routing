package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class LevelsProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO levels (level_id, level_index, level_name) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // level_id
                stmt.setDouble(2, Double.parseDouble(parts[1])); // level_index
                stmt.setString(3, parts[2]); // level_name
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading levels file", e);
        }
    }
}