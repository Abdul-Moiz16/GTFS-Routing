package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class RoutesProcessor implements AdvancedProcessor {
    @Override
        public void process(Connection conn, String filePath) throws SQLException {
        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE routes " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(route_id, agency_id, route_short_name, route_long_name, route_desc, route_type, route_url);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded routes from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading routes file: " + e.getMessage(), e);
        }
    }
    
}