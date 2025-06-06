package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db;

/** Creates the schema in the ctor; drops it in {@code close()} */
public final class SchemaManager implements AutoCloseable {
    public SchemaManager(){
        SqlRunner.run( "gtfs-schema-mysql.sql");          // -- CREATE phase
    }


    @Override
    public void close() {
        SqlRunner.run( "drop-schema.sql");          // -- DROP phase (first lines of file)
    }
}
