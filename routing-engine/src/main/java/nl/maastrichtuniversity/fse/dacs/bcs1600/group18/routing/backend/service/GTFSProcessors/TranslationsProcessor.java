package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class TranslationsProcessor implements AdvancedProcessor {
    @Override
        public void process(Connection conn, String filePath) throws SQLException {
        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE translations " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(table_name, field_name, language, translation, record_id, record_sub_id, field_value);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded translations from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading translations file: " + e.getMessage(), e);
        }
    }
}