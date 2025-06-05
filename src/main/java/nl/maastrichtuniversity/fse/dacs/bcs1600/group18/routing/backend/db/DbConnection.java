package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public final class DbConnection {
    private static DbConnection instance = null;
    private Connection conn = null;

    private DbConnection() {}

    private void init() throws SQLException {
        final String DB_URL = "jdbc:mysql://dbmachine:3306/dbname";
        //final String DB_URL = "jdbc:mysql://routeengine:ejludjujhaiHofvegEbwinJethsUv8@dbmachine:3306/dbname";
        conn = DriverManager.getConnection(DB_URL,"routeengine","ejludjujhaiHofvegEbwinJethsUv8");
        System.out.println("Connected to database");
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
