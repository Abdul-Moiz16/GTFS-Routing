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
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Shape;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.GtfsLoader;

public class ShapeDao implements Dao<Shape, Shape.ShapeId> {
    
    @Override
    public void bulkLoad(String filePath) throws SQLException {
        // Connection connection = DbConnection.getInstance();
        // String path = filePath.replace("\\", "/");
        
        // String sql = "LOAD DATA LOCAL INFILE '" + path + "' " +
        //              "INTO TABLE shapes " +
        //              "FIELDS TERMINATED BY ',' " +
        //              "ENCLOSED BY '\"' " +
        //              "LINES TERMINATED BY '\\n' " +
        //              "IGNORE 1 ROWS " +
        //              "(shape_id, shape_pt_lat, shape_pt_lon, shape_pt_sequence, shape_dist_traveled);";

        // try (Statement stmt = connection.createStatement()) {
        //     stmt.execute(sql);
        // } catch (SQLException e) {
        //     throw new SQLException("Error loading shapes file: " + e.getMessage(), e);
        // }
        try{
            GtfsLoader loader=new GtfsLoader(DbConnection.getInstance());
            loader.load(new File(filePath),"shapes" , Set.of("shape_id","shape_pt_lat","shape_pt_lon","shape_pt_sequence","shape_dist_traveled"));
        }catch(Exception e){
            e.printStackTrace();
        }
    }

    @Override
    public Shape findById(Shape.ShapeId id) throws SQLException {
        Connection connection = DbConnection.getInstance();
        String sql = "SELECT * FROM shapes WHERE shape_id = ? AND shape_pt_sequence = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, id.getShapeId());
            stmt.setInt(2, id.getShapePtSequence());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Shape(
                    rs.getString("shape_id"),
                    rs.getDouble("shape_pt_lat"),
                    rs.getDouble("shape_pt_lon"),
                    rs.getInt("shape_pt_sequence"),
                    rs.getDouble("shape_dist_traveled")
                );
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding shape with ID " + id + ": " + e.getMessage(), e);
        }
        return null;
    }
    
    @Override
    public List<Shape> findAll() throws SQLException {
        Connection connection = DbConnection.getInstance();
        List<Shape> shapes = new ArrayList<>();
        String sql = "SELECT * FROM shapes";
        try (Statement stmt = connection.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                shapes.add(new Shape(
                    rs.getString("shape_id"),
                    rs.getDouble("shape_pt_lat"),
                    rs.getDouble("shape_pt_lon"),
                    rs.getInt("shape_pt_sequence"),
                    rs.getDouble("shape_dist_traveled")
                ));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding all shapes: " + e.getMessage(), e);
        }
        return shapes;
    }
    
    /**
     * Find all shape points for a specific shape ID, ordered by sequence
     */
    public List<Shape> findByShapeId(String shapeId) throws SQLException {
        Connection connection = DbConnection.getInstance();
        List<Shape> shapes = new ArrayList<>();
        String sql = "SELECT * FROM shapes WHERE shape_id = ? ORDER BY shape_pt_sequence";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, shapeId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                shapes.add(new Shape(
                    rs.getString("shape_id"),
                    rs.getDouble("shape_pt_lat"),
                    rs.getDouble("shape_pt_lon"),
                    rs.getInt("shape_pt_sequence"),
                    rs.getDouble("shape_dist_traveled")
                ));
            }
        } catch (SQLException e) {
            throw new SQLException("Error finding shapes with shape_id " + shapeId + ": " + e.getMessage(), e);
        }
        return shapes;
    }
}