package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Map;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.core.AppContext;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GtfsService;

public final class RoutingEngine {
    private JSONReader requestReader = new JSONReader(new InputStreamReader(System.in));
    private JSONWriter<OutputStreamWriter> responseWriter = new JSONWriter<>(new OutputStreamWriter(System.out));

    public static void main(String[] args) throws IOException {
        new RoutingEngine().run();
    }

    public void run() throws IOException {
        try (var ctx = AppContext.open()) {
            System.out.println("GTFS schema up – backend starting");

            // Initialize the GTFS service
            GtfsService service = new GtfsService(ctx.dataSource());

            System.err.println("Starting");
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
                if (json instanceof Map<?, ?>) {
                    Map<?, ?> request = (Map<?, ?>) json;
                    // ping
                    if (request.containsKey("ping")) {
                        sendOk(Map.of("pong", request.get("ping")));
                        continue;
                    }
                    // load
                    if (request.containsKey("load")) {

                        Object file = request.get("load");

                        if (file instanceof String filename) {
                            try {

                                service.loadGtfsData(filename);

                                sendOk("loaded");

                            } catch (Exception e) {
                                sendError("File not found");
                                break;
                            }
                            continue;
                        }
                    }
                }
                sendError("Bad request");
            }
        }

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