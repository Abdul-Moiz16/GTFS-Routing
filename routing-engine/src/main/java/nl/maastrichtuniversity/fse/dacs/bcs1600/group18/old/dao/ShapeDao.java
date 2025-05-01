package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.ShapePoint;

public class ShapeDao {
  private final Connection conn;

  public ShapeDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS shapes (" +
          "shape_id           VARCHAR(50)," +
          "shape_pt_lat       DOUBLE," +
          "shape_pt_lon       DOUBLE," +
          "shape_pt_sequence  INT," +
          "shape_dist_traveled DOUBLE," +
          "PRIMARY KEY (shape_id, shape_pt_sequence)" +
        ")"
      );
    }
  }

  public void insertShapePoint(ShapePoint o) throws SQLException {
    String sql = "INSERT INTO shapes VALUES (?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString (1, o.getShapeId());
      p.setDouble (2, o.getLatitude());
      p.setDouble (3, o.getLongitude());
      p.setInt    (4, o.getSequence());
      p.setDouble (5, o.getDistanceTraveled());
      p.executeUpdate();
    }
  }
}
