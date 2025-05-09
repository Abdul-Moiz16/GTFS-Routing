package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public class StopsProcessor implements AdvancedProcessor {
    // @Override
    // public void process(Connection conn, BufferedReader reader) throws SQLException {
    //     String sql = "INSERT INTO stops (stop_id, stop_code, stop_name, stop_desc, stop_lat, stop_lon, zone_id, stop_url, location_type, parent_station, stop_timezone, wheelchair_boarding, geom) "
    //                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ST_GeomFromText(?, 4326))";
    //     try (PreparedStatement stmt = conn.prepareStatement(sql)) {
    //         reader.readLine(); // Skip header
    //         String line;
    //         while ((line = reader.readLine()) != null) {
    //             String[] parts = line.split(",", -1);

    //             // Validate stop_lat and stop_lon
    //             double stopLat = Parser.safeParseDouble(parts[4]);
    //             double stopLon = Parser.safeParseDouble(parts[5]);
    //             if (Double.isNaN(stopLat) || Double.isNaN(stopLon)) {
    //                 System.err.println("Invalid lat/lon for stop_id: " + parts[0]);
    //                 continue; // Skip invalid rows
    //             }

    //             stmt.setString(1, parts[0]); // stop_id
    //             stmt.setString(2, parts[1]); // stop_code
    //             stmt.setString(3, parts[2]); // stop_name
    //             stmt.setString(4, parts[3]); // stop_desc
    //             stmt.setDouble(5, stopLat);  // stop_lat
    //             stmt.setDouble(6, stopLon);  // stop_lon
    //             stmt.setString(7, parts[6]); // zone_id
    //             stmt.setString(8, parts[7]); // stop_url
    //             stmt.setInt(9, Parser.safeParseInt(parts[8])); // location_type
    //             stmt.setString(10, parts[9]); // parent_station
    //             stmt.setString(11, parts[10]); // stop_timezone
    //             stmt.setInt(12, Parser.safeParseInt(parts[11])); // wheelchair_boarding

    //             // Create the POINT value for the geom column
    //             String point = String.format("POINT(%s %s)", parts[5], parts[4]); // lon lat
    //             stmt.setString(13, point);

    //             stmt.addBatch();
    //         }
    //         stmt.executeBatch();
    //     } catch (IOException e) {
    //         throw new SQLException("Error reading stops file", e);
    //     }
    // }
    @Override
        public void process(Connection conn, String filePath) throws SQLException {
        String sql = "LOAD DATA LOCAL INFILE '" + filePath.replace("\\", "/") + "' " +
                     "INTO TABLE stops " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(stop_id, stop_code, stop_name, stop_desc, stop_lat, stop_lon, zone_id, stop_url, location_type, parent_station, stop_timezone, wheelchair_boarding);";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded stops from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading stops file: " + e.getMessage(), e);
        }
    }
}