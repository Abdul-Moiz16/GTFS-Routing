package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders.AgencyLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders.RoutesLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders.StopTimesLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders.StopsLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders.TransfersLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders.TripsLoader;

public class GTFSLoader {

    public GTFSDataStore data = new GTFSDataStore();

    public void load(String zipFilename) throws IOException {

        ZipFile zipFile = new ZipFile(zipFilename);

            String[] filesToLoad = {
                "agency.txt",
                "feed_info.txt", "routes.txt",
                "stop_times.txt", "stops.txt", "transfers.txt",
                "trips.txt"
            };
    
            for (String file : filesToLoad) {
                readSample(zipFile, file);
            }

            new StopsLoader().load(zipFile, data);
            new StopTimesLoader().load(zipFile, data);
            new TripsLoader().load(zipFile, data);
            new RoutesLoader().load(zipFile, data);
            new TransfersLoader().load(zipFile, data);
            new AgencyLoader().load(zipFile, data);

            
            System.err.println(" GTFS file loaded successfully.");
    }
    private void readSample(ZipFile zipFile, String name) throws IOException {

        ZipEntry entry = zipFile.getEntry(name);
        if (entry == null) {
            System.err.println("[Missing] " + name);
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            System.err.println("Reading " + name + ":");
            String line;
            int count = 0;
           // while ((line = reader.readLine()) != null && count < 2) {
           //     System.err.println("  " + line);
           //     count++;
           // }
           // System.err.println();
        }
    }
}
