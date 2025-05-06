package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.RoutingEngine;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class SqlRunner {

    public static void run(DataSource ds, String classpathSql) {
        try (Connection c = ds.getConnection();
             Statement st = c.createStatement();
             BufferedReader in = new BufferedReader(
                 new InputStreamReader(
                     RoutingEngine.class.getClassLoader().getResourceAsStream(classpathSql)))) {

            String delimiter = ";";
            String line;
            int lineNumber = 0;
            int count = 0;
            StringBuilder builder = new StringBuilder();

            while ((line = in.readLine()) != null) {
                lineNumber++;
                line = line.trim();

                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }

                // Handle delimiter change directives
                if (line.toUpperCase().startsWith("DELIMITER")) {
                    delimiter = line.substring("DELIMITER".length()).trim();
                    continue;
                }

                // Append the SQL fragment
                builder.append(line).append("\n");

                // Check for end of statement based on current delimiter
                String sqlSoFar = builder.toString();
                if (sqlSoFar.trim().endsWith(delimiter)) {
                    // Strip the delimiter from the end
                    int endIdx = sqlSoFar.lastIndexOf(delimiter);
                    String rawSql = sqlSoFar.substring(0, endIdx).trim();

                    // Always terminate with a semicolon for JDBC
                    String sqlToExecute = rawSql + ";";

                    try {
                        st.execute(sqlToExecute);
                        count++;
                        System.out.println(count + " Command successfully executed: " +
                            (rawSql.length() <= 50 ? rawSql : rawSql.substring(0, 50)) + "...");
                        builder.setLength(0);
                    } catch (SQLException e) {
                        System.err.println("Error at line " + lineNumber + ": " + e.getMessage());
                        return;
                    }
                }
            }

            // Execute any remaining SQL (if missing delimiter)
            String leftover = builder.toString().trim();
            if (!leftover.isEmpty()) {
                try {
                    st.execute(leftover);
                    System.out.println("Final command executed.");
                } catch (SQLException e) {
                    System.err.println("Error executing leftover SQL: " + e.getMessage());
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to run SQL script: " + classpathSql, e);
        }
    }
}
