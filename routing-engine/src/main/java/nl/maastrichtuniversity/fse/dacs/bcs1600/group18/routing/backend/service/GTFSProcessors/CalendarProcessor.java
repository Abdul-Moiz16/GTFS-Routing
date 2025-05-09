package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class CalendarProcessor implements AdvancedProcessor {
    
    @Override
        public void process(Connection conn, String filePath) throws SQLException {
        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE calendar " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(service_id, monday, tuesday, wednesday, thursday, friday, saturday, sunday, start_date, end_date);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded calendar from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading calendar file: " + e.getMessage(), e);
        }
    }
}