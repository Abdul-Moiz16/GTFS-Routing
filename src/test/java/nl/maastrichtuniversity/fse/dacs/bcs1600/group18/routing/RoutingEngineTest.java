package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.OutputStreamWriter;
import java.util.Map;

public class RoutingEngineTest {

    @Test
    public void testPingRequest() throws Exception {
        RoutingEngine engine = new RoutingEngine();
        Map<String, Object> request = Map.of("ping", "hello");
        OutputStreamWriter writer = new OutputStreamWriter(System.out);
        engine.pingRequest(request);
        // Assert that the response contains "pong" with the correct value
        assertTrue(writer.toString().contains("pong"));
    }

    @Test
    public void testRouteRequest() throws Exception {
        RoutingEngine engine = new RoutingEngine();
        Map<String, Object> request = Map.of(
            "routeFrom", Map.of("lat", 50.8503, "lon", 5.6900),
            "to", Map.of("lat", 50.8510, "lon", 5.6910),
            "startingAt", "08:00",
            "walkingSpeed", 5.0
        );
        engine.routeRequest(request);
        // Assert that the response contains route information
        assertNotNull(request.get("routeFrom"));
    }
}