package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;


import javafx.geometry.Point2D;
import javafx.scene.control.Alert;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

import java.sql.SQLException;
import java.util.*;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.io.File;

import javafx.scene.shape.Line;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.algorithms.HeatMapBuilder;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.StopDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;


public class HelsinkiOfflineMapComponent extends StackPane {

    private static HelsinkiOfflineMapComponent instance;

    private static final String TILE_DIRECTORY = "FinalHelsinkiTiles";
    private static final int TILE_SIZE = 256;
    private static final int MIN_ZOOM = 10;
    private static final int MAX_ZOOM = 14;

    // Helsinki center coordinates
    private static final double CENTER_LAT = 60.1699;
    private static final double CENTER_LON = 24.9384;
    private static final int INITIAL_ZOOM = 12;

    private final Pane mapPane = new Pane();
    private final Map<String, Image> tileImageCache = new HashMap<>();
    private final Map<String, ImageView> tileViewCache = new HashMap<>();


    private final Map<String, Circle> stopMarkers = new HashMap<>();
    public Map<String, Color> heatmapColors = new HashMap<>();
    private final List<String> stopHighlights = new ArrayList<>();
    private String temporaryHighlightId = null;

    private double currentZoom = INITIAL_ZOOM;
    public double getCurrentZoom() { return currentZoom; }
    private double translateX = 0;
    private double translateY = 0;
    private double mapWidth = 500;
    private double mapHeight = 500;

    private StopDao stopDao;
    private DaoFactory daoFactory;

    private HeatMapBuilder heatMapBuilder;

    private final Set<String> PROTECTED_CIRCLE_IDS = Set.of("id1", "id2", "id3");
    public Set<String> getProtectedCircleIds() { return PROTECTED_CIRCLE_IDS; }

    public boolean isRoutingMode = false;
    public boolean getIsRoutingMode() { return isRoutingMode; }
    public void setIsRoutingMode( boolean isRoutingMode ) { this.isRoutingMode = isRoutingMode; }

    public boolean isStopInfoMode = false;
    public boolean getIsStopInfoMode() { return isStopInfoMode; }
    public void setStopInfoMode( boolean isStopInfoMode ) { this.isStopInfoMode = isStopInfoMode; }

    public boolean isHeatMapMode = false;
    public boolean getIsHeatmapMode() { return isHeatMapMode; }
    public void setIsHeatmapMode( boolean isHeatMapMode ) { this.isHeatMapMode = isHeatMapMode; }


    public boolean heatMapRendered = false;
    public boolean getHeatMapRendered() { return heatMapRendered; }
    public void setHeatMapRendered( boolean heatMapRendered ) { this.heatMapRendered = heatMapRendered; }

    public boolean routeMapRendered = false;
    public boolean getRouteMapRendered() { return routeMapRendered; }
    public void setRouteMapRendered( boolean routeMapRendered ) { this.routeMapRendered = routeMapRendered; }

    List<Stop> journeyStops = new ArrayList<>();
    public void setJourneyStops(List<Stop> journeyStops) {
        this.journeyStops = journeyStops;
    }

    // --- inside class, together with the other fields
    /* ── Routing pins ─────────────────────────────────────────────── */
    private Circle routingStartMarker;
    private Circle routingEndMarker;
    private Stop   routingStartStop;
    private Stop   routingEndStop;

    private Stop STARTPOINT;
    public Stop getSTARTPOINT() { return STARTPOINT; }
    public void setSTARTPOINT(Stop stop) { this.STARTPOINT = stop; }

    int DEFAULT_MARKER_RADIUS = 4;


    public static HelsinkiOfflineMapComponent getInstance() {
        if (instance == null) {
            instance = new HelsinkiOfflineMapComponent();
        }
        return instance;
    }

    public StopDao getStopDao() {
        return this.stopDao;
    }


