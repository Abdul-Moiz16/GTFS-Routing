package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;

public final class SqlRunner {
    private SqlRunner() {}

    public static void runSchema(String resource) throws SQLException, IOException {
        Connection c=DbConnection.getInstance();
        try (InputStream in = SqlRunner.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new FileNotFoundException(resource);
            String ddl = new String(in.readAllBytes(), StandardCharsets.UTF_8);

            // Split on ';' but keep it simple (works because schema.sql has no PL/SQL blocks)
            for (String stmt : ddl.split(";")) {
                String sql = stmt.trim();
                if (sql.isEmpty()) continue;
                try (Statement s = c.createStatement()) {
                    s.execute("SET foreign_key_checks = 0;");
                    s.execute(sql);
                    s.execute("SET foreign_key_checks = 1;");
                    }
            }
            System.err.println("Database tables created successfully");

        }
    }
}
