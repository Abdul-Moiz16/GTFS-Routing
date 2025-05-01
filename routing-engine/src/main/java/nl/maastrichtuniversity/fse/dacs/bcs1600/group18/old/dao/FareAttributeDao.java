package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.FareAttribute;

public class FareAttributeDao {
  private final Connection conn;

  public FareAttributeDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS fare_attributes (" +
          "fare_id           VARCHAR(50) PRIMARY KEY," +
          "price             DECIMAL(10,2)," +
          "currency_type     CHAR(3)," +
          "payment_method    TINYINT," +
          "transfers         INT," +
          "transfer_duration INT" +
        ")"
      );
    }
  }

  public void insertFareAttribute(FareAttribute o) throws SQLException {
    String sql = "INSERT INTO fare_attributes VALUES (?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getFareId());
      p.setDouble(2, o.getPrice());
      p.setString(3, o.getCurrencyType());
      p.setInt   (4, o.getPaymentMethod());
      p.setInt   (5, o.getTransfers());
      p.setInt   (6, o.getTransferDuration());
      p.executeUpdate();
    }
  }
}
