package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlStorageFactory implements StorageFactory {
    private final String jdbcUrl;

    public MySqlStorageFactory(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    @Override
    public Connection createConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    @Override
    public StopDao createStopDao(Connection conn) {
        return new MySqlStopDao(conn);
    }
}
