package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Singleton that holds onto a StorageFactory and provides
 * a shared JDBC Connection (or pool) to the rest of the app.
 */
public class ConnectionManager {
    private static ConnectionManager instance;
    private final StorageFactory factory;
    private Connection connection;

    private ConnectionManager(StorageFactory factory) {
        this.factory = factory;
    }

    /**
     * Initialize (or reinitialize) the singleton with the given factory.
     */
    public static synchronized ConnectionManager init(StorageFactory factory) {
        instance = new ConnectionManager(factory);
        return instance;
    }

    /**
     * Retrieve the singleton instance.
     * Must call init(...) first.
     */
    public static ConnectionManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("ConnectionManager not initialized");
        }
        return instance;
    }

    /**
     * Lazily open (and cache) the JDBC Connection.
     */
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = factory.createConnection();
        }
        return connection;
    }
}
