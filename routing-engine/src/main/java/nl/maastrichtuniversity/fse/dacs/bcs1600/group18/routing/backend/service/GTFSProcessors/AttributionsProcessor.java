package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AttributionsProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO attributions (attribution_id, agency_id, route_id, trip_id, organization_name, is_producer, is_operator, is_authority, attribution_url, attribution_email, attribution_phone) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // attribution_id
                stmt.setString(2, parts[1]); // agency_id
                stmt.setString(3, parts[2]); // route_id
                stmt.setString(4, parts[3]); // trip_id
                stmt.setString(5, parts[4]); // organization_name
                stmt.setInt(6, Integer.parseInt(parts[5])); // is_producer
                stmt.setInt(7, Integer.parseInt(parts[6])); // is_operator
                stmt.setInt(8, Integer.parseInt(parts[7])); // is_authority
                stmt.setString(9, parts[8]); // attribution_url
                stmt.setString(10, parts[9]); // attribution_email
                stmt.setString(11, parts[10]); // attribution_phone
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading attributions file", e);
        }
    }
}