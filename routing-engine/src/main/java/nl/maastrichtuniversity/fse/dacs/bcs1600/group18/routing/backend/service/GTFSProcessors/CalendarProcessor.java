package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CalendarProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO calendar (service_id, monday, tuesday, wednesday, thursday, friday, saturday, sunday, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]);
                stmt.setInt(2, Integer.parseInt(parts[1]));
                stmt.setInt(3, Integer.parseInt(parts[2]));
                stmt.setInt(4, Integer.parseInt(parts[3]));
                stmt.setInt(5, Integer.parseInt(parts[4]));
                stmt.setInt(6, Integer.parseInt(parts[5]));
                stmt.setInt(7, Integer.parseInt(parts[6]));
                stmt.setInt(8, Integer.parseInt(parts[7]));
                stmt.setString(9, parts[8]);
                stmt.setString(10, parts[9]);
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading calendar file", e);
        }
    }
}