package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Agency;

public class AgencyDao {
  private final Connection conn;

  public AgencyDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS agency (" +
          "agency_id        VARCHAR(50) PRIMARY KEY," +
          "agency_name      VARCHAR(255)," +
          "agency_url       VARCHAR(255)," +
          "agency_timezone  VARCHAR(50)," +
          "agency_lang      VARCHAR(10)," +
          "agency_phone     VARCHAR(50)," +
          "agency_fare_url  VARCHAR(255)" +
        ")"
      );
    }
  }

  public void insertAgency(Agency o) throws SQLException {
    String sql = "INSERT INTO agency VALUES (?,?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getAgencyId());
      p.setString(2, o.getName());
      p.setString(3, o.getUrl());
      p.setString(4, o.getTimezone());
      p.setString(5, o.getAgencyLang());
      p.setString(6, o.getAgencyPhone());
      p.setString(7, o.getAgencyFareUrl());
      p.executeUpdate();
    }
  }
}
