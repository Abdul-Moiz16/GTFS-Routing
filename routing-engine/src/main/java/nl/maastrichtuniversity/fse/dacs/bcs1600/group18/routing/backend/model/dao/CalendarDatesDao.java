package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.CalendarDate;

public class CalendarDatesDao implements Dao<CalendarDate, CalendarDate.CalendarDateId> {
    
    protected final DataSource ds;
    
    public CalendarDatesDao(DataSource ds) {
        this.ds = ds;
    }
    
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        Connection connection = ds.getConnection();
        String path = filePath.replace("\\", "/");
        
        String sql = "LOAD DATA LOCAL INFILE '" + path + "' " +
                     "INTO TABLE calendar_dates " +
                     "FIELDS TERMINATED BY ',' " +
                     "ENCLOSED BY '\"' " +
                     "LINES TERMINATED BY '\\n' " +
                     "IGNORE 1 ROWS " + // Skip the header row
                     "(service_id, date, exception_type);";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println("Successfully loaded calendar_dates from file: " + filePath);
        } catch (SQLException e) {
            throw new SQLException("Error loading calendar_dates file: " + e.getMessage(), e);
        }
    }

    @Override
    public CalendarDate findById(CalendarDate.CalendarDateId id) throws SQLException {
        Connection connection = ds.getConnection();
        String sql = "SELECT * FROM calendar_dates WHERE service_id = ? AND date = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id.getServiceId());
            stmt.setDate(2, id.getDate());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new CalendarDate(
                    rs.getString("service_id"),
                    rs.getDate("date"),
                    rs.getInt("exception_type")
                );
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding calendar_date with ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<CalendarDate> findAll() throws SQLException {
        Connection connection = ds.getConnection();
        List<CalendarDate> calendarDates = new ArrayList<>();
        String sql = "SELECT * FROM calendar_dates";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                calendarDates.add(new CalendarDate(
                    rs.getString("service_id"),
                    rs.getDate("date"),
                    rs.getInt("exception_type")
                ));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding all calendar_dates: " + e.getMessage(), e);
        }
        return calendarDates;
    }
    
    public List<CalendarDate> findByServiceId(String serviceId) throws SQLException {
        Connection connection = ds.getConnection();
        List<CalendarDate> calendarDates = new ArrayList<>();
        String sql = "SELECT * FROM calendar_dates WHERE service_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, serviceId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                calendarDates.add(new CalendarDate(
                    rs.getString("service_id"),
                    rs.getDate("date"),
                    rs.getInt("exception_type")
                ));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding calendar_dates with service ID " + serviceId + ": " + e.getMessage(), e);
        }
        return calendarDates;
    }
}