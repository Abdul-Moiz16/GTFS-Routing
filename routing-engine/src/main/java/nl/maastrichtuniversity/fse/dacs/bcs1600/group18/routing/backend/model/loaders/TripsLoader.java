package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Trip;

public class TripsLoader {

    public void load(ZipFile zipFile, GTFSDataStore data) throws IOException {
        ZipEntry entry = zipFile.getEntry("trips.txt");
        if (entry == null) {
            System.err.println("[Missing] trips.txt");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(entry)))) {
            String header = reader.readLine(); // skip header
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                try {
                    int directionId = Integer.parseInt(parts[4].trim());
                    int wheelchair = Integer.parseInt(parts[6].trim());
                    int bikes = Integer.parseInt(parts[7].trim());
                    int maxDelay = Integer.parseInt(parts[8].trim());

                    Trip trip = new Trip(
                        parts[0], parts[1], parts[2], parts[3],
                        directionId, parts[5], wheelchair, bikes, maxDelay
                    );

                    data.trips.add(trip);
                    data.tripsById.put(trip.getTripId(), trip);

                    //System.err.println("Trip loaded: " + trip);
                } catch (NumberFormatException e) {
                    //System.err.println("Invalid number in trips.txt: " + line);
                }
            }
        }
    }
}
