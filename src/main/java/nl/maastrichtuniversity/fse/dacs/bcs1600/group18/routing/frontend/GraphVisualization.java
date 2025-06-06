package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;

import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.enums.RouteType;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.ConnectionEdge;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.Graph;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.RouteInfo;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.StopNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GraphVisualization {
    
    private static final double CANVAS_WIDTH = 1000;
    private static final double CANVAS_HEIGHT = 800;
    private static final double NODE_RADIUS = 5;
    private static final double SCALE_FACTOR = 1000.0; // Adjust based on coordinate scale

    private final Graph graph;
    private final Pane graphPane;
    private double minLat = Double.MAX_VALUE;
    private double maxLat = Double.MIN_VALUE;
    private double minLon = Double.MAX_VALUE;
    private double maxLon = Double.MIN_VALUE;
    private Map<Integer, Circle> nodeCircles = new HashMap<>();

    public GraphVisualization(Graph graph) {
        this.graph = graph;
        this.graphPane = new Pane();
        graphPane.setPrefSize(CANVAS_WIDTH, CANVAS_HEIGHT);
    }

    public void showGraph(Stage stage) {
        calculateBoundaries();
        drawNodes();
        drawEdges();

        BorderPane root = new BorderPane();
        ScrollPane scrollPane = new ScrollPane(graphPane);
        scrollPane.setPannable(true);
        
        VBox infoBox = new VBox(5);
        infoBox.getChildren().addAll(
            new Label("Nodes: " + graph.getNodeCount()),
            new Label("Edges: " + graph.getEdgeCount())
        );
        
        root.setCenter(scrollPane);
        root.setBottom(infoBox);
        
        Scene scene = new Scene(root, CANVAS_WIDTH, CANVAS_HEIGHT);
        
        // Add zoom functionality
        Group zoomGroup = new Group(graphPane);
        scrollPane.setContent(zoomGroup);
        
        scene.setOnScroll(event -> {
            double zoomFactor = 1.05;
            double deltaY = event.getDeltaY();
            
            if (deltaY < 0) {
                zoomFactor = 0.95;
            }
            
            zoomGroup.setScaleX(zoomGroup.getScaleX() * zoomFactor);
            zoomGroup.setScaleY(zoomGroup.getScaleY() * zoomFactor);
            event.consume();
        });
        
        stage.setTitle("Transit Network Graph Visualization");
        stage.setScene(scene);
        stage.show();
    }

    private void calculateBoundaries() {
        for (StopNode node : graph.getNodesList()) {
            minLat = Math.min(minLat, node.getLatitude());
            maxLat = Math.max(maxLat, node.getLatitude());
            minLon = Math.min(minLon, node.getLongitude());
            maxLon = Math.max(maxLon, node.getLongitude());
        }
    }

    private void drawNodes() {
        for (StopNode node : graph.getNodesList()) {
            double x = mapLongitudeToX(node.getLongitude());
            double y = mapLatitudeToY(node.getLatitude());
            
            Circle circle = new Circle(x, y, NODE_RADIUS);
            
            // Color start and end nodes differently
            if (node.getId() == -1) {
                circle.setFill(Color.GREEN);
                circle.setRadius(NODE_RADIUS * 2);
            } else if (node.getId() == -2) {
                circle.setFill(Color.RED);
                circle.setRadius(NODE_RADIUS * 2);
            } else {
                circle.setFill(Color.BLUE);
            }
            
            // Add tooltip with node information
            Tooltip tooltip = new Tooltip(
                "ID: " + node.getId() + "\n" +
                "Name: " + node.getName() + "\n" +
                "Lat: " + node.getLatitude() + "\n" +
                "Lon: " + node.getLongitude()
            );
            
            // JavaFX requires that tooltips be installed on the JavaFX application thread
            Platform.runLater(() -> Tooltip.install(circle, tooltip));
            
            nodeCircles.put(node.getId(), circle);
            graphPane.getChildren().add(circle);
        }
    }

    private void drawEdges() {
        Map<Integer, List<ConnectionEdge>> edges = graph.getConnectionEdges();
        
        for (Map.Entry<Integer, List<ConnectionEdge>> entry : edges.entrySet()) {
            int fromId = entry.getKey();
            Circle fromCircle = nodeCircles.get(fromId);
            
            if (fromCircle != null) {
                for (ConnectionEdge edge : entry.getValue()) {
                    Circle toCircle = nodeCircles.get(edge.getToStopId());
                    
                    if (toCircle != null) {
                        Line line = new Line(
                            fromCircle.getCenterX(), 
                            fromCircle.getCenterY(),
                            toCircle.getCenterX(), 
                            toCircle.getCenterY()
                        );
                        
                        // Set line style based on mode
                        RouteType mode = edge.getMode();
                        if (mode.equals(RouteType.WALK)) {
                            line.setStroke(Color.ORANGE);
                            line.getStrokeDashArray().addAll(5d, 5d);
                        } else if (mode.equals(RouteType.TRANSIT)) {
                            line.setStroke(Color.DARKBLUE);
                        } else {
                            line.setStroke(Color.GRAY);
                        }
                        
                        // Add tooltip with edge information
                        Tooltip tooltip = new Tooltip(
                            "From: " + edge.getFromStopId() + "\n" +
                            "To: " + edge.getToStopId() + "\n" +
                            "Distance: " + edge.getDistance() + "\n" +
                            "Mode: " + edge.getMode()
                        );
                        
                        Platform.runLater(() -> Tooltip.install(line, tooltip));
                        
                        graphPane.getChildren().add(line);
                    }
                }
            }
        }
    }

    private double mapLongitudeToX(double longitude) {
        return ((longitude - minLon) / (maxLon - minLon)) * (CANVAS_WIDTH - 50) + 25;
    }

    private double mapLatitudeToY(double latitude) {
        // Invert Y-axis since geographic coordinates go from bottom to top
        return CANVAS_HEIGHT - (((latitude - minLat) / (maxLat - minLat)) * (CANVAS_HEIGHT - 50) + 25);
    }
    
    // Method to highlight a path through the graph
    public void highlightPath(List<Integer> path) {
        // Reset all nodes to their original colors
        for (Circle circle : nodeCircles.values()) {
            circle.setFill(Color.BLUE);
            circle.setRadius(NODE_RADIUS);
        }
        
        // Highlight nodes in the path
        for (Integer nodeId : path) {
            Circle circle = nodeCircles.get(nodeId);
            if (circle != null) {
                circle.setFill(Color.YELLOW);
                circle.setRadius(NODE_RADIUS * 1.5);
            }
        }
        
        // Highlight edges in the path
        for (int i = 0; i < path.size() - 1; i++) {
            int fromId = path.get(i);
            int toId = path.get(i + 1);
            
            List<ConnectionEdge> edges = graph.getConnectionEdges().get(fromId);
            if (edges != null) {
                for (ConnectionEdge edge : edges) {
                    if (edge.getToStopId() == toId) {
                        // Create a highlighted line for this path segment
                        Circle fromCircle = nodeCircles.get(fromId);
                        Circle toCircle = nodeCircles.get(toId);
                        
                        if (fromCircle != null && toCircle != null) {
                            Line highlightLine = new Line(
                                fromCircle.getCenterX(), 
                                fromCircle.getCenterY(),
                                toCircle.getCenterX(), 
                                toCircle.getCenterY()
                            );
                            highlightLine.setStroke(Color.YELLOW);
                            highlightLine.setStrokeWidth(3);
                            graphPane.getChildren().add(highlightLine);
                        }
                        break;
                    }
                }
            }
        }
    }
}