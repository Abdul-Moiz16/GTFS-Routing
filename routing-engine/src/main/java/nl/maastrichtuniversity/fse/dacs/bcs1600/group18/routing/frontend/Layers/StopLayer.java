package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend.Layers;

import com.gluonhq.maps.MapLayer;
import com.gluonhq.maps.MapPoint;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Pair;
import com.opencsv.CSVReader;

import java.io.InputStreamReader;
import java.io.Reader;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class StopLayer extends MapLayer {

    private final Connection conn;

    private final ObservableList<Pair<MapPoint, Node>> stops = FXCollections.observableArrayList();

    public StopLayer(Connection conn) {
        this.conn = conn;
        loadBusStopsFromDB();
    }

    private void loadBusStopsFromDB() {
        String query = """
            SELECT stop_name, stop_lat, stop_lon 
            FROM stops
            WHERE stop_lat IS NOT NULL AND stop_lon IS NOT NULL
            """;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String name = rs.getString("stop_name");
                double lat = rs.getDouble("stop_lat");
                double lon = rs.getDouble("stop_lon");

                MapPoint stopPoint = new MapPoint(lat, lon);
                Circle marker = new Circle(3.5, Color.DEEPSKYBLUE);
                marker.setOpacity(0.7);
                marker.setStroke(Color.BLACK);
                marker.setStrokeWidth(1.0);
                Tooltip.install(marker, new Tooltip(name));

                stops.add(new Pair<>(stopPoint, marker));
                getChildren().add(marker);
            }
            this.markDirty();
        } catch (SQLException e) {
            System.err.println("Database error loading stops: " + e.getMessage());
        }
    }

    @Override
    protected void layoutLayer() {
        for (Pair<MapPoint, Node> stop : stops) {
            MapPoint point = stop.getKey();
            Node icon = stop.getValue();
            Point2D mapPoint = getMapPoint(point.getLatitude(), point.getLongitude());
            icon.setTranslateX(mapPoint.getX());
            icon.setTranslateY(mapPoint.getY());
            icon.setVisible(true);
        }
    }
}