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
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Calendar;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class CalendarDao implements Dao<Calendar, String> {
    
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        // Connection connection = DbConnection.getInstance();
        // String path = filePath.replace("\\", "/");
        
        // String sql = "LOAD DATA LOCAL INFILE '" + path + "' " +
        //              "INTO TABLE calendar " +
        //              "FIELDS TERMINATED BY ',' " +
        //              "ENCLOSED BY '\"' " +
        //              "LINES TERMINATED BY '\\n' " +
        //              "IGNORE 1 ROWS " + // Skip the header row
        //              "(service_id, monday, tuesday, wednesday, thursday, friday, saturday, sunday, start_date, end_date);";

        // try (Statement stmt = connection.createStatement()) {
        //     stmt.execute(sql);
        // } catch (SQLException e) {
        //     throw new SQLException("Error loading calendar file: " + e.getMessage(), e);
        // }
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"calendar" , Set.of("service_id","monday","tuesday","wednesday","thursday","friday","saturday","sunday","start_date","end_date"));
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public Calendar findById(String id) throws SQLException {
        Connection connection = DbConnection.getInstance();
        String sql = "SELECT * FROM calendar WHERE service_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Calendar(
                    rs.getString("service_id"),
                    rs.getInt("monday"),
                    rs.getInt("tuesday"),
                    rs.getInt("wednesday"),
                    rs.getInt("thursday"),
                    rs.getInt("friday"),
                    rs.getInt("saturday"),
                    rs.getInt("sunday"),
                    rs.getDate("start_date"),
                    rs.getDate("end_date")
                );
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding calendar with ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<Calendar> findAll() throws SQLException {
        Connection connection = DbConnection.getInstance();
        List<Calendar> calendars = new ArrayList<>();
        String sql = "SELECT * FROM calendar";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                calendars.add(new Calendar(
                    rs.getString("service_id"),
                    rs.getInt("monday"),
                    rs.getInt("tuesday"),
                    rs.getInt("wednesday"),
                    rs.getInt("thursday"),
                    rs.getInt("friday"),
                    rs.getInt("saturday"),
                    rs.getInt("sunday"),
                    rs.getDate("start_date"),
                    rs.getDate("end_date")
                ));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding all calendars: " + e.getMessage(), e);
        }
        return calendars;
    }
}