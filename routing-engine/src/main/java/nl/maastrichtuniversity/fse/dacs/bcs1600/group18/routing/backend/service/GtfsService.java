package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.Environment;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao.AgencyDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao.CalendarDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao.CalendarDatesDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao.Dao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao.RouteDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao.StopDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao.StopTimeDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao.TripDao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils.ZipUtils;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipFile;

public class GtfsService {
    private final DataSource ds;
    private final Map<String, Dao<?,?>> processors = new HashMap<>();

    private static final List<String> FILE_PROCESS_ORDER = List.of(
        "agency.txt",
        "calendar.txt",
        "calendar_dates.txt",
        "routes.txt",
        "trips.txt",
        "stops.txt",
        "stop_times.txt",
        "shapes.txt"
    );

    public GtfsService(DataSource ds) {
        this.ds = ds;
        registerProcessors();
    }

    private void registerProcessors() {
        processors.put("agency.txt", new AgencyDao(ds));
        processors.put("calendar.txt", new CalendarDao(ds));
        processors.put("calendar_dates.txt", new CalendarDatesDao(ds));
        processors.put("routes.txt", new RouteDao(ds));
        processors.put("stops.txt", new StopDao(ds));
        processors.put("stop_times.txt", new StopTimeDao(ds));
        processors.put("trips.txt", new TripDao(ds));
        //processors.put("shapes.txt", new ShapesDao());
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
                    
                    for(String fileNameString :FILE_PROCESS_ORDER){
                        File entry=files.stream().filter((file)->file.getName().equals(fileNameString)).findFirst().orElse(null);
                        if (!entry.isDirectory()) {
                            processFile(conn, zipFile, entry);
                            System.out.println("Processed file: " + entry.getName());
                            entry.delete();
                            conn.commit();
                        }

                    }
                    // for (File entry : files) {
                    //     if (!entry.isDirectory()) {
                    //         processFile(conn, zipFile, entry);
                    //         System.out.println("Processed file: " + entry.getName());
                    //         entry.delete();
                    //         conn.commit();
                    //     }
                    // }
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
        Dao<?,?> processor = processors.get(fileName);
        if (processor != null) {
            processor.bulkLoad(entry.getAbsolutePath());
        } else {
            System.err.println("Skipping unrecognized file: " + fileName);
        }
    }
    
}
