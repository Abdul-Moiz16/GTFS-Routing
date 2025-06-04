//package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.frontend;
//
//import com.opencsv.CSVReader;
//
//import java.io.InputStreamReader;
//import java.io.Reader;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.stream.Collectors;
//
//public class StopSearcher {
//
//    private final List<Stop> stopList = new ArrayList<>();
//
//    public StopSearcher(String csvPath) {
//        loadStops(csvPath);
//    }
//
//    private void loadStops(String path) {
//        try (Reader reader = new InputStreamReader(getClass().getResourceAsStream(path));
//             CSVReader csvReader = new CSVReader(reader)) {
//
//            List<String[]> rows = csvReader.readAll();
//            for (int i = 1; i < rows.size(); i++) { // Skip header
//                String[] parts = rows.get(i);
//                if (parts.length < 6) continue;
//
//                String name = parts[2].replaceAll("\"", "").trim(); // stop_name
//                double lat = Double.parseDouble(parts[4].trim());   // stop_lat
//                double lon = Double.parseDouble(parts[5].trim());   // stop_lon
//
//                stopList.add(new Stop(id, name, lat, lon));
//            }
//        } catch (Exception e) {
//            System.err.println("Error loading stops: " + e.getMessage());
//        }
//    }
//
//    public List<Stop> search(String query) {
//        if (query == null || query.isEmpty()) return List.of();
//        return stopList.stream()
//                .filter(stop -> stop.getName().toLowerCase().contains(query.toLowerCase()))
//                .collect(Collectors.toList());
//    }
//}
