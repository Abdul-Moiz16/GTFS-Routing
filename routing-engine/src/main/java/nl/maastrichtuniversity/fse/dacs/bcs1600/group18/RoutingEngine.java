package nl.maastrichtuniversity.fse.dacs.bcs1600.group18;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.sql.Connection;
import java.util.Map;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.cli.CliLoop;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao.ConnectionManager;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao.MySqlStorageFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao.StopDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao.StorageFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles.GTFSLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.loader.GtfsLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.loader.MySqlGtfsLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.strategy.DijkstraStrategy;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.strategy.RoutingStrategy;

public class RoutingEngine {
    private JSONReader requestReader = new JSONReader(new InputStreamReader(System.in));
    private JSONWriter<OutputStreamWriter> responseWriter = new JSONWriter<>(new OutputStreamWriter(System.out));

    public static void main(String[] args) throws IOException {
            // 1. Read env-vars
            String jdbcUrl = System.getenv("ROUTING_ENGINE_MYSQL_JDBC");

            // 2. Choose the right factory (Factory Method)
            StorageFactory storageFactory = new MySqlStorageFactory(jdbcUrl);

            // 3. Open a singleton Connection (Singleton / ConnectionManager)
            ConnectionManager.init(storageFactory);
            Connection conn = ConnectionManager.getInstance().getConnection();

            // 4. Instantiate GTFS loader (Template Method)
            GtfsLoader loader = new MySqlGtfsLoader(conn);

            // 5. Instantiate DAOs (Abstract Factory + DAO)
            StopDao stopDao   = storageFactory.createStopDao(conn);
            TripDao tripDao   = storageFactory.createTripDao(conn);
            // …

            // 6. Choose routing algorithm (Strategy)
            RoutingStrategy strategy = new DijkstraStrategy(stopDao, tripDao /*…*/);

            // 7. Build the Command dispatcher (Command Pattern)
            CommandDispatcher dispatcher = new CommandDispatcher(loader, strategy);

            // 8. Hand off to the REPL loop
            new CliLoop(dispatcher).run();

    }

    public void run() throws IOException {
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
                            
                            GTFSLoader loader = new GTFSLoader();
                            loader.load(filename);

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