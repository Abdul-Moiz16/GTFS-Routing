package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;
import com.gluonhq.maps.MapLayer;
import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;
import com.opencsv.CSVReader;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.RoutingEngine;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.Start;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend.Layers.StopLayer;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    
//    private final StopLayer layerStop = new StopLayer("/stops.csv");
//    MapView mapView = new MapView();

    double PressCoordX;
    double PressCoordY;

    private boolean isRoutingMode = false;
    private MapPoint routingStartPoint;
    private MapPoint routingEndPoint;
    private MapLayer routingLayer = null;

    @FXML
    private StackPane mapContainer = new StackPane();
    private HelsinkiOfflineMapComponent map = new HelsinkiOfflineMapComponent();

    private final List<MapLayer> highlightLayers = new ArrayList<>();

    @FXML
    private ChoiceBox<String> LabelsChoiceBox;
    private final String[] labels = {"Routing", "Unavailable", "Available", "Pin", "Stop Info"};
    public void getLabelSelection(ActionEvent event) {
        String myLabels = LabelsChoiceBox.getValue();
        isRoutingMode = "Routing".equals(myLabels);

        routingStartPoint = null;
        routingEndPoint = null;

        if (routingLayer != null) {
//            mapView.removeLayer(routingLayer);
            routingLayer = null;
        }
    }

    @FXML
    private ChoiceBox<String> routeChoiceBox;
    private final String[] routeFilters = {"All", "Bus", "Tram", "Train"};


    @FXML
    public void extraInfo(ActionEvent event) throws IOException {
        final Stage helpStage = new Stage();
        FXMLLoader fxmlLoader2 = new FXMLLoader(Start.class.getResource("extraInfo-view.fxml"));
        Scene scene = new Scene(fxmlLoader2.load(), 404, 240);
        helpStage.setTitle("Extra Information");
        helpStage.setScene(scene);
        helpStage.show();
    }

    @FXML
    public void help(ActionEvent event) throws IOException {
        final Stage helpStage = new Stage();
        FXMLLoader fxmlLoader3 = new FXMLLoader(Start.class.getResource("help-view.fxml"));
        Scene scene = new Scene(fxmlLoader3.load(), 338, 341);
        helpStage.setTitle("Help Information");
        helpStage.setScene(scene);
        helpStage.show();
    }

    @FXML
    private TextFlow routeTime;
    private final int routeTimeValue = 0;
    private final String routeTimeText = "Route Time: " + routeTimeValue + "m";




    @FXML
    private AnchorPane MainAnchorPane;

    @FXML
    public void clickCheckPress(MouseEvent event) {
        PressCoordX = event.getX();
        PressCoordY = event.getY();
    }

    @FXML
    public void clickCheckRelease(MouseEvent event) throws IOException {
        double ReleaseCoordX = event.getX();
        double ReleaseCoordY = event.getY();
        if (PressCoordX == ReleaseCoordX && PressCoordY == ReleaseCoordY) {
//            getStationOnClick(event, ReleaseCoordX, ReleaseCoordY);
            System.out.println("Clicked Check Press");
        }
    }

