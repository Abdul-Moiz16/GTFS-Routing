package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class SqlRunner {
    private SqlRunner() {}

    public static void runSchema(Connection c, String resource) throws SQLException, IOException {
        try (InputStream in = SqlRunner.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new FileNotFoundException(resource);
            String ddl = new String(in.readAllBytes(), StandardCharsets.UTF_8);

            // Split on ';' but keep it simple (works because schema.sql has no PL/SQL blocks)
            for (String stmt : ddl.split(";")) {
                String sql = stmt.trim();
                if (sql.isEmpty()) continue;
                try (Statement s = c.createStatement()) { s.execute(sql); }
            }
        }
    }
}
