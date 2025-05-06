package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db;


import javax.sql.DataSource;

/** Creates the schema in the ctor; drops it in {@code close()} */
public final class SchemaManager implements AutoCloseable {

    private final DataSource ds;
    private final String script;

    public SchemaManager(DataSource ds) {
        this.ds     = ds;
        this.script = choose(ds);
        SqlRunner.run(ds, script);          // -- CREATE phase
    }

    private static String choose(DataSource ds) {
        boolean sqlite = ds.getClass().getName().contains("sqlite");
        return sqlite ? "gtfs-schema-sqlite.sql"
                      : "gtfs-schema-mysql.sql";
    }

    @Override
    public void close() {
        SqlRunner.run(ds, script);          // -- DROP phase (first lines of file)
    }
}
