package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RoutesProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO routes (route_id, agency_id, route_short_name, route_long_name, route_desc, route_type, route_url) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]);
                stmt.setString(2, parts[1]);
                stmt.setString(3, parts[2]);
                stmt.setString(4, parts[3]);
                stmt.setString(5, parts[4]);
                stmt.setInt(6, Parser.safeParseInt(parts[5]));
                stmt.setString(7, parts[6]);
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading routes file", e);
        }
    }
    
}