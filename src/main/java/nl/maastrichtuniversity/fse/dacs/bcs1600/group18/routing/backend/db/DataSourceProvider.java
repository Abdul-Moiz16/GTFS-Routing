package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

import org.sqlite.SQLiteDataSource;
import com.mysql.cj.jdbc.MysqlDataSource;

import io.github.cdimascio.dotenv.Dotenv;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.Environment;
public final class DataSourceProvider {
    private static Connection connection;

    public static DataSource build() {
        Dotenv dotenv =Environment.getInstance().dotenv;
        String driver= dotenv.get("DB_DRIVER", "mysql").toLowerCase();
        return switch (driver) {
            case "mysql" -> mysql(dotenv);
            case "sqlite" -> sqlite(dotenv);
            default -> throw new IllegalArgumentException("Unsupported DB_DRIVER=" + driver);
        };
    }

    public static Connection getConnection(){
        if(connection.equals(null)){
            System.out.println("Error with getconnection");
            build();
        }

        return connection;
    }

    /* ---------------- private helpers ------------------ */

    private static DataSource mysql(Dotenv dotenv) {
        
        MysqlDataSource ds = new MysqlDataSource();
        try {
            ds.setUrl("jdbc:mysql://routeengine:ejludjujhaiHofvegEbwinJethsUv8@dbmachine:3306/dbname");
            // ds.setServerName(dotenv.get("DB_HOST", "dbmachine"));
            // ds.setPort(Integer.parseInt(dotenv.get("DB_PORT", "3306")));
            // ds.setDatabaseName(dotenv.get("DB_NAME", "dbname"));
            // ds.setUser(dotenv.get("DB_USER", "routeengine"));
            // ds.setPassword(dotenv.get("DB_PASS", "ejludjujhaiHofvegEbwinJethsUv8"));
            // ds.setAllowMultiQueries(true);
            // ds.setAllowLoadLocalInfile(true);

            connection=ds.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to configure MySQL DataSource", e);
        }
        return ds;
    }

    private static DataSource sqlite(Dotenv dotenv) {
        var ds = new SQLiteDataSource();
        try {
            Path dbPath = Path.of(System.getenv()
                    .getOrDefault("SQLITE_PATH", System.getProperty("java.io.tmpdir")))
                    .resolve("gtfs.db");
            ds.setUrl("jdbc:sqlite:" + dbPath);

            connection=ds.getConnection();
        } catch (Exception e) {
            throw new RuntimeException("Failed to configure SQLite DataSource", e);

        }
        return ds;
    }

    private DataSourceProvider() {}
}
