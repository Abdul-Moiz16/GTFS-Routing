package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;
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
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.Start;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.StopDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.RoutingService;
import javafx.event.ActionEvent;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class MainController implements Initializable {

    private HelsinkiOfflineMapComponent map = new HelsinkiOfflineMapComponent();
    private StopDao stopDao = map.getStopDao();


    double PressCoordX;
    double PressCoordY;
    double ReleaseCoordX;
    double ReleaseCoordY;

    public boolean isRoutingMode = false;
    public boolean isHeatMapMode = false;
    public boolean isStopInfoMode = false;

    private Stop routingStartPoint;
    private Stop routingEndPoint;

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

    @FXML
    private ChoiceBox<String> LabelsChoiceBox;
    private final String[] labels = {"Routing", "Stop info", "Heat Map"};
    public void getLabelSelection(ActionEvent event) {
        System.out.println("getLabelSelection");
        String myLabels = LabelsChoiceBox.getValue();

        isRoutingMode="Routing".equals(myLabels);
        map.setIsRoutingMode(isRoutingMode);
        if(isRoutingMode) {
            map.setHeatMapRendered(false);
        }

        isStopInfoMode="Stop info".equals(myLabels);
        map.setStopInfoMode(isStopInfoMode);
        if(isStopInfoMode) {
            map.setHeatMapRendered(false);
            map.setRouteMapRendered(false);
        }

        isHeatMapMode="Heat Map".equals(myLabels);
        map.setIsHeatmapMode(isHeatMapMode);
        if(isHeatMapMode) {
            map.setRouteMapRendered(false);
        }


        System.out.println("RoutingMode = " + isRoutingMode + "\n" +
                "HeatMap Mode = " + isHeatMapMode + "\n" +
                "RouteMapRendered = " + map.getRouteMapRendered() + "\n" +
                "HeatMapRendered = " + map.getHeatMapRendered());

        map.clearRoutingMarkers();
        routingStartPoint = null;
        routingEndPoint   = null;


        map.refreshMarkers();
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
    private Label routeTime;
    private double routeTimeValue = 0;




    @FXML
    private AnchorPane MainAnchorPane;


    @FXML
    TextArea RouteInfo = new TextArea();

    private void setRouteInfoText(List<Map<String, Object>> response) throws SQLException {
        StringBuilder formattedText = new StringBuilder();
    
        List<Stop> journeyStops = new ArrayList<>();
        for (int i = 0; i < response.size(); i++) {
            Map<String, Object> currentJourney = response.get(i);

            Map<String, Object> to = (Map<String, Object>) currentJourney.get("to");
            double lat = (double) to.get("lat");
            double lon = (double) to.get("lon");
    

                List<Stop> destinationStops = stopDao.findStopsNear(lat, lon, 1);
                Stop destinationStop = destinationStops.get(0);
                System.out.println(destinationStop.getStopName());
                journeyStops.add(destinationStop);

        }

        map.setJourneyStops(journeyStops);
        for (int i = 0; i < journeyStops.size(); i++) {
            String stopName=journeyStops.get(i).getStopName();
            formattedText.append((i + 1))
                    .append(". ")
                    .append(stopName)
                    .append("\n");
        }
    
        RouteInfo.setText(formattedText.toString());
    }


    private void getStationOnClick(double ReleaseCoordX, double ReleaseCoordY) throws SQLException {
        RoutingService routingService=new RoutingService(new DaoFactory());

        Point2D ClickPoint = map.screenToLatLon(ReleaseCoordX, ReleaseCoordY);
        Stop walkPoint1 = new Stop("-1","Start Point",ClickPoint.getX(), ClickPoint.getY(),-1);

        if (isRoutingMode && !map.getRouteMapRendered()) {

            if (routingStartPoint != null && routingEndPoint != null) {
                        System.out.println("Routing mode if 1");
                        map.clearRoutingMarkers();
                        selectedByClick = true;
                        routingStartPoint = routingEndPoint = null;
            }

            if (routingStartPoint == null) {
                        System.out.println("Routing mode if 2");
                        routingStartPoint = walkPoint1;
                        return;
            }

            if (routingEndPoint == null) {
                        System.out.println("Routing mode if 3");
                        routingEndPoint = walkPoint1;
                        selectedByClick = false;
                Map<String,Double> routeFrom= Map.of("lat", routingStartPoint.getLat(), "lon", routingStartPoint.getLon());
                Map<String,Double> to= Map.of("lat", routingEndPoint.getLat(), "lon", routingEndPoint.getLon());
                System.out.println("lat "+String.valueOf(routingStartPoint.getLat())+ " lon "+ String.valueOf(routingStartPoint.getLon()));
                System.out.println("lat "+String.valueOf(routingEndPoint.getLat())+ " lon "+ String.valueOf(routingEndPoint.getLon()));
                
                try {
                    List<Map<String, Object>> response = routingService.findRoute(routeFrom,to,"11:00",5.0);
                    System.out.println(response);
                    displayRouteInfo(response);
                    map.refreshMap();
                    map.setRouteMapRendered(true);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

        }else if(isHeatMapMode) {
            System.out.println("Is Heatmap mode entered");

            map.setSTARTPOINT(walkPoint1);
            System.out.println("Start point set");

            map.getAllColors();
            map.refreshMap();
            map.setHeatMapRendered(true);
            System.out.println("Heatmap colors filled");
            if(map.heatmapColors==null)
                System.out.println("Heatmap colors not filled");

        }else if(isStopInfoMode){
            Stop stop=stopDao.findStopsNear(ClickPoint.getX(), ClickPoint.getY(), 1).getFirst();
            setStopInfoText(stop);
        }
        

    }

    @FXML
    Button ClearButton = new Button();
    public void clearMap(ActionEvent e) {
        if(map.getRouteMapRendered()) {
            //TODO
            //method to remove existing highlights
            map.clearAllHighlights();
        } else if(map.getHeatMapRendered()) {
            //TODO
            //method to remove existing heat map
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
        
        StopInfo.setText(stop.getStopName());

        //TODO: Perhaps add more information for the stopinfo
        //TODO: If no more information is to be added, increase the font in the main-view.fxml
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        LabelsChoiceBox.getItems().addAll(labels);
        LabelsChoiceBox.setOnAction(this::getLabelSelection);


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
                });

        // Handle selection
        comboBox.setOnAction(event -> {
            String selected = comboBox.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Stop stop = stopNameToStopMap.get(selected);
                if (stop != null) {
                    map.highlightStop(stop.getStopId());
                    map.centerMap(stop.getLat(), stop.getLon(), stop.getStopId());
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
                map.centerMap(stop.getLat(), stop.getLon(), stop.getStopId());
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
                map.centerMap(stop.getLat(), stop.getLon(), stop.getStopId());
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

    private void displayRouteInfo(List<Map<String, Object>> response) throws SQLException {
        setRouteInfoText(response);
        routeTimeValue = 0;
        for (int i = 0; i < response.size(); i++) {
            Map<String, Object> currentJourney = response.get(i);
            routeTimeValue = routeTimeValue + (double) currentJourney.get("duration");
        }


        routeTime.setText("Route Time: " + Math.round(routeTimeValue) + "m");
    }


}
