package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class TripsProcessor implements AdvancedProcessor {
    @Override
        public void process(Connection conn, String filePath) throws SQLException {
        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE trips " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(route_id, service_id, trip_id, trip_headsign, direction_id, shape_id, wheelchair_accessible, bikes_allowed, max_delay);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded stop_times from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading stop_times file: " + e.getMessage(), e);
        }
    }

}