    public HelsinkiOfflineMapComponent() {
        System.out.println("Testing Constructor");
        this.setStyle("-fx-background-color: transparent;");
        this.getChildren().add(mapPane);

        System.out.println("Testing adding mapPane");
        this.setPickOnBounds(false);  // Makes the StackPane ignore mouse events
        mapPane.setPickOnBounds(true); // Lets the mapPane handle mouse events

        System.out.println("Testing 3");
        this.setPrefSize(600, 600);
        mapPane.setPrefSize(this.getPrefWidth(), this.getPrefHeight());

        System.out.println("Testing 4");
        // Initialize database connection
        try {
            daoFactory = new DaoFactory();
            System.out.println("Testing 4.1");
            stopDao = daoFactory.getStopDao();
            System.out.println("Testing 4.2");
            heatMapBuilder = new HeatMapBuilder(daoFactory);
            System.out.println("Testing 4.3");
        } catch (Exception e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Testing 5");
        setupMouseControls(this);
        centerMap(CENTER_LAT, CENTER_LON);

        System.out.println("Testing 6");
        refreshMap();
    }

    public void centerMap(double lat, double lon, String stopId) {
        Point2D centerPoint = latLonToPixel(lat, lon, currentZoom);
        translateX = -centerPoint.getX() + mapWidth / 2;
        translateY = -centerPoint.getY() + mapHeight / 2;

        if (stopId != null) {
            highlightStop(stopId);
        }

        refreshMap();
    }

    public void centerMap(double lat, double lon) {
        centerMap(lat, lon, null);
    }

    public Point2D latLonToPixel(double lat, double lon, double zoom) {
        double scale = Math.pow(2, zoom);
        double sinLat = Math.sin(Math.toRadians(lat));

        double x = (lon + 180) / 360 * scale * TILE_SIZE;
        double y = (0.5 - Math.log((1 + sinLat) / (1 - sinLat)) / (4 * Math.PI)) * scale * TILE_SIZE;

        return new Point2D(x, y);
    }

    public Point2D pixelToLatLon(double x, double y, double zoom) {
        double scale = Math.pow(2, zoom);
        double lon = (x / (TILE_SIZE * scale)) * 360 - 180;

        double latRad = Math.atan(Math.sinh(Math.PI * (1 - 2 * y / (TILE_SIZE * scale))));
        double lat = Math.toDegrees(latRad);

        return new Point2D(lat, lon);
    }

    private void setupMouseControls(Pane root) {
        final double[] dragStartX = {0};
        final double[] dragStartY = {0};

        root.setPickOnBounds(true);

        root.setOnMousePressed(event -> {
            dragStartX[0] = event.getX();
            dragStartY[0] = event.getY();
        });

        root.setOnMouseDragged(event -> {
            double deltaX = event.getX() - dragStartX[0];
            double deltaY = event.getY() - dragStartY[0];

            translateX += deltaX;
            translateY += deltaY;

            dragStartX[0] = event.getX();
            dragStartY[0] = event.getY();

            updateTiles();
        });

        root.setOnScroll(event -> {
            double zoomFactor = event.getDeltaY() > 0 ? 1 : -1;
            double newZoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, currentZoom + zoomFactor));

            if (newZoom != currentZoom) {
                double mouseX = event.getX();
                double mouseY = event.getY();

                // Convert mouse position to geographic coordinates
                Point2D mouseGeo = pixelToLatLon(mouseX - translateX, mouseY - translateY, currentZoom);

                currentZoom = newZoom;

                // Convert back to pixel coordinates at new zoom
                Point2D newMousePixel = latLonToPixel(mouseGeo.getX(), mouseGeo.getY(), currentZoom);

                // Adjust translation to keep mouse position fixed
                translateX = mouseX - newMousePixel.getX();
                translateY = mouseY - newMousePixel.getY();

                refreshMap();
            }
        });
    }


    private void updateTiles() {
        // Calculate visible area in tile coordinates
        double visibleMinX = -translateX;
        double visibleMinY = -translateY;
        double visibleMaxX = visibleMinX + mapWidth;
        double visibleMaxY = visibleMinY + mapHeight;

        // Calculate tile range
        int minTileX = (int) Math.floor(visibleMinX / TILE_SIZE);
        int minTileY = (int) Math.floor(visibleMinY / TILE_SIZE);
        int maxTileX = (int) Math.ceil(visibleMaxX / TILE_SIZE);
        int maxTileY = (int) Math.ceil(visibleMaxY / TILE_SIZE);

        // Calculate max tiles at this zoom level
        int maxTiles = (int) Math.pow(2, (int) currentZoom);
        Set<String> visibleTileKeys = new HashSet<>();

        // Create set of visible tile keys
        for (int x = minTileX; x <= maxTileX; x++) {
            for (int y = minTileY; y <= maxTileY; y++) {
                // Wrap tiles horizontally
                int wrappedX = ((x % maxTiles) + maxTiles) % maxTiles;

                if (y >= 0 && y < maxTiles) {
                    String tileKey = (int)currentZoom + "_" + wrappedX + "_" + y;
                    visibleTileKeys.add(tileKey);
                }
            }
        }

        // Remove tiles that are no longer visible
        tileViewCache.entrySet().removeIf(entry -> {
            if (!visibleTileKeys.contains(entry.getKey())) {
                mapPane.getChildren().remove(entry.getValue());
                return true;
            }
            return false;
        });

        // Update positions of existing tiles
        for (Map.Entry<String, ImageView> entry : tileViewCache.entrySet()) {
            String key = entry.getKey();
            ImageView imageView = entry.getValue();
            String[] parts = key.split("_");
            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);
            imageView.setTranslateX(x * TILE_SIZE + translateX);
            imageView.setTranslateY(y * TILE_SIZE + translateY);
        }

        // Load and display visible tiles
        for (int x = minTileX; x <= maxTileX; x++) {
            for (int y = minTileY; y <= maxTileY; y++) {
                int wrappedX = ((x % maxTiles) + maxTiles) % maxTiles;
                if (y >= 0 && y < maxTiles) {
                    loadAndDisplayTile((int) currentZoom, wrappedX, y);
                }
            }
        }

        updateBusStops();
        updateRoutingMarkers();

    }

    private void loadAndDisplayTile(int zoom, int x, int y) {
        String tileKey = zoom + "_" + x + "_" + y;

        // Skip if already loaded
        if (tileViewCache.containsKey(tileKey)) {
            return;
        }
    
        // Try to get from image cache first
        Image image = tileImageCache.get(tileKey);
    
        if (image == null) {
            String resourcePath = "FinalHelsinkiTiles/" + zoom + "/" + x + "/" + y + ".png";
            try {
                // Try to load from resources first
                var resourceUrl = getClass().getClassLoader().getResource(resourcePath);
                if (resourceUrl != null) {
                    image = new Image(resourceUrl.toString());
                    tileImageCache.put(tileKey, image);
                } else {
                    // Fallback to file system
                    File tileFile = new File(TILE_DIRECTORY, zoom + "/" + x + "/" + y + ".png");
                    if (tileFile.exists()) {
                        image = new Image(tileFile.toURI().toString());
                        tileImageCache.put(tileKey, image);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error loading tile: " + resourcePath);
                return;
            }
        }
    
        if (image != null) {
            ImageView imageView = new ImageView(image);
            imageView.setTranslateX(x * TILE_SIZE + translateX);
            imageView.setTranslateY(y * TILE_SIZE + translateY);
    
            tileViewCache.put(tileKey, imageView);
            mapPane.getChildren().add(imageView);
        }
    }

    private void updateBusStops() {


        mapPane.getChildren().removeIf(node ->
                node instanceof Circle && node.getUserData() instanceof Stop);
        mapPane.getChildren().removeIf(node ->
                node instanceof Line);

        if (stopDao == null) return;

        try {
            List<Stop> stops = stopDao.findAll();

            for (Stop stop : stops) {

                Point2D point = latLonToPixel(stop.getLat(), stop.getLon(), currentZoom);
                double x = point.getX() + translateX;
                double y = point.getY() + translateY;

                if (x >= 0 && x <= mapWidth && y >= 0 && y <= mapHeight) {
                    if(!journeyStops.isEmpty()) {
                        System.out.println("if entered");
                        createRouteLine(journeyStops);
                        System.out.println("line added to map");
                    }
                    Circle marker = createStopMarker(stop);
                    mapPane.getChildren().add(marker);
                    stopMarkers.put(stop.getStopId(), marker);
                }
            }

            if(routeMapRendered){
                for(int i = 0; i < journeyStops.size(); i++){
                    highlightStop(journeyStops.get(i).getStopId());
                    System.out.println(journeyStops.get(i).getStopId());
                }
            }

            refreshMarkers();
            updateRoutingMarkers();
        } catch (SQLException e) {
            showErrorAlert("Database Error", "Failed to load stops", e.getMessage());
        }
    }


    public void createRouteLine(List<Stop> journeyStops) {
        List<Line> lines = new ArrayList<>();
        for (int i = 0; i < journeyStops.size() - 1; i++) {
            Line line= new Line();
            line.setStrokeWidth(1.5);
            line.setFill(Color.PURPLE);
            line.setStroke(Color.PURPLE);
            line.setStartX(latLonToPixel(journeyStops.get(i).getLat(), journeyStops.get(i).getLon(), currentZoom).getX() + translateX);
            line.setStartY(latLonToPixel(journeyStops.get(i).getLat(), journeyStops.get(i).getLon(), currentZoom).getY() + translateY);
            line.setEndX(latLonToPixel(journeyStops.get(i+1).getLat(), journeyStops.get(i+1).getLon(), currentZoom).getX() + translateX);
            line.setEndY(latLonToPixel(journeyStops.get(i+1).getLat(), journeyStops.get(i+1).getLon(), currentZoom).getY() + translateY);
            lines.add(line);
        }
        mapPane.getChildren().addAll(lines);
        System.out.println("Line created/updated");
    }


    public Circle createStopMarker(Stop stop) {
        Circle marker = new Circle(DEFAULT_MARKER_RADIUS); // Default size
        updateMarkerAppearance(marker, stop.getStopId()); // Set initial appearance

        marker.setCenterX(latLonToPixel(stop.getLat(), stop.getLon(), currentZoom).getX() + translateX);
        marker.setCenterY(latLonToPixel(stop.getLat(), stop.getLon(), currentZoom).getY() + translateY);
        marker.setUserData(stop);



        if(!getHeatMapRendered()) {
            // Hover effects only for non-highlighted stops
            marker.setOnMouseEntered(e -> {
                if (!isPermanentlyHighlighted(stop.getStopId())) {
                    marker.setFill(Color.CYAN);
                    marker.setRadius(6);
                }
            });


            marker.setOnMouseExited(e -> {
                if (!isPermanentlyHighlighted(stop.getStopId())) {
                    updateMarkerAppearance(marker, stop.getStopId());
                }
            });
        }
        Tooltip.install(marker, new Tooltip(stop.getStopName()));
        return marker;
    }



    public void updateHeatMapMarkerAppearance() {
        for (Map.Entry<String, Circle> entry : stopMarkers.entrySet()) {
            String nodeId = entry.getKey();
            Circle marker = entry.getValue();
            if (heatmapColors.containsKey(nodeId)) {
                marker.setFill(heatmapColors.get(nodeId));
                marker.setStroke(Color.NAVY);
                marker.setStrokeWidth(1.5);
                marker.setRadius(DEFAULT_MARKER_RADIUS);
            }
        }

        setHeatMapRendered(true);
    }


    public void updateMarkerAppearance(Circle marker, String stopId) {
            if (isPermanentlyHighlighted(stopId)) {
                // Permanently highlighted (from/to selection)
                marker.setFill(Color.MAGENTA);
                marker.setStroke(Color.NAVY);
                marker.setStrokeWidth(1.5);
                marker.setRadius(6);
            }
            else if (stopId.equals(temporaryHighlightId)) {
                // Temporarily highlighted (hover)
                marker.setFill(Color.CYAN);
                marker.setRadius(6);
            }
            else {
                // Basic stop (default)
                marker.setFill(Color.DODGERBLUE);
                marker.setStroke(Color.NAVY);
                marker.setStrokeWidth(1.5);
                marker.setRadius(DEFAULT_MARKER_RADIUS);
            }

    }



    public boolean isPermanentlyHighlighted(String stopId) {
        return stopHighlights.contains(stopId);
    }


    public void highlightStop(String stopId) {
        // Clear any existing highlight of this type
        if (stopId != null) {
            stopHighlights.add(stopId);
        }
        refreshMarkers();
    }

    public void clearHighlight(String highlightType) {
        stopHighlights.remove(highlightType);
        refreshMarkers();
    }

    public void clearAllHighlights() {
        stopHighlights.clear();
        refreshMarkers();
    }

    public void highlightStopTemporarily(String stopId) {
        temporaryHighlightId = stopId;
        refreshMarkers();
    }

    public void clearTemporaryHighlight() {
        temporaryHighlightId = null;
        refreshMarkers();
    }

    public boolean isStopHighlighted(String stopId) {
        return stopHighlights.contains(stopId);
    }

    public void refreshMarkers() {
        if (isRoutingMode) {
            // First hide all markers
            hideAllMarkers();
            // Then show only journey stops
            for (Stop stop : journeyStops) {
                Circle marker = stopMarkers.get(stop.getStopId());
                if (marker != null) {
                    marker.setRadius(DEFAULT_MARKER_RADIUS);
                    updateMarkerAppearance(marker, stop.getStopId());
                }
            }
        } else if (isHeatMapMode) {
            // Show all markers for heatmap mode
            showAllMarkers();
            updateHeatMapMarkerAppearance();
        } else {
            // Default mode - show all markers
            showAllMarkers();
        }
    }

//
//    private void showStopDetails(Stop stop) {
//        Alert alert = new Alert(Alert.AlertType.INFORMATION);
//        alert.setTitle("Stop Information");
//        alert.setHeaderText(stop.getStopName());
//
//        StringBuilder content = new StringBuilder();
//        content.append("ID: ").append(stop.getStopId()).append("\n");
//        content.append("Coordinates: ").append(String.format("%.6f, %.6f", stop.getLat(), stop.getLon())).append("\n");
//
//        alert.setContentText(content.toString());
//        alert.showAndWait();
//    }

    public void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }


    public void setMapSize(double width, double height) {
        // Validate minimum size
        double newWidth = Math.max(100, width);
        double newHeight = Math.max(100, height);

        // Update dimensions
        this.mapWidth = newWidth;
        this.mapHeight = newHeight;

        // Resize the map pane
        this.setPrefSize(newWidth, newHeight);
        mapPane.setPrefSize(newWidth, newHeight);

        // Make sure the map pane stays at the correct size
        mapPane.setMaxSize(newWidth, newHeight);
        mapPane.setMinSize(newWidth, newHeight);

        // Update the visible tiles and stops
        refreshMap();
    }


    public void refreshMap() {
        updateTiles();
        updateBusStops();
        updateRoutingMarkers();
    }


    public Point2D screenToLatLon(double screenX, double screenY) {
        double globalPixelX = screenX - translateX;
        double globalPixelY = screenY - translateY;
        return pixelToLatLon(globalPixelX, globalPixelY, currentZoom);
    }

    public void getAllColors() throws SQLException {
        if(heatMapBuilder == null)
            heatMapBuilder = new HeatMapBuilder(daoFactory);
        heatmapColors = heatMapBuilder.generateColorMapFromLocation(STARTPOINT);
    }


    /* Place or move the start pin */
    public void setRoutingStartMarker(Stop stop) {
        routingStartStop = stop;
        if (routingStartMarker == null) {
            routingStartMarker = buildRoutingMarker();
            routingStartMarker.setUserData("routingStart");
            mapPane.getChildren().add(routingStartMarker);
        }
        updateSingleRoutingMarker(routingStartMarker, routingStartStop);
    }

    /* Place or move the end pin */
    public void setRoutingEndMarker(Stop stop) {
        routingEndStop = stop;
        if (routingEndMarker == null) {
            routingEndMarker = buildRoutingMarker();
            routingEndMarker.setUserData("routingEnd");
            mapPane.getChildren().add(routingEndMarker);
        }
        updateSingleRoutingMarker(routingEndMarker, routingEndStop);
    }

    public void clearRoutingMarkers() {
        if (routingStartMarker != null) mapPane.getChildren().remove(routingStartMarker);
        if (routingEndMarker   != null) mapPane.getChildren().remove(routingEndMarker);
        routingStartMarker = routingEndMarker = null;
        routingStartStop   = routingEndStop   = null;
    }

    private Circle buildRoutingMarker() {
        Circle c = new Circle(6, Color.RED);
        c.setStroke(Color.BLACK);
        c.setStrokeWidth(1.5);
        c.toFront();
        return c;
    }

    private void updateSingleRoutingMarker(Circle marker, Stop stop) {
        if (marker == null || stop == null) return;
        Point2D p = latLonToPixel(stop.getLat(), stop.getLon(), currentZoom);
        marker.setTranslateX(p.getX() + translateX);
        marker.setTranslateY(p.getY() + translateY);
    }

    private void updateRoutingMarkers() {
        updateSingleRoutingMarker(routingStartMarker, routingStartStop);
        updateSingleRoutingMarker(routingEndMarker,   routingEndStop);
    }

    private void hideAllMarkers() {
        for (Circle marker : stopMarkers.values()) {
            marker.setRadius(0);
            marker.setStrokeWidth(0);
        }
    }

    private void showAllMarkers() {
        for (Circle marker : stopMarkers.values()) {
            marker.setRadius(DEFAULT_MARKER_RADIUS);
            marker.setStrokeWidth(1.5);
        }
    }
}
