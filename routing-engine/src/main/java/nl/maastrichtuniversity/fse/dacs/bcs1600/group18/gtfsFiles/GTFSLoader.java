package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class GTFSLoader {

    public static void load(String zipFilename) throws IOException {
        System.err.println("Loading GTFS file: " + zipFilename);

        try (ZipFile zipFile = new ZipFile(zipFilename)) {
            ZipEntry stopsEntry = zipFile.getEntry("stops.txt");

            if (stopsEntry == null) {
                throw new IOException("Missing required file: stops.txt \n");
            }

            try (InputStream stream = zipFile.getInputStream(stopsEntry);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {

                String line;
                int count = 0;
                System.err.println("\n Reading stops.txt:\n ");
                while ((line = reader.readLine()) != null && count < 5) {
                    System.err.println(line); // print first 5 lines to stderr
                    count++;
                }

                System.err.println("\n GTFS file loaded successfully.\n");
            }
            // reading routes.txt

            ZipEntry routesEntry = zipFile.getEntry("routes.txt");
            if (routesEntry == null) {
                throw new IOException("\n Missing required file: routes.txt \n");
            }

            try (InputStream stream = zipFile.getInputStream(routesEntry);
                BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {

                    String line;
                    int count = 0;
                 System.err.println("\n Reading routes.txt:\n ");

                 while ((line = reader.readLine()) != null && count < 5) {
                        String[] parts = line.split(",", -1);
                         if (parts.length >= 5) {
                                 Route route = new Route(parts[0], parts[1], parts[2], parts[3], parts[5]);
                                  System.err.println(route);
                        }
                         count++;
                  }
            }

            ZipEntry tripsEntry = zipFile.getEntry("trips.txt");
            if (tripsEntry == null)
                throw new IOException("\n Missing required file: trips.txt \n ");

            try (InputStream stream = zipFile.getInputStream(tripsEntry);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {

    
                    String line;
                    int count = 0;

                     System.err.println("\n Reading trips.txt: \n ");

                 while ((line = reader.readLine()) != null && count < 5) {
                      String[] parts = line.split(",", -1);
                          if (parts.length >= 4) {
                          Trip trip = new Trip(parts[0], parts[1], parts[2], parts[3]);
                            System.err.println(trip);
                          }
                         count++;

                    }
                }

                ZipEntry stopTimesEntry = zipFile.getEntry("stop_times.txt");
                    if (stopTimesEntry == null)
                          throw new IOException("Missing required file: stop_times.txt");

                try (InputStream stream = zipFile.getInputStream(stopTimesEntry);
                         BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {

                         String headerLine = reader.readLine();
                         System.err.println(headerLine);

                         String line;
                         int count = 0;
                         System.err.println("\n Reading stop_times.txt: \n ");
                          while ((line = reader.readLine()) != null && count < 5) {
                          String[] parts = line.split(",", -1);
                        if (parts.length >= 5) {
                          StopTime stopTime = new StopTime(
                                  parts[0],         // trip_id
                                  parts[1],         // arrival_time
                                  parts[2],         // departure_time
                                  parts[3],         // stop_id
                                Integer.parseInt(parts[4]) // stop_sequence
                                   );
                                System.err.println(stopTime);
                         count++;
                        }
                    }
                }
        } catch (IOException e) {

            throw new IOException("Failed to load GTFS file: " + e.getMessage());
        }
    }
}
