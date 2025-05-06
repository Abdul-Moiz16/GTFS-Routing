package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.loaders;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Transfer;

public class TransfersLoader {

    public void load(ZipFile zipFile, GTFSDataStore data) throws IOException {
        ZipEntry entry = zipFile.getEntry("transfers.txt");
        if (entry == null) {
            System.err.println("[Missing] transfers.txt");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(entry)))) {
            String header = reader.readLine(); // skip header
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 4) {
                    try {
                        Transfer transfer = new Transfer(
                            parts[0],
                            parts[1],
                            Integer.parseInt(parts[2]),
                            parts[3].isEmpty() ? 0 : Integer.parseInt(parts[3])
                        );
                        data.transfers.add(transfer);
                        //System.err.println("Transfer loaded: " + transfer);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid number in transfers.txt: " + line);
                    }
                }
            }
        }
    }
}
