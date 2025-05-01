package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Transfer;

public class TransferDao {
    private final Connection conn;

    public TransferDao(Connection conn) {
        this.conn = conn;
    }

    public void createTable() throws SQLException {
        try ( Statement s = conn.createStatement() ) {
        s.executeUpdate(
            "CREATE TABLE IF NOT EXISTS transfers (" +
            "from_stop_id      VARCHAR(50)," +
            "to_stop_id        VARCHAR(50)," +
            "transfer_type     TINYINT," +
            "min_transfer_time INT," +
            "FOREIGN KEY (from_stop_id) REFERENCES stops(stop_id)," +
            "FOREIGN KEY (to_stop_id)   REFERENCES stops(stop_id)" +
            ")"
        );
        }
    }

    public void insertTransfer(Transfer o) throws SQLException {
        String sql = "INSERT INTO transfers VALUES (?,?,?,?)";
        try (PreparedStatement p = conn.prepareStatement(sql)) {
        p.setString(1, o.getFromStopId());
        p.setString(2, o.getToStopId());
        p.setInt   (3, o.getTransferType());
        p.setInt   (4, o.getMinTransferTime());
        p.executeUpdate();
        }
    }

}
