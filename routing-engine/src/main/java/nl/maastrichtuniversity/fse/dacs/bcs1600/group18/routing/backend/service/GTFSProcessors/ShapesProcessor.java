package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ShapesProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO shapes (shape_id, shape_pt_lat, shape_pt_lon, shape_pt_sequence, shape_dist_traveled, geom) "
                   + "VALUES (?, ?, ?, ?, ?, ST_GeomFromText(?, 4326))";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // shape_id
                stmt.setDouble(2, Parser.safeParseDouble(parts[1])); // shape_pt_lat
                stmt.setDouble(3, Parser.safeParseDouble(parts[2])); // shape_pt_lon
                stmt.setInt(4, Parser.safeParseInt(parts[3])); // shape_pt_sequence
                stmt.setDouble(5, parts.length > 4 ? Parser.safeParseDouble(parts[4]) : 0.0); // shape_dist_traveled

                // Create the POINT value for the geom column
                String point = String.format("POINT(%s %s)", parts[2], parts[1]); // lon lat
                stmt.setString(6, point);

                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading shapes file", e);
        }
    }
    
}