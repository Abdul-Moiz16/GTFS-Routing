package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.CalendarDate;

public class CalendarDateDao {
  private final Connection conn;

  public CalendarDateDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS calendar_dates (" +
          "service_id      VARCHAR(50)," +
          "date            DATE," +
          "exception_type  INT," +
          "PRIMARY KEY (service_id, date)," +
          "FOREIGN KEY (service_id) REFERENCES calendar(service_id)" +
        ")"
      );
    }
  }

  public void insertCalendarDate(CalendarDate o) throws SQLException {
    String sql = "INSERT INTO calendar_dates VALUES (?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getServiceId());
      p.setDate  (2, o.getDate());
      p.setInt   (3, o.getExceptionType());
      p.executeUpdate();
    }
  }
}
