package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;


import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.Environment;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.Dao;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.SchemaManager;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.SqlRunner;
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
    private final DaoFactory daoFactory;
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

    public GtfsService(DaoFactory daoFactory) {
        SqlRunner.run( "gtfs-schema-mysql.sql");
        this.daoFactory = daoFactory;
        System.err.println("Attached dao Factory");
        registerProcessors();
    }

    private void registerProcessors() {
        try {
            processors.put("agency.txt", daoFactory.getAgencyDao());
            processors.put("calendar.txt", daoFactory.getCalendarDao());
            processors.put("calendar_dates.txt", daoFactory.getCalendarDatesDao());
            processors.put("routes.txt", daoFactory.getRouteDao());
            processors.put("stops.txt", daoFactory.getStopDao());
            processors.put("stop_times.txt", daoFactory.getStopTimeDao());
            processors.put("trips.txt", daoFactory.getTripDao());
            processors.put("shapes.txt", daoFactory.getShapeDao());
    
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    public void loadGtfsData(String zipPath) throws SQLException, IOException {
        try (Connection conn = DbConnection.getInstance()) {
            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("SET foreign_key_checks = 0;");
            }        
            try (ZipFile zipFile = new ZipFile(zipPath)) {
                // String destPath=Environment.getInstance().dotenv.get("STORAGE_DIRECTORY")+"/gtfs";
                String destPath = System.getenv("ROUTING_ENGINE_STORAGE_DIRECTORY");
                if(destPath.equals(null)){
                    destPath=System.getProperty("java.io.tempdir");
                }
                File destDir=new File(destPath);

                if(destDir.mkdirs()|| destDir.exists()){
                    List<File> files= ZipUtils.unzip(zipPath, destPath);
                    
                    for(String fileNameString :FILE_PROCESS_ORDER){
                        System.err.println("Files" + files);
                        File entry=null;
                        for(File file:files){
                            if(file.getName().equals(fileNameString)){
                                entry=file;
                            }
                        }
                        if (entry!=null) {
                            processFile(conn, zipFile, entry);
                            //System.err.println("Processed file: " + entry.getName());
                            entry.delete();
                            conn.commit();
                        }

                    }
                }

                destDir.delete();
            } catch (Exception e) {
                System.err.println(e.getMessage());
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
