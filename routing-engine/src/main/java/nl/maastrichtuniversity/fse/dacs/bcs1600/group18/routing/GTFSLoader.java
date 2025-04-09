package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing;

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
                throw new IOException("Missing required file: stops.txt");
            }

            try (InputStream stream = zipFile.getInputStream(stopsEntry);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {

                String line;
                int count = 0;
                System.err.println("Reading stops.txt:");
                while ((line = reader.readLine()) != null && count < 5) {
                    System.err.println(line); // print first 5 lines to stderr
                    count++;
                }

                System.err.println("GTFS file loaded successfully.");
            }
        } catch (IOException e) {
            throw new IOException("Failed to load GTFS file: " + e.getMessage());
        }
    }
}
