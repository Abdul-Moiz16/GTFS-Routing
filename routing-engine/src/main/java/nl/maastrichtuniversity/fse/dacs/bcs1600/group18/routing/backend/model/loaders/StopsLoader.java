package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;

public class StopsLoader {

    public void load(ZipFile zipFile, GTFSDataStore data) throws IOException {

        loadStops(zipFile, data);
  
    }
     private void loadStops(ZipFile zipFile, GTFSDataStore data) throws IOException {
        ZipEntry entry = zipFile.getEntry("stops.txt");
        if (entry == null) {
            System.err.println("[Missing] stops.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip header
            String line;

            //System.err.println("DEBUG: Begin reading stops.txt");

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 14) {
                    try {
                        String stopId = parts[0];
                        String stopCode = parts[1];
                        String stopName = parts[2];
                        String stopDesc = parts[3];
                        double stopLat = safeParseDouble(parts[4]);
                        double stopLon = safeParseDouble(parts[5]);
                        String zoneId = parts[6];
                        String stopUrl = parts[7];
                        int locationType = safeParseInt(parts[8]);
                        String parentStation = parts[9];
                        int wheelchairBoarding = safeParseInt(parts[10]);
                        String platformCode = parts[11];
                        String vehicleType = parts[12];
                        double radius = safeParseDouble(parts[13]);
    
                        Stop stop = new Stop(
                            stopId, stopCode, stopName, stopDesc, stopLat, stopLon, zoneId,
                            stopUrl, locationType, parentStation, wheelchairBoarding,
                            platformCode, vehicleType, radius
                        );
                        data.stops.add(stop);
                        //System.err.println("DEBUG: Loaded stop " + stop.getStopId());

                        //System.err.println("Stop loaded: " + stop);
                    } catch (Exception e) {
                        System.err.println("Error parsing line in stops.txt: " + line);
                    }
                } else {
                    System.err.println("Invalid line in stops.txt (too few columns): " + line);
                }
            }
        }
    }

    private int safeParseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double safeParseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
