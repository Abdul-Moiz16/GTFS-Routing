package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Stop;

public class StopDao{
  private final Connection conn;

  public StopDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement stmt = conn.createStatement() ) {
      stmt.execute("""
        CREATE TABLE IF NOT EXISTS stops (
            "stop_id              VARCHAR(50) PRIMARY KEY," +
            "stop_code            VARCHAR(50)," +
            "stop_name            VARCHAR(255)," +
            "stop_desc            TEXT," +
            "stop_lat             DOUBLE," +
            "stop_lon             DOUBLE," +
            "zone_id              VARCHAR(50)," +
            "stop_url             VARCHAR(255)," +
            "location_type        TINYINT," +
            "parent_station       VARCHAR(50)," +
            "wheelchair_boarding  TINYINT," +
            "platform_code        VARCHAR(50)," +
            "veichle_type         TINYINT," +
            "radius              INT," +
            "FOREIGN KEY (parent_station) REFERENCES stops(stop_id)" +
        )
      """);
    }
  }

  public void insertStop(Stop stopRecord) throws SQLException {
    String sql = "INSERT INTO stops VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
            p.setString (1, stopRecord.getStopId());
            p.setString (2, stopRecord.getStopCode());
            p.setString (3, stopRecord.getStopName());
            p.setString (4, stopRecord.getStopDesc());
            p.setDouble (5, stopRecord.getStopLat());
            p.setDouble (6, stopRecord.getStopLon());
            p.setString (7, stopRecord.getZoneId());
            p.setString (8, stopRecord.getStopUrl());
            p.setInt    (9, stopRecord.getLocationType());
            p.setString (10, stopRecord.getParentStation());
            p.setInt    (11, stopRecord.getWheelchairBoarding());
            p.setInt    (12, stopRecord.getPlatformCode());
            p.setInt    (13, stopRecord.getWheelchairBoarding());
            p.setInt    (14, stopRecord.getWheelchairBoarding());
            p.addBatch();
            p.executeBatch();
        }
  }
}
