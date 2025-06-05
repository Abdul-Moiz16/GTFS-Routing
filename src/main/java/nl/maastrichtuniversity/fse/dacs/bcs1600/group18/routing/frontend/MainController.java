package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;
import com.gluonhq.maps.MapLayer;
import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;
import com.opencsv.CSVReader;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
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
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.StopDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DataSourceProvider;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend.Layers.StopLayer;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.StopDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;

import javafx.event.ActionEvent;

import java.awt.*;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.sql.SQLException;
import java.util.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MainController implements Initializable {

    private HelsinkiOfflineMapComponent mapComponent = HelsinkiOfflineMapComponent.getInstance();
    private StopDao stopDao = mapComponent.getStopDao();


    double PressCoordX;
    double PressCoordY;
    double ReleaseCoordX;
    double ReleaseCoordY;

    private boolean isRoutingMode = false;
    private Point2D routingStartPoint;
    private Point2D routingEndPoint;
    private MapLayer routingLayer = null;

    @FXML
    private ComboBox<String> fromComboBox;
    @FXML
    private ComboBox<String> toComboBox;

    @FXML
    private void handleSearchClear(ActionEvent event) {
        ComboBox<String> source = (ComboBox<String>) event.getSource();
        source.getSelectionModel().clearSelection();
        source.getEditor().clear();
        map.clearHighlights();
    }

    private final ObservableList<String> allStopNames = FXCollections.observableArrayList();
    private final Map<String, Stop> stopNameToStopMap = new HashMap<>();

    @FXML
    private StackPane mapContainer = new StackPane();


    @FXML
    public void clickCheckPress(MouseEvent event) {
        PressCoordX = event.getX();
        PressCoordY = event.getY();
        System.out.println(PressCoordX + " " + PressCoordY);
    }

    @FXML
    public void clickCheckRelease(MouseEvent event) throws SQLException {
        ReleaseCoordX = event.getX();
        ReleaseCoordY = event.getY();
        if (PressCoordX == ReleaseCoordX && PressCoordY == ReleaseCoordY) {
            getStationOnClick(ReleaseCoordX, ReleaseCoordY);
            System.out.println("Clicked Check Press");
        }
    }

    private HelsinkiOfflineMapComponent map = new HelsinkiOfflineMapComponent();

    private final List<MapLayer> highlightLayers = new ArrayList<>();

    @FXML
    private ChoiceBox<String> LabelsChoiceBox;
    private final String[] labels = {"Routing", "Stop Info", "Heat Map"};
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
    TextArea RouteInfo = new TextArea();

    private void setRouteInfoText(List<Stop> StationsArray) {
        StringBuilder formattedText = new StringBuilder();

        for (int i = 0; i < StationsArray.size(); i++) {
            formattedText.append((i + 1))
                    .append(". ")
                    .append(StationsArray.get(i))
                    .append("\n");
        }

        RouteInfo.setText(formattedText.toString());
    }

    private List<String> selectedStations = new ArrayList<>();

    private void getStationOnClick(double ReleaseCoordX, double ReleaseCoordY) throws SQLException {

        Point2D ClickPoint = mapComponent.pixelToLatLon(ReleaseCoordX, ReleaseCoordY, mapComponent.getCurrentZoom());
        List<Stop> stops = stopDao.findStopsNear(ClickPoint.getX(), ClickPoint.getY(), 100);
        Point2D closestStation;
        if (!stops.isEmpty()) {
            Stop stop1 = stops.get(0);
            closestStation = new Point2D(stop1.getLat(), stop1.getLon());
            System.out.println(stop1.getLat());

            if (stops.getFirst() != null) {
                highlightLayers.clear();
                RouteInfo.clear();
                RouteInfo.setText("");

                mapComponent.centerMap(closestStation.getX(), closestStation.getY());

                Point2D clickMarkMP = HelsinkiOfflineMapComponent.getInstance().pixelToLatLon(ReleaseCoordX, ReleaseCoordY, mapComponent.getCurrentZoom());

                if (isRoutingMode) {
                    if (!selectedStations.contains(stops.getFirst().getStopName())) {
                        selectedStations.add(stops.getFirst().getStopName());

                        //TODO: Find a way to declare a Start and End and that leading to the stops of the route being passed through

                    }

                    if (routingStartPoint == null) {
                        routingStartPoint = closestStation;
                    } else {
                        routingEndPoint = closestStation;

                        final Point2D start = routingStartPoint;
                        final Point2D end = routingEndPoint;

                        routingLayer = new MapLayer() {
                            @Override
                            protected void layoutLayer() {
                                getChildren().clear();

                                if (start == null || end == null) return;

                                Point2D p1 = getMapPoint(start.getX(), start.getY());
                                Point2D p2 = getMapPoint(end.getX(), end.getY());

                                Line routeLine = new Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
                                routeLine.setStroke(Color.ORANGE);
                                routeLine.setStrokeWidth(3);

                                Circle startCircle = new Circle(6, Color.BLUE);
                                Circle endCircle = new Circle(6, Color.GREEN);
                                startCircle.setTranslateX(p1.getX());
                                startCircle.setTranslateY(p1.getY());
                                endCircle.setTranslateX(p2.getX());
                                endCircle.setTranslateY(p2.getY());

                                getChildren().addAll(routeLine, startCircle, endCircle);
                            }
                        };

                        highlightLayers.add(routingLayer);

                        routingStartPoint = null;
                        routingEndPoint = null;
                        selectedStations.clear();
                        RouteInfo.setText("");

                    }

                    return;
                }

                Circle highlight = new Circle(5.5, Color.RED);
                highlight.setStroke(Color.BLACK);
                highlight.setStrokeWidth(1.5);
                Tooltip.install(highlight, new Tooltip(stops.getFirst().getStopName()));

                Circle clickMarker = new Circle(5.5, Color.GRAY);
                clickMarker.setStroke(Color.BLACK);
                clickMarker.setStrokeWidth(1.5);
                Tooltip.install(clickMarker, new Tooltip("Pin"));

                //TODO: Implement setStopInfoText here

                MapLayer highlightLayer = new MapLayer() {
                    @Override
                    protected void layoutLayer() {
                        getChildren().clear();
                        Point2D point = new Point2D(stops.getFirst().getLon(), stops.getFirst().getLat());
                        Point2D clicked = new Point2D(clickMarkMP.getX(), clickMarkMP.getY());

                        highlight.setTranslateX(point.getX());
                        highlight.setTranslateY(point.getY());

                        clickMarker.setTranslateX(clicked.getX());
                        clickMarker.setTranslateY(clicked.getY());

                        Line walk = new Line(clicked.getX(), clicked.getY(), point.getX(), point.getY());

                        getChildren().addAll(walk, highlight, clickMarker);
                    }
                };

                highlightLayers.add(highlightLayer);
            }

        } else {
            System.out.println("No stops found");
        }

    }



    @FXML
    TextArea StopInfo = new TextArea();

    private void setStopInfoText(Stop stop) throws SQLException {
        String[] transpTypeStrings = new String[]{"Tram", "Unknown", "Train", "Bus"};
        String WheelchairBoarding;
        if (stop.getWheelchairBoarding() == 0) {
            WheelchairBoarding = "No Wheelchair Boarding";
        } else {
            WheelchairBoarding = "Wheelchair Boarding";
        }
        StopInfo.setText(stop.getStopName()
                + "\n"
                + transpTypeStrings[Integer.parseInt(stop.getVehicleType())]
                + "\n"
                + WheelchairBoarding);

        //TODO: Perhaps add more information for the stopinfo
        //TODO: If no more information is to be added, increase the font in the main-view.fxml
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        LabelsChoiceBox.getItems().addAll(labels);
        LabelsChoiceBox.setValue("Routing");

        // Initialize route choice box
        routeChoiceBox.getItems().addAll(routeFilters);
        routeChoiceBox.setValue("All");

        routeTime.getChildren().addAll(new Text(routeTimeText));



        mapContainer.getChildren().clear();
        mapContainer.getChildren().add(map);

        map.setStyle("-fx-background-color: transparent;");

        Platform.runLater(() -> {
            map.setMapSize(mapContainer.getWidth(), mapContainer.getHeight());
            initializeStopSearchFields();
        });

        // Bind to container size changes
        mapContainer.widthProperty().addListener((obs, oldVal, newVal) -> {
            map.setMapSize(newVal.doubleValue(), mapContainer.getHeight());
        });

        mapContainer.heightProperty().addListener((obs, oldVal, newVal) -> {
            map.setMapSize(mapContainer.getWidth(), newVal.doubleValue());
        });


    }

    private void initializeStopSearchFields() {

        // Set up ComboBoxes
        setupAutocompleteComboBox(fromComboBox);
        setupAutocompleteComboBox(toComboBox);

        try {
            // Load all stops from database
            HelsinkiOfflineMapComponent stopDaoObject = HelsinkiOfflineMapComponent.getInstance();
            StopDao stopDao = stopDaoObject.getStopDao();
            List<Stop> allStops = stopDao.findAll();
            allStopNames.clear();
            stopNameToStopMap.clear();

            // Populate stop names and mapping
            for (Stop stop : allStops) {
                String stopName = stop.getStopName();
                allStopNames.add(stopName);
                stopNameToStopMap.put(stopName, stop);
            }

            fromComboBox.getEditor().setOnMouseClicked(e -> {
                if (fromComboBox.getSelectionModel().getSelectedItem() != null) {
                    fromComboBox.getSelectionModel().clearSelection();
                    map.clearHighlights();
                }
            });

            toComboBox.getEditor().setOnMouseClicked(e -> {
                if (toComboBox.getSelectionModel().getSelectedItem() != null) {
                    toComboBox.getSelectionModel().clearSelection();
                    map.clearHighlights();
                }
            });


        } catch (SQLException e) {
            System.err.println("Database error" + "Failed to load stops" + e.getMessage());
            e.printStackTrace();
        }
    }


    private void setupAutocompleteComboBox(ComboBox<String> comboBox) {
        // Make the ComboBox editable
        comboBox.setEditable(true);
        comboBox.setItems(FXCollections.observableArrayList(stopNameToStopMap.keySet()));

        // Set the items
        comboBox.setItems(allStopNames);

        // Handle text changes
        comboBox.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isEmpty()) {
                map.clearHighlights();
            }
        });

        // Handle selection
        comboBox.setOnAction(event -> {
            String selected = comboBox.getSelectionModel().getSelectedItem();
            if (selected != null && !selected.isEmpty()) {
                Stop stop = stopNameToStopMap.get(selected);
                if (stop != null) {
                    map.centerMap(stop.getLat(), stop.getLon(), stop.getStopId());
                }
            }
        });
    }

    @FXML
    private void handleStopSearch(ActionEvent event) {
        ComboBox<String> source = (ComboBox<String>) event.getSource();
        String searchText = source.getEditor().getText().trim();

        // Clear previous highlights
        map.clearHighlights();

        if (!searchText.isEmpty()) {
            // Find matching stops
            List<Stop> matches = stopNameToStopMap.values().stream()
                    .filter(stop -> stop.getStopName().toLowerCase().contains(searchText.toLowerCase()))
                    .collect(Collectors.toList());

            if (!matches.isEmpty()) {
                // For single match, select it immediately
                if (matches.size() == 1) {
                    selectStop(matches.get(0));
                }
                // For multiple matches, show in dropdown
                else {
                    ObservableList<String> options = FXCollections.observableArrayList(
                            matches.stream()
                                    .map(Stop::getStopName)
                                    .collect(Collectors.toList())
                    );
                    source.setItems(options);
                    source.show();
                }
            }
        }
    }

    private void selectStop(Stop stop) {
        // Update both ComboBoxes
        fromComboBox.getSelectionModel().select(stop.getStopName());
        toComboBox.getSelectionModel().select(stop.getStopName());

        // Center and highlight
        map.centerMap(stop.getLat(), stop.getLon(), stop.getStopId());

        // Update info display
        updateStopInfo(stop);
    }

    private void updateStopInfo(Stop stop) {
        if (stop != null) {
            StopInfo.setText(stop.getStopName() + "\n"
                    + "Lat: " + stop.getLat() + "\n"
                    + "Lon: " + stop.getLon());
        }
    }
}
