package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.core;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.sql.SQLException;

import org.sqlite.SQLiteDataSource;
import com.mysql.cj.jdbc.MysqlDataSource;

import io.github.cdimascio.dotenv.Dotenv;

public final class DataSourceProvider {
    private Dotenv dotenv;

    public static DataSource build() {
        Dotenv dotenv = Dotenv.configure()
        .directory("./routing-engine/")
        .ignoreIfMalformed()
        .ignoreIfMissing()
        .load();
        String driver= dotenv.get("DB_DRIVER", "sqlite").toLowerCase();
        return switch (driver) {
            case "mysql" -> mysql();
            case "sqlite" -> sqlite();
            default -> throw new IllegalArgumentException("Unsupported DB_DRIVER=" + driver);
        };
    }

    /* ---------------- private helpers ------------------ */

    private static DataSource mysql() {
        MysqlDataSource ds = new MysqlDataSource();
        try {
            ds.setServerName(System.getenv().getOrDefault("DB_HOST", "localhost"));
            ds.setPort(Integer.parseInt(System.getenv().getOrDefault("DB_PORT", "3306")));
            ds.setDatabaseName(System.getenv().getOrDefault("DB_NAME", "gtfs"));
            ds.setUser(System.getenv().getOrDefault("DB_USER", "root"));
            ds.setPassword(System.getenv().getOrDefault("DB_PASS", ""));
            ds.setAllowMultiQueries(true);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to configure MySQL DataSource", e);
        }
        return ds;
    }

    private static DataSource sqlite() {
        var ds = new SQLiteDataSource();
        try {
            Path dbPath = Path.of(System.getenv()
                    .getOrDefault("SQLITE_PATH", System.getProperty("java.io.tmpdir")))
                    .resolve("gtfs.db");
            ds.setUrl("jdbc:sqlite:" + dbPath);
        } catch (Exception e) {
            throw new RuntimeException("Failed to configure SQLite DataSource", e);

        }
        return ds;
    }

    private DataSourceProvider() {}
}
