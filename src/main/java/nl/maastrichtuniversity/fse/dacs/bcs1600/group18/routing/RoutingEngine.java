package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing;

import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import javax.sql.DataSource;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.core.AppContext;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GtfsService;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.RoutingService;

public final class RoutingEngine {
    private DaoFactory daoFactory;
    private JSONReader requestReader;
    private JSONWriter<OutputStreamWriter> responseWriter = new JSONWriter<>(new OutputStreamWriter(System.err));

    public RoutingEngine() {
        this.daoFactory = new DaoFactory();
    }

    public static void main(String[] args) throws IOException {
        try (AppContext cnt = AppContext.getInstance()) {
            RoutingEngine routingEngine = new RoutingEngine();
            routingEngine.request("");
            // while (true) {
            //     BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            //     String request = reader.readLine();

            //     if (request == null || request.trim().equalsIgnoreCase("exit")) {
            //          break;
            //     }

            //     if (request.trim().isEmpty()) {
            //          System.out.println("Empty input. Please try again.");
            //          continue;
            //     }

            //     try {
            //         Map<?, ?> response = routingEngine.request("");
            //     } catch (Exception ex) {
            //         ex.printStackTrace();
            //     }
            // }
        }

    }

    public void request(String bodyString) throws IOException {
            requestReader = new JSONReader(new InputStreamReader(System.in));
            Object json = null;

            while(true){
                try {
                    try {
                        json = requestReader.read();
                    } catch (JSONSyntaxError e) {
                        sendError("Bad JSON input");
                        break;
                    } catch (EOFException e) {
                        System.err.println("End of input detected");
                        break;
                    }
                    if (json instanceof Map<?, ?>) {
                        Map<?, ?> request = (Map<?, ?>) json;
                        if (request.containsKey("ping")) {
                            pingRequest(request);
                        }
                        if (request.containsKey("load")) {
                            loadRequest(request);
                        }
                        if (request.containsKey("routeFrom")) {
                            routeRequest(request);
                        }
    
                    }
    
                } catch (Exception e) {
    
                }

            }
    }

    public CompletableFuture<Map<?, ?>> request2(String bodyString) throws IOException {
        return CompletableFuture.supplyAsync(() -> {
            String body = bodyString.trim();
            if (body.startsWith("\"") && body.endsWith("\"")) {
                body = body.substring(1, body.length() - 1);
            }
            if (body.contains("\\")) {
                body = body.replace("\\", "\\\\");
            }
            requestReader = new JSONReader(new StringReader(body));
            Map<?, ?> responseMap = new HashMap<>();
            Object json = null;

            try {
                try {
                    json = requestReader.read();
                } catch (JSONSyntaxError e) {
                    sendError("Bad JSON input");
                } catch (EOFException e) {
                    System.err.println("End of input detected");
                }
                if (json instanceof Map<?, ?>) {
                    Map<?, ?> request = (Map<?, ?>) json;
                    if (request.containsKey("ping")) {
                        responseMap = pingRequest(request);
                    }
                    if (request.containsKey("load")) {
                        responseMap = loadRequest(request);
                    }
                    if (request.containsKey("routeFrom")) {
                        routeRequest(request);
                    }

                }

            } catch (Exception e) {

            }

            return responseMap;
        });
    }

    private Map<?, ?> pingRequest(Map<?, ?> request) throws IOException {

        sendOk(Map.of("pong", request.get("ping")));
        return Map.of("pong", request.get("ping"));
    }

    private Map<?, ?> loadRequest(Map<?, ?> request) throws IOException {
        try {
            // Initialize the GTFS service
            GtfsService service = new GtfsService(daoFactory);
    
            Object file = request.get("load");
    
            if (file instanceof String filename) {
                try {
                    service.loadGtfsData(filename);
                    sendOk("loaded");
                    return Map.of("ok", "loaded");
                } catch (Exception e) {
                    e.printStackTrace(); // Print full stack trace for debugging
                    sendError("Error loading file: " + e.getMessage());
                    return Map.of("error", e.getMessage());
                }
            } else {
                sendError("Invalid filename");
                return Map.of("error", "Invalid filename");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendError("Unexpected error: " + e.getMessage());
            return Map.of("error", e.getMessage());
        }
    }
    private Map<?, ?> routeRequest(Map<?, ?> request) throws IOException, SQLException {
        if (daoFactory == null) {
            sendError("GTFS data not loaded");
            return null;
        }

        // Get nested coordinate objects
        Map<?, ?> routeFrom = (Map<?, ?>) request.get("routeFrom");
        Map<?, ?> to = (Map<?, ?>) request.get("to");
        String startingAtStr = (String) request.get("startingAt");

        if (routeFrom == null || to == null) {
            sendError("Missing or invalid coordinates");
            return null;
        }

        // Get walking speed (default to 5 km/h if not specified)
        Double walkingSpeedKmh = getDoubleValue(request, "walkingSpeed", 5.0);

        // Initialize the routing service
        RoutingService routingService = new RoutingService(daoFactory);

        // Delegate to the service
        Map<String, Object> routeInfo = routingService.findRoute(
                routeFrom, to, startingAtStr, walkingSpeedKmh);

        if (routeInfo == null) {
            sendError("Could not calculate route");
            return null;
        }

        // Send the routing result
        sendOk(routeInfo);
        return Map.of("ok", routeInfo);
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
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }

    private void sendError(String message) throws IOException {
        responseWriter.write(Map.of("error", message));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }
}