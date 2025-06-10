package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
// Singleton class for database connection
public final class DbConnection {
    private static DbConnection instance = null;
    private Connection conn = null;

    private DbConnection() {}

    private void init() throws SQLException {
        
        String DB_URL = System.getenv("ROUTING_ENGINE_MYSQL_JDBC");

        conn = DriverManager.getConnection(DB_URL);
    }

    public Connection getConnection() {
        return conn;
    }

    public static Connection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DbConnection();
            instance.init();
        }
        return instance.getConnection();
    }
}
