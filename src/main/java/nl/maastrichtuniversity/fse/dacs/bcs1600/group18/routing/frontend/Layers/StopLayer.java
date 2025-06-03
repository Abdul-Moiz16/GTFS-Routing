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
import java.util.List;

public class StopLayer extends MapLayer {

    private final ObservableList<Pair<MapPoint, Node>> stops = FXCollections.observableArrayList();

    public StopLayer(String csvPath) {
        loadBusStopsFromCSV(csvPath);
    }

    private void loadBusStopsFromCSV(String path){
        
        try (Reader reader = new InputStreamReader(getClass().getResourceAsStream(path));
             CSVReader csvReader = new CSVReader(reader)) {

            List<String[]> rows = csvReader.readAll();
            for (int i = 1; i < rows.size(); i++) { // Skip header
                String[] parts = rows.get(i);
                if (parts.length < 6) continue;

                String name = parts[2].replaceAll("\"", "").trim(); // stop_name
                double lat = Double.parseDouble(parts[4].trim());   // stop_lat
                double lon = Double.parseDouble(parts[5].trim());   // stop_lon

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
        } catch (Exception e) {
            System.err.println("Failed to load bus stops: " + e.getMessage());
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