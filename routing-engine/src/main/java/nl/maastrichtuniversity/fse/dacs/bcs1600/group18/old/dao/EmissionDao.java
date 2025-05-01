package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Emission;

public class EmissionDao {
  private final Connection conn;

  public EmissionDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS emissions (" +
          "route_id                  VARCHAR(50)," +
          "agency_id                 VARCHAR(50)," +
          "route_short_name          VARCHAR(100)," +
          "type                       VARCHAR(50)," +
          "avg_co2_per_vehicle_per_km DOUBLE," +
          "avg_passenger_count        DOUBLE," +
          "FOREIGN KEY (route_id) REFERENCES routes(route_id)," +
          "FOREIGN KEY (agency_id) REFERENCES agency(agency_id)" +
        ")"
      );
    }
  }

  public void insertEmission(Emission o) throws SQLException {
    String sql = "INSERT INTO emissions VALUES (?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString (1, o.getRouteId());
      p.setString (2, o.getAgencyId());
      p.setString (3, o.getRouteShortName());
      p.setString (4, o.getType());
      p.setDouble (5, o.getAvgCO2PerVehiclePerKm());
      p.setDouble (6, o.getAvgPassengerCount());
      p.executeUpdate();
    }
  }
}
