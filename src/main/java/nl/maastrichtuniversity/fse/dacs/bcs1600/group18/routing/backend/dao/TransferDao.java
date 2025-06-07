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
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Transfer;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.TransferKey;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class TransferDao implements Dao<Transfer, TransferKey> {

    @Override
    public void bulkLoad(String filePath) throws SQLException {
        // Connection connection = DbConnection.getInstance();
        // String path=filePath.replace("\\", "/");
        // String sql = "LOAD DATA LOCAL INFILE ? " +
        //              "INTO TABLE transfers " +
        //              "FIELDS TERMINATED BY ',' " +
        //              "ENCLOSED BY '\"' " +
        //              "LINES TERMINATED BY '\\n' " +
        //              "IGNORE 1 ROWS " + // Skip the header row
        //              "(from_stop_id, to_stop_id, transfer_type, min_transfer_time);";

        // try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        //     stmt.setString(1, path);
        //     stmt.execute();
        // } catch (SQLException e) {
        //     throw new SQLException("Error loading stops transfers: " + e.getMessage(), e);
        // }
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"transfers" , Set.of("from_stop_id","to_stop_id","transfer_type","min_transfer_time"));
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public Transfer findById(TransferKey id) throws SQLException{
        Connection connection = DbConnection.getInstance();
        String sql = "SELECT * FROM transfers WHERE (from_stop_id, to_stop_id) = (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id.getFromStopId());
            stmt.setString(2, id.getToStopId());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Transfer(
                    rs.getString("from_stop_id"),
                    rs.getString("to_stop_id"),
                    rs.getInt("min_transfer_time")
                );
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding transfer with ID "+id+" : " + e.getMessage(), e);
        }
        return null;

    }

    @Override
    public List<Transfer> findAll() throws SQLException{
        Connection connection = DbConnection.getInstance();
        List<Transfer> transfers = new ArrayList<>();
        String sql = "SELECT * FROM transfers";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                transfers.add(new Transfer(
                    rs.getString("from_stop_id"),
                    rs.getString("to_stop_id"),
                    rs.getInt("min_transfer_time")
                ));
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding all transfers: " + e.getMessage(), e);
        }
        return transfers;

    }
}
