package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipUtils {
    private static final List<String> FILE_PROCESS_ORDER = List.of(
            "agency.txt",
            "calendar.txt",
            "calendar_dates.txt",
            "routes.txt",
            "trips.txt",
            "stops.txt",
            "stop_times.txt",
            "shapes.txt");

    public static List<File> unzip(String zipFile, String destFolder) throws IOException {
        List<File> files = new ArrayList<>();
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            byte[] buffer = new byte[1024];
            while ((entry = zis.getNextEntry()) != null) {
                if (FILE_PROCESS_ORDER.contains(entry.getName())) {
                    File newFile = new File(destFolder + File.separator + entry.getName());
                    if (entry.isDirectory()) {
                        newFile.mkdirs();
                    } else {
                        new File(newFile.getParent()).mkdirs();
                        try (FileOutputStream fos = new FileOutputStream(newFile)) {
                            int length;
                            while ((length = zis.read(buffer)) > 0) {
                                fos.write(buffer, 0, length);
                            }
                        }
                        files.add(newFile);
                    }
                }
            }
        }
        return files;
    }

    public static void main(String[] args) {
        try {
            // Zip files
            String zipFileName = "/Users/paddu/Downloads/hsl.zip";

            // Unzip files
            String destinationFolder = "/Users/paddu/Uni_Projects/group18/routing-engine/src/tmp";
            unzip(zipFileName, destinationFolder);
            System.err.println("Files unzipped successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
