package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.core.AppContext;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GtfsService;

public final class RoutingEngine {

    public static void main(String[] args) {
        // if (args.length < 1) {
        //     System.err.println("Usage: java RoutingEngine <path-to-gtfs-zip>");
        //     return;
        // }

        String zipPath = "/Users/paddu/Downloads/hsl.zip";

        try (var ctx = AppContext.open()) {
            System.out.println("GTFS schema up – backend starting");

            // Initialize the GTFS service
            GtfsService service = new GtfsService(ctx.dataSource());

            // Load GTFS data
            service.loadGtfsData(zipPath);

            System.out.println("GTFS data loaded successfully.");
        } catch (Exception e) {
            System.err.println("Error during GTFS loading: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Backend stopped – GTFS schema dropped");
    }
}