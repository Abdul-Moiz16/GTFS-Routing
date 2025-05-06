package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EmissionsProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO emissions (route_id, agency_id, route_short_name, type, avg_co2_per_vehicle_per_km, avg_passenger_count) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // route_id
                stmt.setString(2, parts[1]); // agency_id
                stmt.setString(3, parts[2]); // route_short_name
                stmt.setString(4, parts[3]); // type
                stmt.setDouble(5, Double.parseDouble(parts[4])); // avg_co2_per_vehicle_per_km
                stmt.setDouble(6, Double.parseDouble(parts[5])); // avg_passenger_count
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading emissions file", e);
        }
    }
}