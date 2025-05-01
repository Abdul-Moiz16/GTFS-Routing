package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Route;

public class RouteDao {
  private final Connection conn;

  public RouteDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS routes (" +
          "route_id         VARCHAR(50) PRIMARY KEY," +
          "agency_id        VARCHAR(50)," +
          "route_short_name VARCHAR(50)," +
          "route_long_name  VARCHAR(255)," +
          "route_desc       TEXT," +
          "route_type       INT," +
          "route_url        VARCHAR(255)," +
          "FOREIGN KEY (agency_id) REFERENCES agency(agency_id)" +
        ")"
      );
    }
  }

  public void insertRoute(Route o) throws SQLException {
    String sql = "INSERT INTO routes VALUES (?,?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getRouteId());
      p.setString(2, o.getAgencyId());
      p.setString(3, o.getRouteShortName());
      p.setString(4, o.getRouteLongName());
      p.setString(5, o.getRouteDesc());
      p.setInt   (6, o.getRouteType());
      p.setString(7, o.getRouteUrl());
      p.executeUpdate();
    }
  }
}

