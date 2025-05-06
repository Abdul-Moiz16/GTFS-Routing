package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.io.BufferedReader;
import java.sql.Connection;
import java.sql.SQLException;

public interface GtfsFileProcessor {
    void process(Connection conn, BufferedReader reader) throws SQLException;
}