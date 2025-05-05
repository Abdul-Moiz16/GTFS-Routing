package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.AgencyProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.AttributionsProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.CalendarDatesProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.CalendarProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.EmissionsProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.FareAttributesProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.FareRulesProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.FeedInfoProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.FrequenciesProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.GtfsFileProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.LevelsProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.PathwaysProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.RoutesProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.ShapesProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.StopTimesProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.StopsProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.TransfersProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.TranslationsProcessor;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.service.GTFSProcessors.TripsProcessor;

public class GtfsService {
    private final DataSource ds;
    private final Map<String, GtfsFileProcessor> processors = new HashMap<>();

    public GtfsService(DataSource ds) {
        this.ds = ds;
        registerProcessors();
    }

    private void registerProcessors() {
        processors.put("agency.txt", new AgencyProcessor());
        processors.put("stops.txt", new StopsProcessor());
        processors.put("routes.txt", new RoutesProcessor());
        processors.put("calendar.txt", new CalendarProcessor());
        processors.put("calendar_dates.txt", new CalendarDatesProcessor());
        processors.put("trips.txt", new TripsProcessor());
        processors.put("stop_times.txt", new StopTimesProcessor());
        processors.put("frequencies.txt", new FrequenciesProcessor());
        processors.put("fare_attributes.txt", new FareAttributesProcessor());
        processors.put("fare_rules.txt", new FareRulesProcessor());
        processors.put("shapes.txt", new ShapesProcessor());
        processors.put("transfers.txt", new TransfersProcessor());
        processors.put("pathways.txt", new PathwaysProcessor());
        processors.put("levels.txt", new LevelsProcessor());
        processors.put("feed_info.txt", new FeedInfoProcessor());
        processors.put("translations.txt", new TranslationsProcessor());
        processors.put("attributions.txt", new AttributionsProcessor());
        processors.put("emissions.txt", new EmissionsProcessor());
    }

    public void loadGtfsData(String zipPath) throws SQLException, IOException {
        try (Connection conn = ds.getConnection()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("SET foreign_key_checks = 0;");
            }        
            try (ZipFile zipFile = new ZipFile(zipPath)) {
                for (ZipEntry entry : zipFile.stream().toList()) {
                    if (!entry.isDirectory()) {
                        processFile(conn, zipFile, entry);
                        System.out.println("Processed file: " + entry.getName());
                        conn.commit();
                    }
                }
                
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

    private void processFile(Connection conn, ZipFile zipFile, ZipEntry entry) throws IOException, SQLException {
        String fileName = entry.getName();
        GtfsFileProcessor processor = processors.get(fileName);
        if (processor != null) {
            try (InputStream stream = zipFile.getInputStream(entry);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
                processor.process(conn, reader);
            }
        } else {
            System.err.println("Skipping unrecognized file: " + fileName);
        }
    }
}