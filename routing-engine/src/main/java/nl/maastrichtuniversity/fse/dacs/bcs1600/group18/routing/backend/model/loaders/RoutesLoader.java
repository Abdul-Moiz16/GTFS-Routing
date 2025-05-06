package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Route;

public class RoutesLoader {

    public void load(ZipFile zipFile, GTFSDataStore data) throws IOException {
        ZipEntry entry = zipFile.getEntry("routes.txt");
        if (entry == null) {
            System.err.println("[Missing] routes.txt");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(entry)))) {
            reader.readLine(); // Skip header
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 7) {
                    try {
                        Route route = new Route(
                            parts[0], parts[1], parts[2], parts[3],
                            parts[4], Integer.parseInt(parts[5]), parts[6]
                        );
                        data.routes.add(route);
                        data.routesById.put(route.getRouteId(), route);

                        //System.err.println("Route loaded: " + route);
                    } catch (NumberFormatException e) {
                        //System.err.println("Error parsing route_type: " + parts[5]);
                    }
                }
            }
        }
    }
}
