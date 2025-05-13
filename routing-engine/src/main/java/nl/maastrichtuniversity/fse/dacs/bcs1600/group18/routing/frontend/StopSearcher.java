package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

import com.opencsv.CSVReader;

import java.io.InputStreamReader;
import java.io.Reader;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StopSearcher {

    private final Connection conn;
    private final List<Stop> stopList = new ArrayList<>();

    public StopSearcher(Connection conn) {
        this.conn = conn;
        loadStopsFromDB();
    }

    private void loadStopsFromDB() {
        String query = "SELECT stop_name, stop_lat, stop_lon FROM stops";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String name = rs.getString("stop_name");
                double lat = rs.getDouble("stop_lat");
                double lon = rs.getDouble("stop_lon");
                stopList.add(new Stop(name, lat, lon));
            }
        } catch (SQLException e) {
            System.err.println("Database error loading stops: " + e.getMessage());
        }
    }

    public List<Stop> search(String query) {
        String cleanQuery = "%" + normalizeInput(query) + "%";
        String sql = """
            SELECT stop_name, stop_lat, stop_lon
            FROM stops
            WHERE LOWER(REPLACE(stop_name, ' ', '')) LIKE LOWER(REPLACE(?, ' ', ''))
            ORDER BY 
                CASE 
                    WHEN stop_name = ? THEN 0  -- Exact raw match
                    ELSE 1 
                END,
                LENGTH(stop_name)
            LIMIT 10
            """;

        List<Stop> results = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cleanQuery);
            stmt.setString(2, query.trim());  // Raw match attempt
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                results.add(new Stop(
                        rs.getString("stop_name"),  // Preserve original formatting
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Search error: " + e.getMessage());
        }
        return results;
    }

    private String normalizeInput(String input) {
        return input.trim().replaceAll("\\s+", " ");  // Clean whitespace
    }
}
