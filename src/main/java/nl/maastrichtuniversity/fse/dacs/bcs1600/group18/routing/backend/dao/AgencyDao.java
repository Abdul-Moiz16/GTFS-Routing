package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Agency;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class AgencyDao implements Dao<Agency, String> {
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        // Connection connection = DbConnection.getInstance();
        // String path=filePath.replace("\\", "/");

        // String sql = "LOAD DATA LOCAL INFILE ? " +
        //              "INTO TABLE agency " +
        //              "FIELDS TERMINATED BY ',' " +
        //              "ENCLOSED BY '\"' " +
        //              "LINES TERMINATED BY '\\n' " +
        //              "IGNORE 1 ROWS " + // Skip the header row
        //              "(agency_id, agency_name, agency_url, agency_timezone);";

        // try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        //     stmt.setString(1, path);
        //     stmt.execute();
        // } catch (SQLException e) {
        //     throw new SQLException("Error loading agency file: " + e.getMessage(), e);
        // }
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"agency" , Set.of("agency_id", "agency_name", "agency_url", "agency_timezone"));
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public Agency findById(String id) throws SQLException {
        Connection connection = DbConnection.getInstance();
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
                    rs.getString("agency_lang")
                );
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding agency with ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<Agency> findAll() throws SQLException {
        Connection connection = DbConnection.getInstance();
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
                    rs.getString("agency_lang")
                ));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding all agencies: " + e.getMessage(), e);
        }
        return agencies;
    }
}