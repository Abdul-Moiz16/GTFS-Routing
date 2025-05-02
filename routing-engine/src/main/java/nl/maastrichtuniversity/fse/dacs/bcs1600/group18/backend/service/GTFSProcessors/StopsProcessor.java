package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class StopsProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO stops (stop_id, stop_code, stop_name, stop_desc, stop_lat, stop_lon, zone_id, stop_url, location_type, parent_station, stop_timezone, wheelchair_boarding) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]);
                stmt.setString(2, parts[1]);
                stmt.setString(3, parts[2]);
                stmt.setString(4, parts[3]);
                stmt.setDouble(5, Double.parseDouble(parts[4]));
                stmt.setDouble(6, Double.parseDouble(parts[5]));
                stmt.setString(7, parts[6]);
                stmt.setString(8, parts[7]);
                stmt.setInt(9, Integer.parseInt(parts[8]));
                stmt.setString(10, parts[9]);
                stmt.setString(11, parts[10]);
                stmt.setInt(12, Integer.parseInt(parts[11]));
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading stops file", e);
        }
    }
}