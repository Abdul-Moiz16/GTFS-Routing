package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.loader;

import java.sql.Connection;

public class MySqlGtfsLoader extends GtfsLoader {
    private final Connection conn;

    public MySqlGtfsLoader(Connection conn) {
        this.conn = conn;
    }

    @Override
    protected void populateDatabase() throws Exception {
        // TODO: batch-insert into MySQL tables
    }

    @Override
    protected void finalizeIndexes() throws Exception {
        // TODO: CREATE INDEX statements for MySQL
    }
}
