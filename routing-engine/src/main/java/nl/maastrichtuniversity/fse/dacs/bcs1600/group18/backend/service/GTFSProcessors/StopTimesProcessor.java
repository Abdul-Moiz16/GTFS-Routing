package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class StopTimesProcessor implements GtfsFileProcessor {
    private static final int BATCH_SIZE = 9999; // Adjust batch size as needed

    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO stop_times (trip_id, arrival_time, departure_time, stop_id, stop_sequence, stop_headsign, pickup_type, drop_off_type, shape_dist_traveled, timepoint) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            int batchCount = 0;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]);
                stmt.setString(2, parts[1]);
                stmt.setString(3, parts[2]);
                stmt.setString(4, parts[3]);
                stmt.setInt(5, Parser.safeParseInt(parts[4]));
                stmt.setString(6, parts[5]);
                stmt.setInt(7, Parser.safeParseInt(parts[6]));
                stmt.setInt(8, Parser.safeParseInt(parts[7]));
                stmt.setDouble(9, parts[8].isEmpty() ? 0.0 : Parser.safeParseDouble(parts[8]));
                stmt.setInt(10, Parser.safeParseInt(parts[9]));
                stmt.addBatch();

                batchCount++;

                // Execute the batch when the batch size is reached
                if (batchCount % BATCH_SIZE == 0) {
                    stmt.executeBatch();
                    conn.commit(); // Commit the transaction
                }
            }

            // Execute any remaining rows in the batch
            stmt.executeBatch();
            conn.commit();
        } catch (IOException e) {
            conn.rollback(); // Rollback the transaction in case of an error
            throw new SQLException("Error reading stop_times file", e);
        }
    }
}