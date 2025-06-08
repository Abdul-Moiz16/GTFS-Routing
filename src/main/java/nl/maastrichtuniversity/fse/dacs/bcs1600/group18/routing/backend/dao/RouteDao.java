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

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Route;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class RouteDao implements Dao<Route,String> {

    @Override
    public void bulkLoad(String filePath) throws SQLException {
        // Connection connection = DbConnection.getInstance();
        // String path=filePath.replace("\\", "/");
        // String sql = "LOAD DATA LOCAL INFILE ? " +
        //              "INTO TABLE routes " +
        //              "FIELDS TERMINATED BY ',' " +
        //              "ENCLOSED BY '\"' " +
        //              "LINES TERMINATED BY '\\n' " +
        //              "IGNORE 1 ROWS " + // Skip the header row
        //              "(route_id, agency_id, route_short_name, route_long_name, route_type);";

        // try (PreparedStatement stmt = connection.prepareStatement(sql)) {
        //     stmt.setString(1, path);
        //     stmt.execute();
        // } catch (SQLException e) {
        //     throw new SQLException("Error loading routes file: " + e.getMessage(), e);
        // }
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"routes" , Set.of("route_id", "agency_id", "route_short_name", "route_long_name", "route_type"));
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public Route findById(String id) throws SQLException {
        Connection connection = DbConnection.getInstance();
                String sql = "SELECT * FROM stops WHERE route_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Route(
                    rs.getString("route_id"),
                    rs.getString("agency_id"),
                    rs.getString("route_short_name"),
                    rs.getString("route_long_name")
                );
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding route with ID "+id+" : " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<Route> findAll() throws SQLException {
        Connection connection = DbConnection.getInstance();
        List<Route> routes = new ArrayList<>();
        String sql = "SELECT * FROM routes";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                routes.add(new Route(
                    rs.getString("route_id"),
                    rs.getString("agency_id"),
                    rs.getString("route_short_name"),
                    rs.getString("route_long_name")
                ));
            }
        }catch (SQLException e) {
            throw new SQLException("Error finding all routes: " + e.getMessage(), e);
        }
        return routes;
    }

    
}
