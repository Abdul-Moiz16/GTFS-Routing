package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.core.AppContext;

public final class RoutingEngine {

    public static void main(String[] args) {

        try (var ctx = AppContext.open()) {      //  <— NO threads!
            System.out.println("GTFS schema up – backend starting");

            // TODO: service.loadGtfs(zipPath), route(), etc.
            // ctx.dataSource() is available here
        }

        // when we leave the try-block: tables are dropped; file / MySQL clean
        System.out.println("Backend stopped – GTFS schema dropped");
    }
}
