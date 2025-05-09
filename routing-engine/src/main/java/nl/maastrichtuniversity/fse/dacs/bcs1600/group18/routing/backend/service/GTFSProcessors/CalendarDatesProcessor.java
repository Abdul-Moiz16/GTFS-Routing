package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class CalendarDatesProcessor implements AdvancedProcessor {
    @Override
        public void process(Connection conn, String filePath) throws SQLException {
        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE calendar_dates " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(service_id, date, exception_type);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded calendar_dates from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading calendar_dates file: " + e.getMessage(), e);
        }
    }
}