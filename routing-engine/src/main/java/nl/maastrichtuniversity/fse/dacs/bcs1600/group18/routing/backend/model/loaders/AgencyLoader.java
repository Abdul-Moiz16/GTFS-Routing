package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Agency;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.FeedInfo;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;

public class AgencyLoader {

    public void load(ZipFile zipFile, GTFSDataStore data) throws IOException {
        loadAgencies(zipFile, data);
        loadFeedInfo(zipFile, data);
    }

    private void loadAgencies(ZipFile zipFile, GTFSDataStore data) throws IOException {
        ZipEntry entry = zipFile.getEntry("agency.txt");
        if (entry == null) {
            System.err.println("[Missing] agency.txt");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(entry)))) {
            reader.readLine(); // skip header
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 7) {
                    Agency agency = new Agency(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[4], parts[5], parts[6]
                    );
                    data.agencies.add(agency);
                    //System.err.println("Agency loaded: " + agency);
                }
            }
        }
    }

    private void loadFeedInfo(ZipFile zipFile, GTFSDataStore data) throws IOException {
        ZipEntry entry = zipFile.getEntry("feed_info.txt");
        if (entry == null) {
            System.err.println("[Missing] feed_info.txt");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(entry)))) {
            reader.readLine(); // skip header
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 6) {
                    FeedInfo info = new FeedInfo(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[4], parts[5]
                    );
                    data.feedInfos.add(info);
                    //System.err.println("FeedInfo loaded: " + info);
                }
            }
        }
    }
}
