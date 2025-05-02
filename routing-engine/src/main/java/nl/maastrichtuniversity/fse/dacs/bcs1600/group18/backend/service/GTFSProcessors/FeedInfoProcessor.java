package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class FeedInfoProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO feed_info (feed_publisher_name, feed_publisher_url, feed_lang, default_lang, feed_start_date, feed_end_date, feed_version, feed_contact_email, feed_contact_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // feed_publisher_name
                stmt.setString(2, parts[1]); // feed_publisher_url
                stmt.setString(3, parts[2]); // feed_lang
                stmt.setString(4, parts[3]); // default_lang
                stmt.setString(5, parts[4]); // feed_start_date
                stmt.setString(6, parts[5]); // feed_end_date
                stmt.setString(7, parts[6]); // feed_version
                stmt.setString(8, parts[7]); // feed_contact_email
                stmt.setString(9, parts[8]); // feed_contact_url
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading feed_info file", e);
        }
    }
}