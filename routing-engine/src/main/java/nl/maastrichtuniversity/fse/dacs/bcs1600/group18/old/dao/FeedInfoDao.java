package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.FeedInfo;

public class FeedInfoDao {
  private final Connection conn;

  public FeedInfoDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS feed_info (" +
          "feed_publisher_name VARCHAR(255)," +
          "feed_publisher_url  VARCHAR(255)," +
          "feed_lang           CHAR(3)," +
          "feed_start_date     DATE," +
          "feed_end_date       DATE," +
          "feed_version        VARCHAR(50)" +
        ")"
      );
    }
  }

  public void insertFeedInfo(FeedInfo o) throws SQLException {
    String sql = "INSERT INTO feed_info VALUES (?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getPublisherName());
      p.setString(2, o.getPublisherUrl());
      p.setString(3, o.getLanguage());
      p.setDate  (4, o.getStartDate());
      p.setDate  (5, o.getEndDate());
      p.setString(6, o.getVersion());
      p.executeUpdate();
    }
  }
}