//    private void getStationOnClick(MouseEvent event, double ReleaseCoordX, double ReleaseCoordY) throws IOException {
//
//        MapPoint ClickPoint = mapView.getMapPosition(ReleaseCoordX, ReleaseCoordY);
//        List<String[]> rows;
//        String[] Station = new String[4];
//
//        try (Reader reader = new InputStreamReader(getClass().getResourceAsStream("/stops.csv"));
//             CSVReader csvReader = new CSVReader(reader)) {
//
//            rows = csvReader.readAll();
//
//            double minDistance = Double.MAX_VALUE;
//            MapPoint closestStation = null;
//
//            for (int i = 1; i < rows.size(); i++) {
//                String[] parts = rows.get(i);
//                String name = parts[2].replaceAll("\"", "").trim();
//                double lat = Double.parseDouble(parts[4].trim());
//                double lon = Double.parseDouble(parts[5].trim());
//                int transpType = Integer.parseInt(parts[12].trim());
//
//                double distance = Math.sqrt(Math.pow(ClickPoint.getLatitude() - lat, 2) +
//                        Math.pow(ClickPoint.getLongitude() - lon, 2));
//
//                if (distance < minDistance) {
//                    minDistance = distance;
//                    closestStation = new MapPoint(lat, lon);
//                    Station[0] = name;
//                    Station[1] = String.valueOf(lat);
//                    Station[2] = String.valueOf(lon);
//                    Station[3] = String.valueOf(transpType);
//                }
//            }
//
//            if (closestStation != null) {
//                // Clear previous highlights
//                for (MapLayer layer : highlightLayers) {
//                    mapView.removeLayer(layer);
//                }
//                highlightLayers.clear();
//
//                mapView.flyTo(0, closestStation, 1);
//                System.out.println(Station[0]);
//
//                String labelMode = LabelsChoiceBox.getValue();
//                boolean isRoutingMode = "Routing".equals(labelMode);
//                MapPoint clickMarkMP = mapView.getMapPosition(ReleaseCoordX, ReleaseCoordY);
//
//                if (isRoutingMode) {
//                    if (routingStartPoint == null) {
//                        routingStartPoint = closestStation;
//                    } else {
//                        routingEndPoint = closestStation;
//
//                        final MapPoint start = routingStartPoint;
//                        final MapPoint end = routingEndPoint;
//
//                        routingLayer = new MapLayer() {
//                            @Override
//                            protected void layoutLayer() {
//                                getChildren().clear();
//
//                                if (start == null || end == null) return;
//
//                                Point2D p1 = getMapPoint(start.getLatitude(), start.getLongitude());
//                                Point2D p2 = getMapPoint(end.getLatitude(), end.getLongitude());
//
//                                Line routeLine = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
//                                routeLine.setStroke(Color.ORANGE);
//                                routeLine.setStrokeWidth(3);
//
//                                Circle startCircle = new Circle(6, Color.BLUE);
//                                Circle endCircle = new Circle(6, Color.GREEN);
//                                startCircle.setTranslateX(p1.getX());
//                                startCircle.setTranslateY(p1.getY());
//                                endCircle.setTranslateX(p2.getX());
//                                endCircle.setTranslateY(p2.getY());
//
//                                getChildren().addAll(routeLine, startCircle, endCircle);
//                            }
//                        };
//
//                        mapView.addLayer(routingLayer);
//                        highlightLayers.add(routingLayer);
//
//                        routingStartPoint = null;
//                        routingEndPoint = null;
//
//                    }
//                    return;
//                }
//
//                // STOP INFO or other label: red marker + pin + walk line
//                Circle highlight = new Circle(5.5, Color.RED);
//                highlight.setStroke(Color.BLACK);
//                highlight.setStrokeWidth(1.5);
//                Tooltip.install(highlight, new Tooltip(Station[0]));
//
//                Circle clickMarker = new Circle(5.5, Color.GRAY);
//                clickMarker.setStroke(Color.BLACK);
//                clickMarker.setStrokeWidth(1.5);
//                Tooltip.install(clickMarker, new Tooltip("Pin"));
//
//                setStopInfoText(Station[0], Integer.parseInt(Station[3]), "UnavailableInfo");
//
//                MapLayer highlightLayer = new MapLayer() {
//                    @Override
//                    protected void layoutLayer() {
//                        getChildren().clear();
//                        Point2D point = getMapPoint(Double.parseDouble(Station[1]), Double.parseDouble(Station[2]));
//                        Point2D clicked = getMapPoint(clickMarkMP.getLatitude(), clickMarkMP.getLongitude());
//
//                        highlight.setTranslateX(point.getX());
//                        highlight.setTranslateY(point.getY());
//
//                        clickMarker.setTranslateX(clicked.getX());
//                        clickMarker.setTranslateY(clicked.getY());
//
//                        Line walk = new Line(clicked.getX(), clicked.getY(), point.getX(), point.getY());
//
//                        getChildren().addAll(walk, highlight, clickMarker);
//                    }
//                };
//
//                mapView.addLayer(highlightLayer);
//                highlightLayers.add(highlightLayer);
//            }
//
//        } catch (Exception e) {
//            System.err.println("Failed to load bus stops: " + e.getMessage());
//        }
//    }

    @FXML
    TextArea StopInfo = new TextArea();

    private void setStopInfoText(String StationName, int transpType, String Line) {
        String[] transpTypeStrings = new String[]{"Tram", "Unknown", "Train", "Bus"};
        StopInfo.setText(StationName + ":\n" + transpTypeStrings[transpType] + "\n\n" + Line);
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        LabelsChoiceBox.getItems().addAll(labels);
        LabelsChoiceBox.setOnAction(this::getLabelSelection);
        LabelsChoiceBox.setValue("Routing");

        routeChoiceBox.getItems().addAll(routeFilters);
        routeChoiceBox.setValue("All");

        routeTime.getChildren().addAll(new Text(routeTimeText));


        Platform.runLater(() -> {
            map.setMapSize(mapContainer.getWidth(), mapContainer.getHeight());
        });

        // Bind to container size changes
        mapContainer.widthProperty().addListener((obs, oldVal, newVal) -> {
            map.setMapSize(newVal.doubleValue(), mapContainer.getHeight());
        });

        mapContainer.heightProperty().addListener((obs, oldVal, newVal) -> {
            map.setMapSize(mapContainer.getWidth(), newVal.doubleValue());
        });

        mapContainer.getChildren().add(map);

    }
}
