package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.db;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.RoutingEngine;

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

            String line;
            int lineNumber = 0;
            int count = 0;
            StringBuilder builder = new StringBuilder();
            while ((line = in.readLine()) != null) {
                lineNumber += 1;
                line = line.trim();

                // Skip empty lines and single-line comments.
                if (line.isEmpty() || line.startsWith("--"))
                    continue;

                builder.append(line).append(" ");
                // If the line ends with a semicolon, it
                // indicates the end of an SQL command.
                if (line.endsWith(";"))
                    try {
                        // Execute the SQL command
                        st.execute(builder.toString());
                        // Print a success message along with
                        // the first 15 characters of the
                        // executed command.
                        System.out.println(
                                ++count
                                        + " Command successfully executed : "
                                        + builder.substring(
                                                0,
                                                Math.min(builder.length(), 50))
                                        + "...");
                        builder.setLength(0);
                    } catch (SQLException e) {
                        // If an SQLException occurs during
                        // execution, print an error message and
                        // stop further execution.
                        System.err.println(
                                "At line " + lineNumber + " : "
                                        + e.getMessage() + "\n");
                        return;
                    }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to run SQL script: " + classpathSql, e);
        }
    }

}