package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.StopTime;

public class StopTimesLoader {

    public void load(ZipFile zipFile, GTFSDataStore data) throws IOException {
        ZipEntry entry = zipFile.getEntry("stop_times.txt");
        if (entry == null) {
            System.err.println("[Missing] stop_times.txt");
            return;
        }

        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {

            String header = reader.readLine(); // skip header
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 10) {
                    try {
                        String tripId = parts[0];
                        String arrivalTime = parts[1];
                        String departureTime = parts[2];
                        String stopId = parts[3];
                        int stopSequence = safeParseInt(parts[4]);
                        String stopHeadsign = parts[5];
                        int pickupType = safeParseInt(parts[6]);
                        int dropOffType = safeParseInt(parts[7]);
                        double shapeDistTraveled = safeParseDouble(parts[8]);
                        int timepoint = safeParseInt(parts[9]);

                        StopTime stopTime = new StopTime(
                            tripId, arrivalTime, departureTime, stopId,
                            stopSequence, stopHeadsign, pickupType,
                            dropOffType, shapeDistTraveled, timepoint
                        );

                        data.stopTimes.add(stopTime);
                        data.stopTimesByTripId
                            .computeIfAbsent(tripId, k -> new ArrayList<>())
                            .add(stopTime);

                        //System.err.println("StopTime loaded: " + stopTime.getTripId());
                    } catch (Exception e) {
                        System.err.println("Error parsing line in stop_times.txt: " + line);
                    }
                } else {
                    System.err.println("Invalid line in stop_times.txt (too few columns): " + line);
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
