package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GtfsService;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.RoutingService;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend.GraphVisualization;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.Graph;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class RoutingApplication extends Application {

    private TextField fromLatField;
    private TextField fromLonField;
    private TextField toLatField;
    private TextField toLonField;
    private Spinner<Double> walkingSpeedSpinner;
    private TextField timeField;
    private TextArea resultArea;
    private Button loadGtfsButton;
    private Button findRouteButton;
    private Label statusLabel;

    private RoutingService routingService;
    private GtfsService gtfsService;
    private DaoFactory daoFactory;
    private Button visualizeGraphButton;
    private Graph currentGraph;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Setup the UI
        primaryStage.setTitle("Multi-Modal Transit Router");

        try {
            initializeServices();
            createUI(primaryStage);
        } catch (Exception e) {
            showError("Failed to initialize application", e);
            System.exit(1);
        }
    }

    private void initializeServices() throws Exception {
        // Initialize the database connection
        daoFactory = new DaoFactory();
        routingService = new RoutingService(daoFactory);
        gtfsService = new GtfsService(daoFactory);

        // Display initialization success
        System.out.println("Services initialized successfully");
    }

    private void createUI(Stage primaryStage) {
        VBox mainLayout = new VBox(20);
        mainLayout.setPadding(new Insets(20));

        // Database Connection Panel
        TitledPane dataPane = createDataSourcePanel();

        // Route Configuration Panel
        TitledPane routePane = createRouteConfigPanel();

        // Results Panel
        TitledPane resultsPane = createResultsPanel();

        // Add the components to the main layout
        mainLayout.getChildren().addAll(
                dataPane,
                routePane,
                resultsPane);

        // Status bar at bottom
        statusLabel = new Label("Ready");
        statusLabel.setPadding(new Insets(5));
        mainLayout.getChildren().add(statusLabel);

        // Create scene
        ScrollPane scrollPane = new ScrollPane(mainLayout);
        scrollPane.setFitToWidth(true);
        Scene scene = new Scene(scrollPane, 600, 700);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private TitledPane createDataSourcePanel() {
        VBox dataContent = new VBox(10);
        dataContent.setPadding(new Insets(10));

        // GTFS Data Source
        HBox gtfsBox = new HBox(10);
        loadGtfsButton = new Button("Load GTFS Data");
        loadGtfsButton.setOnAction(e -> loadGtfsData());

        gtfsBox.getChildren().addAll(
                new Label("GTFS Data:"),
                loadGtfsButton);

        dataContent.getChildren().add(gtfsBox);

        TitledPane dataPane = new TitledPane("Data Source", dataContent);
        dataPane.setCollapsible(true);
        dataPane.setExpanded(true);

        return dataPane;
    }

    private TitledPane createRouteConfigPanel() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(10));
        grid.setHgap(10);
        grid.setVgap(10);

        // Origin location
        Label fromLabel = new Label("From:");
        grid.add(fromLabel, 0, 0);

        fromLatField = new TextField("50.851368");
        fromLatField.setPromptText("Latitude");
        fromLatField.setPrefWidth(100);
        grid.add(fromLatField, 1, 0);

        fromLonField = new TextField("5.690965");
        fromLonField.setPromptText("Longitude");
        fromLonField.setPrefWidth(100);
        grid.add(fromLonField, 2, 0);

        // Destination location
        Label toLabel = new Label("To:");
        grid.add(toLabel, 0, 1);

        toLatField = new TextField("50.883545");
        toLatField.setPromptText("Latitude");
        toLatField.setPrefWidth(100);
        grid.add(toLatField, 1, 1);

        toLonField = new TextField("5.705886");
        toLonField.setPromptText("Longitude");
        toLonField.setPrefWidth(100);
        grid.add(toLonField, 2, 1);

        // Walking speed
        Label speedLabel = new Label("Walking Speed (km/h):");
        grid.add(speedLabel, 0, 2);

        SpinnerValueFactory<Double> valueFactory = new SpinnerValueFactory.DoubleSpinnerValueFactory(1.0, 10.0, 5.0,
                0.5);
        walkingSpeedSpinner = new Spinner<>(valueFactory);
        walkingSpeedSpinner.setEditable(true);
        grid.add(walkingSpeedSpinner, 1, 2, 2, 1);

        // Departure time
        Label timeLabel = new Label("Departure Time:");
        grid.add(timeLabel, 0, 3);

        timeField = new TextField(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        timeField.setPromptText("HH:MM");
        grid.add(timeField, 1, 3, 2, 1);

        // Find route button
        findRouteButton = new Button("Find Route");
        findRouteButton.setOnAction(e -> findRoute());
        findRouteButton.setPrefWidth(200);
        grid.add(findRouteButton, 1, 4, 2, 1);

        TitledPane routePane = new TitledPane("Route Configuration", grid);
        routePane.setCollapsible(true);
        routePane.setExpanded(true);

        return routePane;
    }

    private TitledPane createResultsPanel() {
        VBox resultsContent = new VBox(10);
        resultsContent.setPadding(new Insets(10));

        Label resultsLabel = new Label("Routing Results:");
        resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setPrefHeight(200);

        visualizeGraphButton = new Button("Visualize Network Graph");
        visualizeGraphButton.setOnAction(e -> showGraphVisualization());
        visualizeGraphButton.setDisable(true); // Initially disabled until a route is found

        resultsContent.getChildren().addAll(resultsLabel, resultArea, visualizeGraphButton);

        TitledPane resultsPane = new TitledPane("Results", resultsContent);
        resultsPane.setCollapsible(true);
        resultsPane.setExpanded(true);

        return resultsPane;
    }

    private void showGraphVisualization() {
        if (currentGraph == null) {
            updateStatus("No graph available to visualize");
            return;
        }

        try {
            updateStatus("Visualizing transit network graph...");

            // Create a new stage for the visualization
            Stage visualizationStage = new Stage();
            visualizationStage.setTitle("Transit Network Visualization");

            // Create and show the graph visualization
            GraphVisualization visualization = new GraphVisualization(currentGraph);
            visualization.showGraph(visualizationStage);

            // If there's a path to highlight, get it and highlight it
            if (routingService.getLatestPath() != null && !routingService.getLatestPath().isEmpty()) {
                visualization.highlightPath(routingService.getLatestPath());
            }

            updateStatus("Graph visualization displayed");
        } catch (Exception e) {
            showError("Failed to visualize graph", e);
        }
    }

    private void loadGtfsData() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open GTFS Zip File");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("GTFS Files", "*.zip"));

            File selectedFile = fileChooser.showOpenDialog(null);
            if (selectedFile != null) {
                updateStatus("Loading GTFS data from " + selectedFile.getName() + "...");
                gtfsService.loadGtfsData(selectedFile.getAbsolutePath());
                updateStatus("GTFS data loaded successfully");
            }
        } catch (Exception e) {
            showError("Failed to load GTFS data", e);
        }
    }

    private void findRoute() {
        try {
            updateStatus("Finding route...");

            // Get coordinates from text fields
            double fromLat = Double.parseDouble(fromLatField.getText());
            double fromLon = Double.parseDouble(fromLonField.getText());
            double toLat = Double.parseDouble(toLatField.getText());
            double toLon = Double.parseDouble(toLonField.getText());

            // Create the required map objects for the RoutingService
            Map<String, Object> routeFrom = new HashMap<>();
            routeFrom.put("lat", fromLat);
            routeFrom.put("lon", fromLon);

            Map<String, Object> to = new HashMap<>();
            to.put("lat", toLat);
            to.put("lon", toLon);

            // Get other parameters
            String startingAt = timeField.getText();
            Double walkingSpeed = walkingSpeedSpinner.getValue();

            // Call the routing service
            Map<String, Object> routeResult = routingService.findRoute(
                    routeFrom, to, startingAt, walkingSpeed);

            if (routeResult == null) {
                updateStatus("No route found");
                resultArea.setText("No route could be calculated with the given parameters.");
                visualizeGraphButton.setDisable(true);
                currentGraph = null;
            } else {
                updateStatus("Route found");
                displayRoute(routeResult);

                // Enable visualization button and store the current graph
                currentGraph = routingService.getLatestGraph();
                visualizeGraphButton.setDisable(false);
            }
        } catch (NumberFormatException e) {
            showError("Invalid coordinate format", e);
        } catch (Exception e) {
            showError("Error calculating route", e);
        }
    }

    private void displayRoute(Map<String, Object> routeResult) {
        // Format and display the route information
        StringBuilder resultText = new StringBuilder();
        resultText.append("Route Information:\n\n");

        // Add general info from the route result
        resultText.append("Nodes: ").append(routeResult.get("nodes")).append("\n");
        resultText.append("Edges: ").append(routeResult.get("edges")).append("\n\n");

        // Display other route details if available
        // This would need to be expanded based on what your routing service returns

        resultArea.setText(resultText.toString());
    }

    private void updateStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(message);
        alert.setContentText(e.getMessage());
        alert.showAndWait();

        // Also update status
        updateStatus("Error: " + message);

        // Log to console
        System.err.println(message + ": " + e.getMessage());
        e.printStackTrace();
    }
}