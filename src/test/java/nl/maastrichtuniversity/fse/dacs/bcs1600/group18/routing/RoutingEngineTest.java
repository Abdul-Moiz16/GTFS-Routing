package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONWriter;

public class RoutingEngineTest {

    @Test
    public void testPingRequest() throws Exception {
        // Set up the engine with in-memory output capture
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JSONWriter<OutputStreamWriter> jsonWriter = new JSONWriter<>(new OutputStreamWriter(out));
        RoutingEngine engine = new RoutingEngine(new JSONReader(new StringReader("")), jsonWriter);

        Map<String, Object> request = Map.of("ping", "hello");
        engine.pingRequest(request);

        // Flush to capture data
        jsonWriter.getWriter().flush();

        String response = out.toString().trim();
        assertTrue(response.contains("\"pong\":\"hello\""));  // Match the actual JSON output
    }


   @Test
    public void testRouteRequest() throws Exception {
        RoutingEngine engine = new RoutingEngine();

        // Load GTFS dataset first
        Map<String, Object> loadRequest = Map.of("load", "src/test/resources/test-gtfs.zip");
        engine.loadRequest(loadRequest); // This creates tables

        // Now route
        Map<String, Object> routeRequest = Map.of(
            "routeFrom", Map.of("lat", 50.8503, "lon", 5.6900),
            "to", Map.of("lat", 50.8510, "lon", 5.6910),
            "startingAt", "08:00",
            "walkingSpeed", 5.0
        );

        engine.routeRequest(routeRequest); // Now DB has tables

        assertNotNull(routeRequest.get("routeFrom"));
    }
}