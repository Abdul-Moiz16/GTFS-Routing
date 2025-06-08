package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing;

import java.io.EOFException;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GtfsService;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.RoutingService;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.SqlRunner;

public class RoutingEngine {
    private final JSONReader requestReader;
    private final JSONWriter<OutputStreamWriter> responseWriter;
    private DaoFactory daoFactory;

    public RoutingEngine(JSONReader requestReader, JSONWriter<OutputStreamWriter> responseWriter) {
        this.requestReader = requestReader;
        this.responseWriter = responseWriter;
        this.daoFactory = new DaoFactory();
    }

    public RoutingEngine() {
        this(new JSONReader(new InputStreamReader(System.in)), new JSONWriter<>(new OutputStreamWriter(System.out)));
    }

    public static void main(String[] args) throws IOException {
        new RoutingEngine().run();
    }

    public void run() throws IOException {
        while (true) {
            Object json;
            try {
                json = requestReader.read();
            } catch (JSONSyntaxError e) {
                sendError("Bad JSON input");
                break;
            } catch (EOFException e) {
                System.err.println("End of input detected");
                break;
            }

            if (json instanceof Map<?, ?> request) {
                try {
                    // Handle ping request
                    if (request.containsKey("ping")) {
                        pingRequest(request);
                        continue;
                    }
                    
                    // Handle load request
                    if (request.containsKey("load")) {
                        System.err.println("before load");
                        loadRequest(request);
                        continue;
                    }
                    
                    // Handle route request
                    if (request.containsKey("routeFrom") && request.containsKey("to")) {
                        routeRequest(request);
                        continue;
                    }
                    
                    sendError("Bad request");
                } catch (Exception e) {
                    e.printStackTrace();
                    System.err.println("Unexpected error: " + e.getMessage());
                    sendError("Unexpected error: " + e.getMessage());
                }
            }
        }
    }

    public void pingRequest(Map<?, ?> request) throws IOException {
        sendOk(Map.of("pong", request.get("ping")));
    }

    private void loadRequest(Map<?, ?> request) throws IOException {
        try {
            // Initialize the GTFS service
            System.err.println("Just inside method");
            GtfsService service = new GtfsService(daoFactory);
            System.err.println("after initializing GtfsService");

    
            Object file = request.get("load");
            System.err.println("after getting request");

            System.err.println("Filename: " + file.toString());

            if (file instanceof String filename) {
                File zipFile = new File(filename);
                if (!zipFile.exists()) {
                    sendError("File not found");
                    return;
                }
                try {
                    service.loadGtfsData(filename);
                    System.err.println("File loaded");
                    SqlRunner.runSchema("indexes.sql");
                    
                    sendOk("loaded");
                } catch (Exception e) {
                    e.printStackTrace();
                    System.err.println("Error loading file: " + e.getMessage());
                    sendError("Error loading file: " + e.getMessage());
                }
            } else {
                System.err.println("File not found");

                sendError("Invalid filename");
            }
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());

            e.printStackTrace();
            sendError("Unexpected error: " + e.getMessage());
        }
    }

    public void routeRequest(Map<?, ?> request) throws IOException, SQLException {
        if (daoFactory == null) {
            sendError("GTFS data not loaded");
            return;
        }

        // Get nested coordinate objects
        Map<?, ?> routeFrom = (Map<?, ?>) request.get("routeFrom");
        Map<?, ?> to = (Map<?, ?>) request.get("to");
        String startingAtStr = (String) request.get("startingAt");

        if (routeFrom == null || to == null) {
            sendError("Missing or invalid coordinates");
            return;
        }

        // Get walking speed (default to 5 km/h if not specified)
        Double walkingSpeedKmh = getDoubleValue(request, "walkingSpeed", 5.0);

        // Initialize the routing service
        RoutingService routingService = new RoutingService(daoFactory);

        // Delegate to the service
        List<Map<String, Object>> routeInfo = routingService.findRoute(
                routeFrom, to, startingAtStr, walkingSpeedKmh);

        if (routeInfo == null) {
            sendError("Could not calculate route");
            return;
        }

        // Send the routing result
        sendOk(routeInfo);
    }

    private Double getDoubleValue(Map<?, ?> map, String key) {
        Object value = map.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return null;
    }

    private Double getDoubleValue(Map<?, ?> map, String key, double defaultValue) {
        Double value = getDoubleValue(map, key);
        return value != null ? value : defaultValue;
    }

    private void sendOk(Object value) throws IOException {
        responseWriter.write(Map.of("ok", value));
        System.err.println("ok" + value);
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }

    private void sendError(String message) throws IOException {
        responseWriter.write(Map.of("error", message));
        System.err.println("error: " + message);
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }
}