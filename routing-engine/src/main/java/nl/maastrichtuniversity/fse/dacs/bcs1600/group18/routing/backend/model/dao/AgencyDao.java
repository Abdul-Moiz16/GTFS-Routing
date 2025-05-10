package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Agency;

public class AgencyDao implements Dao<Agency, String> {
    
    protected final DataSource ds;
    
    public AgencyDao(DataSource ds) {
        this.ds = ds;
    }
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        Connection connection = ds.getConnection();
        String path=filePath.replace("\\", "/");

        String sql = "LOAD DATA LOCAL INFILE ? " +
                     "INTO TABLE agency " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(agency_id, agency_name, agency_url, agency_timezone, agency_lang, agency_phone, agency_fare_url);";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, path);
            stmt.execute();
            System.out.println("Successfully loaded agency from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading agency file: " + e.getMessage(), e);
        }
    }

    @Override
    public Agency findById(String id) throws SQLException {
        Connection connection = ds.getConnection();
        String sql = "SELECT * FROM agency WHERE agency_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Agency(
                    rs.getString("agency_id"),
                    rs.getString("agency_name"),
                    rs.getString("agency_url"),
                    rs.getString("agency_timezone"),
                    rs.getString("agency_lang"),
                    rs.getString("agency_phone"),
                    rs.getString("agency_fare_url")
                );
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding agency with ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<Agency> findAll() throws SQLException {
        Connection connection = ds.getConnection();
        List<Agency> agencies = new ArrayList<>();
        String sql = "SELECT * FROM agency";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                agencies.add(new Agency(
                    rs.getString("agency_id"),
                    rs.getString("agency_name"),
                    rs.getString("agency_url"),
                    rs.getString("agency_timezone"),
                    rs.getString("agency_lang"),
                    rs.getString("agency_phone"),
                    rs.getString("agency_fare_url")
                ));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding all agencies: " + e.getMessage(), e);
        }
        return agencies;
    }
}