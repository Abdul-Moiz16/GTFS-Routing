package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

import com.gluonhq.maps.MapPoint;
import com.gluonhq.maps.MapView;
import com.gluonhq.maps.MapLayer;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.Start;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.RoutingEngineService;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend.Layers.RouteLayer;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend.Layers.StopLayer;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    private RoutingEngineService routingEngineService;

    @FXML private ComboBox<Stop> FromSearchBox;
    private StopSearcher stopSearcher;
    private MapView mapView;

    @FXML private ChoiceBox<String> LabelsChoiceBox;
    private final String[] labels = {"No Label", "Unavailable", "Available", "Pin"};

    @FXML private ChoiceBox<String> routeChoiceBox;
    private final String[] routeFilters = {"All", "Bus", "Tram", "Train"};

    @FXML private TextFlow routeTime;
    private final int routeTimeValue = 0;
    private final String routeTimeText = "Route Time: " + routeTimeValue + "m";

    @FXML private StackPane mapContainer;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        LabelsChoiceBox.getItems().addAll(labels);
        LabelsChoiceBox.setOnAction(this::getLabelSelection);
        LabelsChoiceBox.setValue("Labels");

        routeChoiceBox.getItems().addAll(routeFilters);
        routeChoiceBox.setOnAction(this::getRouteFilterSelection);
        routeChoiceBox.setValue("Route Filters");

        routeTime.getChildren().add(new Text(routeTimeText));

        mapView = new MapView();
        mapContainer.getChildren().add(mapView);

        Platform.runLater(() -> {
            mapView.setZoom(10.7);
            MapPoint helsinki = new MapPoint(60.1699, 24.9384);
            mapView.flyTo(0, helsinki, 0.01);

            // Add layers
            //mapView.addLayer(new RouteLayer());
            mapView.addLayer(new StopLayer("/stops.csv"));


            stopSearcher = new StopSearcher("/stops.csv");

            FromSearchBox.setEditable(true);

            FromSearchBox.setConverter(new StringConverter<Stop>() {
                @Override
                public String toString(Stop stop) {
                    return stop == null ? "" : stop.getName();
                }

                @Override
                public Stop fromString(String string) {
                    List<Stop> matches = stopSearcher.search(string);
                    return matches.isEmpty() ? null : matches.get(0);
                }
            });

            FromSearchBox.getEditor().textProperty().addListener((obs, oldVal, newVal) -> {
                List<Stop> matches = stopSearcher.search(newVal);
                FromSearchBox.getItems().setAll(matches);
                FromSearchBox.show();
            });


            FromSearchBox.setOnAction(event -> {
                Stop selected = FromSearchBox.getValue();
                if (selected == null) {
                    System.out.println("Selected stop is null");
                    return;
                }

                System.out.println("Selected stop: " + selected.getName() + " (" + selected.getLatitude() + ", " + selected.getLongitude() + ")");
                centerMapOnStop(selected);
            });
        });
    }

    private void centerMapOnStop(Stop stop) {
        mapView.flyTo(0.5, new MapPoint(stop.getLatitude(), stop.getLongitude()), 0.5);

        Circle highlight = new Circle(5.5, Color.RED);
        highlight.setStroke(Color.BLACK);
        highlight.setStrokeWidth(1.5);
        Tooltip.install(highlight, new Tooltip(stop.getName()));

        MapLayer highlightLayer = new MapLayer() {
            @Override
            protected void layoutLayer() {
                getChildren().clear();
                Point2D point = getMapPoint(stop.getLatitude(), stop.getLongitude());
                highlight.setTranslateX(point.getX());
                highlight.setTranslateY(point.getY());
                getChildren().add(highlight);
            }
        };

        mapView.addLayer(highlightLayer);
    }

    public void getLabelSelection(ActionEvent event) {
        String selectedLabel = LabelsChoiceBox.getValue();
        // Handle label logic here
    }

    public void getRouteFilterSelection(ActionEvent event) {
        String selectedFilter = routeChoiceBox.getValue();
        // Handle route filter logic here
    }

    @FXML
    public void extraInfo(ActionEvent event) throws IOException {
        Stage helpStage = new Stage();
        FXMLLoader loader = new FXMLLoader(Start.class.getResource("extraInfo-view.fxml"));
        Scene scene = new Scene(loader.load(), 404, 240);
        helpStage.setTitle("Extra Information");
        helpStage.setScene(scene);
        helpStage.show();
    }

    @FXML
    public void help(ActionEvent event) throws IOException {
        Stage helpStage = new Stage();
        FXMLLoader loader = new FXMLLoader(Start.class.getResource("help-view.fxml"));
        Scene scene = new Scene(loader.load(), 338, 341);
        helpStage.setTitle("Help Information");
        helpStage.setScene(scene);
        helpStage.show();
    }
    public void setRoutingEngineService(RoutingEngineService routingEngineService) {
        this.routingEngineService = routingEngineService;
        // Now you can use the routing engine service to call backend methods
        // For example, to find routes between stops
    }

}