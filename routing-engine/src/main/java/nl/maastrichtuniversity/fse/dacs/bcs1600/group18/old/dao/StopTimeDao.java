package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.StopTime;

public class StopTimeDao {
  private final Connection conn;

  public StopTimeDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS stop_times (" +
          "trip_id        VARCHAR(50)," +
          "arrival_time   TIME," +
          "departure_time TIME," +
          "stop_id        VARCHAR(50)," +
          "stop_sequence  INT," +
          "stop_headsign  VARCHAR(255)," +
          "pickup_type    TINYINT," +
          "drop_off_type  TINYINT," +
          "shape_dist_traveled DOUBLE," +
          "timepoint      TINYINT," +
          "PRIMARY KEY (trip_id, stop_sequence)," +
          "FOREIGN KEY (trip_id) REFERENCES trips(trip_id)," +
          "FOREIGN KEY (stop_id) REFERENCES stops(stop_id)" +
        ")"
      );
    }
  }

  public void insertStopTime(StopTime o) throws SQLException {
    String sql = "INSERT INTO stop_times VALUES (?,?,?,?,?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getTripId());
      p.setTime  (2, o.getArrivalTime());
      p.setTime  (3, o.getDepartureTime());
      p.setString(4, o.getStopId());
      p.setInt   (5, o.getStopSequence());
      p.setString(6, o.getStopHeadsign());
      p.setInt   (7, o.getPickupType());
      p.setInt   (8, o.getDropOffType());
      p.setDouble(9, o.getShapeDistTraveled());
      p.setInt   (10, o.getTimepoint());
      p.executeUpdate();
    }
  }
}
