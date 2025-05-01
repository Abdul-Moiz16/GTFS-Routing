package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.Translation;

public class TranslationDao {
  private final Connection conn;

  public TranslationDao(Connection conn) {
    this.conn = conn;
  }

  public void createTable() throws SQLException {
    try ( Statement s = conn.createStatement() ) {
      s.executeUpdate(
        "CREATE TABLE IF NOT EXISTS translations (" +
          "table_name      VARCHAR(50)," +
          "field_name      VARCHAR(50)," +
          "language        CHAR(6)," +
          "translation     TEXT," +
          "record_id       VARCHAR(50)," +
          "record_sub_id   VARCHAR(50)," +
          "PRIMARY KEY (table_name, field_name, language, record_id, record_sub_id)" +
        ")"
      );
    }
  }

  public void insertTranslation(Translation o) throws SQLException {
    String sql = "INSERT INTO translations VALUES (?,?,?,?,?,?)";
    try (PreparedStatement p = conn.prepareStatement(sql)) {
      p.setString(1, o.getTableName());
      p.setString(2, o.getFieldName());
      p.setString(3, o.getLanguage());
      p.setString(4, o.getTranslation());
      p.setString(5, o.getRecordId());
      p.setString(6, o.getRecordSubId());
      p.executeUpdate();
    }
  }
}
