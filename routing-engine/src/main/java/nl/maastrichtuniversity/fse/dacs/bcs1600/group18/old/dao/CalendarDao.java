package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Calendar;

public class CalendarDao {
  private final Connection conn;

  public CalendarDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS calendar (" +
          "service_id  VARCHAR(50) PRIMARY KEY," +
          "monday      TINYINT," +
          "tuesday     TINYINT," +
          "wednesday   TINYINT," +
          "thursday    TINYINT," +
          "friday      TINYINT," +
          "saturday    TINYINT," +
          "sunday      TINYINT," +
          "start_date  DATE," +
          "end_date    DATE" +
        ")"
      );
    }
  }

  public void insertCalendar(Calendar o) throws SQLException {
    String sql = "INSERT INTO calendar VALUES (?,?,?,?,?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString (1, o.getServiceId());
      p.setBoolean(2, o.isMonday());
      p.setBoolean(3, o.isTuesday());
      p.setBoolean(4, o.isWednesday());
      p.setBoolean(5, o.isThursday());
      p.setBoolean(6, o.isFriday());
      p.setBoolean(7, o.isSaturday());
      p.setBoolean(8, o.isSunday());
      p.setDate   (9, o.getStartDate());
      p.setDate   (10, o.getEndDate());
      p.executeUpdate();
    }
  }
}

