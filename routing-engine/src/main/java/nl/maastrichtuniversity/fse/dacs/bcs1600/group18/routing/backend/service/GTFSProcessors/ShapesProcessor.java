package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class ShapesProcessor implements AdvancedProcessor {
    @Override
        public void process(Connection conn, String filePath) throws SQLException {
        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE shapes " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(shape_id, shape_pt_lat, shape_pt_lon, shape_pt_sequence, shape_dist_traveled);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded shapes from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading shapes file: " + e.getMessage(), e);
        }
    }
    
}