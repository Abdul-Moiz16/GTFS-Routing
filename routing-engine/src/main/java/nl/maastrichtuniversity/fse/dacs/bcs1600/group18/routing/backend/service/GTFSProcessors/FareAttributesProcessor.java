package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class FareAttributesProcessor implements GtfsFileProcessor {
    @Override
    public void process(Connection conn, BufferedReader reader) throws SQLException {
        String sql = "INSERT INTO fare_attributes (fare_id, price, currency_type, payment_method, transfers, agency_id, transfer_duration) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                stmt.setString(1, parts[0]); // fare_id
                stmt.setDouble(2, Parser.safeParseDouble(parts[1])); // price
                stmt.setString(3, parts[2]); // currency_type
                stmt.setInt(4, Parser.safeParseInt(parts[3])); // payment_method
                stmt.setInt(5, Parser.safeParseInt(parts[4])); // transfers
                stmt.setString(6, parts[5]); // agency_id
                stmt.setInt(7, parts.length > 6 ? Parser.safeParseInt(parts[6]) : 0); // transfer_duration
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (IOException e) {
            throw new SQLException("Error reading fare_attributes file", e);
        }
    }
}