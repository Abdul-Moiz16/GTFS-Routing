package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db;


import java.sql.Connection;
import java.sql.SQLException;

/** Creates the schema in the ctor; drops it in {@code close()} */
public final class SchemaManager implements AutoCloseable {

    private final String script;

    public SchemaManager(){
        this.script = choose();
        SqlRunner.run( script);          // -- CREATE phase
    }

    private static String choose(){
        boolean sqlite =false;

        try {
            Connection connection=DbConnection.getInstance();
            sqlite= connection.getMetaData().getURL().contains("sqlite");    
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return sqlite ? "gtfs-schema-sqlite.sql"
        : "gtfs-schema-mysql.sql";

    }

    @Override
    public void close() {
        SqlRunner.run( script);          // -- DROP phase (first lines of file)
    }
}
