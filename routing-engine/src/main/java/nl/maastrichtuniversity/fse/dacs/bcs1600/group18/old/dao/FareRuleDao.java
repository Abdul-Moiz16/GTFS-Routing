package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.FareRule;

public class FareRuleDao {
  private final Connection conn;

  public FareRuleDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS fare_rules (" +
          "fare_id        VARCHAR(50)," +
          "route_id       VARCHAR(50)," +
          "origin_id      VARCHAR(50)," +
          "destination_id VARCHAR(50)," +
          "contains_id    VARCHAR(50)," +
          "FOREIGN KEY (fare_id)        REFERENCES fare_attributes(fare_id)," +
          "FOREIGN KEY (route_id)       REFERENCES routes(route_id)" +
        ")"
      );
    }
  }

  public void insertFareRule(FareRule o) throws SQLException {
    String sql = "INSERT INTO fare_rules VALUES (?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getFareId());
      p.setString(2, o.getRouteId());
      p.setString(3, o.getOriginId());
      p.setString(4, o.getDestinationId());
      p.setString(5, o.getContainsId());
      p.executeUpdate();
    }
  }
}


