package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;
import com.gluonhq.maps.MapLayer;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.Start;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.StopDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;

import javafx.event.ActionEvent;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MainController implements Initializable {

    private HelsinkiOfflineMapComponent map = new HelsinkiOfflineMapComponent();
    private StopDao stopDao = map.getStopDao();


    double PressCoordX;
    double PressCoordY;
    double ReleaseCoordX;
    double ReleaseCoordY;

    private boolean isRoutingMode = false;
    private Stop routingStartPoint;
    private Stop routingEndPoint;
    private MapLayer routingLayer = null;

    public final String[] walkpoints = {"StartPoint", "EndPoint"};

    private boolean selectedByClick = false;


    @FXML
    private ComboBox<String> fromComboBox;
    @FXML
    private ComboBox<String> toComboBox;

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

    private final List<MapLayer> highlightLayers = new ArrayList<>();

    @FXML
    private ChoiceBox<String> LabelsChoiceBox;
    private final String[] labels = {"Routing", "Stop Info", "Heat Map"};
    public void getLabelSelection(ActionEvent event) {
        System.out.println("getLabelSelection");
        String myLabels = LabelsChoiceBox.getValue();
        isRoutingMode = "Routing".equals(myLabels);
        map.clearRoutingMarkers();
        routingStartPoint = null;
        routingEndPoint   = null;


        map.setIsHeatmapMode("Heat Map".equals(myLabels));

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

        Point2D ClickPoint = map.screenToLatLon(ReleaseCoordX, ReleaseCoordY);
        List<Stop> stops = stopDao.findStopsNear(ClickPoint.getX(), ClickPoint.getY(), 5);
        if (!stops.isEmpty()) {
            Stop stop1 = stops.get(0);
            System.out.println(stop1.getLat());

            if (stops.getFirst() != null) {
                highlightLayers.clear();
                RouteInfo.clear();
                RouteInfo.setText("");

                map.setStartNodeID(stop1.getStopId());

                if (isRoutingMode) {

                    selectedByClick = true;

                    Stop walkPoint1 = new Stop(ClickPoint.getX(), ClickPoint.getY());

                    System.out.println("Is routing mode entered");

                    /* Case 1 – starting fresh or third click: clear & start new */
                    if (routingStartPoint != null && routingEndPoint != null) {
                        System.out.println("Routing mode if 1");
                        map.clearRoutingMarkers();
                        routingStartPoint = routingEndPoint = null;
                        if (!fromComboBox.getValue().equals(null)) {
                            fromComboBox.setValue(stop1.getStopName());
                        }
                        if (!toComboBox.getValue().equals(null)) {
                            toComboBox.setValue(stop1.getStopName());
                        }
                    }

                    /* Case 2 – choose start */
                    if (routingStartPoint == null) {
                        System.out.println("Routing mode if 2");
                        routingStartPoint = walkPoint1;
                        map.setRoutingStartMarker(walkPoint1);
                        fromComboBox.setValue(stop1.getStopName());
                        return;
                    }

                    /* Case 3 – choose end */
                    if (routingEndPoint == null) {
                        System.out.println("Routing mode if 3");
                        routingEndPoint = walkPoint1;
                        map.setRoutingEndMarker(walkPoint1);
                        toComboBox.setValue(stop1.getStopName());
                        selectedByClick = false;
                        return;
                    }


                } else if (map.getIsHeatmapMode()) {

                    System.out.println("Is Heatmap mode entered");

//                    Map<String, Color> colorsMap = map.getAllColors(stop1.getStopId());
//                    for (Map.Entry<String, Color> entry : colorsMap.entrySet()) {
//                        String stopID = entry.getKey();
//                        Color color = entry.getValue();
//
//                        Stop stop = stopDao.findById(stopID);
////                        if (stop != null) {
////                            stop.setColor(color);
////                        } else {
////                            System.err.println("Stop with ID " + stopID + " not found.");
////                        }
//
//
//                    }
                }



//                setStopInfoText(stops.getFirst());
//                Point2D clickLocation = map.screenToLatLon(ReleaseCoordX, ReleaseCoordY);
//
//                Stop walkPoint = new Stop("1", "walkPoint", clickLocation.getX(), clickLocation.getY());
//                map.highlightStop(walkPoint.getStopId());
//                map.refreshMap();



            }

        } else {
            System.out.println("No stops found");
        }

    }



    @FXML
    TextArea StopInfo = new TextArea();

    private String transportationType(int a) {
        if (a == 109) {
            return "Train";
        }
        String[] transpTypeStrings = new String[]{"Tram", "Metro", "", "Bus"};
        return transpTypeStrings[a];
    }

    private void setStopInfoText(Stop stop) throws SQLException {
        String WheelchairBoarding;
        if (stop.getWheelchairBoarding() == 0) {
            WheelchairBoarding = "No Wheelchair \n Boarding";
        } else {
            WheelchairBoarding = "Wheelchair \n Boarding";
        }
        StopInfo.setText(stop.getStopName()
                + "\n"
                // + transportationType(Integer.parseInt(stop.getVehicleType()))
                + "\n"
                + WheelchairBoarding);

        //TODO: Perhaps add more information for the stopinfo
        //TODO: If no more information is to be added, increase the font in the main-view.fxml
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        LabelsChoiceBox.getItems().addAll(labels);
        LabelsChoiceBox.setOnAction(this::getLabelSelection);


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

        try {
            List<Stop> allStops = map.getStopDao().findAll();

            List<String> sortedStopNames = allStops.stream()
                    .map(Stop::getStopName)
                    .sorted(String.CASE_INSENSITIVE_ORDER) // Case-insensitive sort
                    .collect(Collectors.toList());

            allStopNames.setAll(sortedStopNames);

            stopNameToStopMap.clear();
            for (Stop stop : allStops) {
                stopNameToStopMap.put(stop.getStopName(), stop);
            }

//            // Set up ComboBoxes with full list initially
//            ObservableList<String> allStopNames = FXCollections.observableArrayList(stopNameToStopMap.keySet());


            // Setup autocomplete
            setupAutocompleteComboBox(fromComboBox, "from");
            setupAutocompleteComboBox(toComboBox, "to");

        } catch (SQLException e) {
            map.showErrorAlert("Database error", "Failed to load stops", e.getMessage());
        }
    }


    private void setupAutocompleteComboBox(ComboBox<String> comboBox, String highlightType) {
        // Make the ComboBox editable
        comboBox.setEditable(true);

        comboBox.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String stopName, boolean empty) {
                super.updateItem(stopName, empty);

                if (empty || stopName == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(stopName);

                    // Default style
                    setStyle("-fx-background-color: transparent;");

                    // Hover effect
                    setOnMouseEntered(e -> {
                        setStyle("-fx-background-color: #e3f2fd; -fx-text-fill: #1976d2;");
                        highlightStopInDropdown(stopName);
                    });

                    setOnMouseExited(e -> {
                        setStyle("-fx-background-color: transparent; -fx-text-fill: black;");
                        map.clearTemporaryHighlight();
                    });
                }
            }
        });

        // Add listener for text changes
        comboBox.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
                    if (newVal == null || newVal.isEmpty()) {
                        comboBox.setItems(allStopNames);
                        comboBox.hide();
                    } else {
                        if (!selectedByClick) {
                            ObservableList<String> filtered = allStopNames.stream()
                                    .filter(name -> name.toLowerCase().contains(newVal.toLowerCase()))
                                    .collect(Collectors.toCollection(FXCollections::observableArrayList));

                            comboBox.setItems(filtered);

                            if (!filtered.isEmpty()) {
                                comboBox.show();
                            } else {
                                comboBox.hide();
                            }

                        }
                    }
                });

        // Handle selection
        comboBox.setOnAction(event -> {
            String selected = comboBox.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Stop stop = stopNameToStopMap.get(selected);
                if (stop != null) {
                    map.highlightStop(stop.getStopId(), highlightType);
                    map.centerMap(stop.getLat(), stop.getLon(), stop.getStopId(), highlightType);
                }
            }
        });


        comboBox.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (comboBox.isShowing()) {
                event.consume();
            }
        });
    }

    @FXML
    private void handleFromSelection(ActionEvent event) {
        String selectedName = fromComboBox.getSelectionModel().getSelectedItem();
        if (selectedName != null) {
            Stop stop = stopNameToStopMap.get(selectedName);
            if (stop != null) {
                // Specify "from" as the highlight type
                map.centerMap(stop.getLat(), stop.getLon(), stop.getStopId(), "from");
            }
        } else {
            map.clearHighlight("from");
        }
    }

    @FXML
    private void handleToSelection(ActionEvent event) {
        String selectedName = toComboBox.getSelectionModel().getSelectedItem();
        if (selectedName != null) {
            Stop stop = stopNameToStopMap.get(selectedName);
            if (stop != null) {
                // Specify "to" as the highlight type
                map.centerMap(stop.getLat(), stop.getLon(), stop.getStopId(), "to");
            }
        } else {
            map.clearHighlight("to");
        }
    }




    private void highlightStopInDropdown(String stopName) {
        Stop stop = stopNameToStopMap.get(stopName);
        if (stop != null && !map.isPermanentlyHighlighted(stop.getStopId())) {
            map.highlightStopTemporarily(stop.getStopId());
        }
    }


    private void updateStopInfo(Stop stop) {
        if (stop != null) {
            StopInfo.setText(stop.getStopName() + "\n"
                    + "Lat: " + stop.getLat() + "\n"
                    + "Lon: " + stop.getLon());
        }
    }
}
