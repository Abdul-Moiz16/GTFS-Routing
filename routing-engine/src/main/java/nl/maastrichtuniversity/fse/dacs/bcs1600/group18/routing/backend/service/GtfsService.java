package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.Environment;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GTFSProcessors.*;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.ZipUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

public class GtfsService {
    private final DataSource ds;
    private final Map<String, GtfsFileProcessor> processors = new HashMap<>();
    private final Map<String, AdvancedProcessor> advanced_processors = new HashMap<>();

    public GtfsService(DataSource ds) {
        this.ds = ds;
        registerProcessors();
        registerAdvancedProcessord();
    }

    private void registerProcessors() {
        processors.put("frequencies.txt", new FrequenciesProcessor());
        processors.put("fare_attributes.txt", new FareAttributesProcessor());
        processors.put("fare_rules.txt", new FareRulesProcessor());
        processors.put("transfers.txt", new TransfersProcessor());
        processors.put("pathways.txt", new PathwaysProcessor());
        processors.put("levels.txt", new LevelsProcessor());
        processors.put("feed_info.txt", new FeedInfoProcessor());
        processors.put("attributions.txt", new AttributionsProcessor());
        processors.put("emissions.txt", new EmissionsProcessor());
    }
    private void registerAdvancedProcessord(){
        advanced_processors.put("agency.txt", new AgencyProcessor());
        advanced_processors.put("calendar.txt", new CalendarProcessor());
        advanced_processors.put("calendar_dates.txt", new CalendarDatesProcessor());
        advanced_processors.put("routes.txt", new RoutesProcessor());
        advanced_processors.put("stops.txt", new StopsProcessor());
        advanced_processors.put("stop_times.txt", new StopTimesProcessor());
        advanced_processors.put("translations.txt", new TranslationsProcessor());
        advanced_processors.put("trips.txt", new TripsProcessor());
        advanced_processors.put("shapes.txt", new ShapesProcessor());
        
    }

    public void loadGtfsData(String zipPath) throws SQLException, IOException {
        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("SET foreign_key_checks = 0;");
            }        
            try (ZipFile zipFile = new ZipFile(zipPath)) {
                String destPath=Environment.getInstance().dotenv.get("STORAGE_DIRECTORY")+"/gtfs";
                File destDir=new File(destPath);

                if(destDir.mkdirs()|| destDir.exists()){
                    List<File> files= ZipUtils.unzip(zipPath, destPath);

                    for (File entry : files) {
                        if (!entry.isDirectory()) {
                            processFile(conn, zipFile, entry);
                            System.out.println("Processed file: " + entry.getName());
                            entry.delete();
                            conn.commit();
                        }
                    }
                }

                destDir.delete();
            } catch (Exception e) {
                System.out.println(e.getMessage());
                conn.rollback();
                throw e;
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("SET foreign_key_checks = 1;");
            }
        }
    }

    private void processFile(Connection conn, ZipFile zipFile, File entry) throws IOException, SQLException {
        String fileName = entry.getName();
        if(advanced_processors.containsKey(entry.getName())){
            processBigFile(conn, entry);
        }else{
        GtfsFileProcessor processor = processors.get(fileName);
        if (processor != null) {
            try (InputStream stream = new FileInputStream(entry);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
                processor.process(conn, reader);
            }
        } else {
            System.err.println("Skipping unrecognized file: " + fileName);
        }
    }
    }

    private void processBigFile(Connection conn, File entry) throws IOException, SQLException {
        advanced_processors.get(entry.getName()).process(conn,entry.getAbsolutePath());
    }
}
