package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class TranslationsProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO translations (table_name, field_name, language, translation, record_id, record_sub_id, field_value) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // table_name
                stmt.setString(2, parts[1]); // field_name
                stmt.setString(3, parts[2]); // language
                stmt.setString(4, parts[3]); // translation
                stmt.setString(5, parts[4]); // record_id
                stmt.setString(6, parts[5]); // record_sub_id
                stmt.setString(7, parts[6]); // field_value
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading translations file", e);
        }
    }
}