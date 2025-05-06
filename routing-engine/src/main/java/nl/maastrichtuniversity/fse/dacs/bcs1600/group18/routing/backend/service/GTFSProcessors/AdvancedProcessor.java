package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors;

import java.sql.Connection;
import java.sql.SQLException;

public interface AdvancedProcessor {
        void process(Connection conn, String filePath) throws SQLException;
}
