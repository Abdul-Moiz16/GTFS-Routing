package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend.Layers;

import com.gluonhq.maps.MapLayer;
import com.gluonhq.maps.MapPoint;
import javafx.geometry.Point2D;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polyline;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class RouteLayer extends MapLayer {

    private final List<List<MapPoint>> routePoints = new ArrayList<>();
    private final List<Polyline> polylines = new ArrayList<>();

    public RouteLayer() {
        try {
            InputStream is = getClass().getResourceAsStream("/shapes.geojson");
            if (is == null) {
                throw new RuntimeException("GeoJSON file not found in resources!");
            }

            StringBuilder jsonText = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonText.append(line);
                }
            }

            JSONObject geoJson = new JSONObject(jsonText.toString());
            JSONArray features = geoJson.getJSONArray("features");

            for (int i = 0; i < features.length(); i++) {
                JSONObject feature = features.getJSONObject(i);
                JSONObject geometry = feature.getJSONObject("geometry");

                if ("LineString".equals(geometry.getString("type"))) {
                    JSONArray coordinates = geometry.getJSONArray("coordinates");

                    List<MapPoint> points = new ArrayList<>();
                    for (int j = 0; j < coordinates.length(); j++) {
                        JSONArray coord = coordinates.getJSONArray(j);
                        double lon = coord.getDouble(0);
                        double lat = coord.getDouble(1);
                        points.add(new MapPoint(lat, lon));
                    }

                    routePoints.add(points);

                    Polyline polyline = new Polyline();
                    polyline.setStroke(Color.MEDIUMBLUE);
                    polyline.setOpacity(0.7);
                    polyline.setStrokeWidth(2.0);

                    polylines.add(polyline);
                    getChildren().add(polyline);
                }
            }

            markDirty();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void layoutLayer() {
        for (int i = 0; i < routePoints.size(); i++) {
            List<MapPoint> points = routePoints.get(i);
            Polyline polyline = polylines.get(i);

            List<Double> coords = new ArrayList<>();
            for (MapPoint point : points) {
                Point2D mapCoord = getMapPoint(point.getLatitude(), point.getLongitude());
                coords.add(mapCoord.getX());
                coords.add(mapCoord.getY());
            }

            polyline.getPoints().setAll(coords);
        }
    }
}