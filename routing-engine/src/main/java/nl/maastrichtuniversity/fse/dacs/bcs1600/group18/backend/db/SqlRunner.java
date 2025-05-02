package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.db;

import javax.sql.DataSource;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;

public final class SqlRunner {

    public static void run(DataSource ds, String classpathSql) {
        try (Connection c = ds.getConnection();
             Statement  st = c.createStatement();
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(
                         SqlRunner.class.getResourceAsStream(classpathSql)))) {

            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                // skip comments
                if (line.startsWith("--") || line.trim().isEmpty()) continue;
                sql.append(line).append('\n');
                if (line.trim().endsWith(";")) {        // delimiter
                    st.addBatch(sql.toString());
                    sql.setLength(0);
                }
            }
            st.executeBatch();
        } catch (Exception e) {
            throw new RuntimeException("Failed to run " + classpathSql, e);
        }
    }

    private SqlRunner() {}
}
