package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Trip;

public class TripDao {
  private final Connection conn;

  public TripDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS trips (" +
          "trip_id               VARCHAR(50) PRIMARY KEY," +
          "route_id              VARCHAR(50)," +
          "service_id            VARCHAR(50)," +
          "trip_headsign         VARCHAR(255)," +
          "direction_id          TINYINT," +
          "shape_id              VARCHAR(50)," +
          "wheelchair_accessible TINYINT," +
          "bikes_allowed         TINYINT," +
          "max_delay             TINYINT," +
          "FOREIGN KEY (route_id)   REFERENCES routes(route_id)," +
          "FOREIGN KEY (service_id) REFERENCES calendar(service_id)," +
          "FOREIGN KEY (shape_id)   REFERENCES shapes(shape_id)" +
        ")"
      );
    }
  }

  public void insertTrip(Trip o) throws SQLException {
    String sql = "INSERT INTO trips VALUES (?,?,?,?,?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getTripId());
      p.setString(2, o.getRouteId());
      p.setString(3, o.getServiceId());
      p.setString(4, o.getTripHeadsign());
      p.setInt   (5, o.getDirectionId());
      p.setString(6, o.getShapeId());
      p.setInt   (7, o.getWheelchairAccessible());
      p.setInt   (8, o.getBikesAllowed());
      p.setInt   (9, o.getMaxDelay());
      p.executeUpdate();
    }
  }
}
