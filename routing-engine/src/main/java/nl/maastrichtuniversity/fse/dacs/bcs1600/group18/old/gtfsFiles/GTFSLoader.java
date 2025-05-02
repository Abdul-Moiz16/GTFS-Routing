package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend.utilss.DateUtils;

public class GTFSLoader {
    public List<Trip> trips = new ArrayList<>();
    public List<Stop> stops = new ArrayList<>();
    public List<StopTime> stopTimes = new ArrayList<>();
    public List<Route> routes = new ArrayList<>();
    public List<Transfer> transfers = new ArrayList<>();
    public List<CalendarDate> calendarDates = new ArrayList<>();
    public List<Calendar> calendars = new ArrayList<>();
    public List<Agency> agencies = new ArrayList<>();
    public List<ShapePoint> shapes = new ArrayList<>();
    public List<FeedInfo> feedInfos = new ArrayList<>();
    public List<FareAttribute> fareAttributes = new ArrayList<>();
    public List<FareRule> fareRules = new ArrayList<>();
    public List<Translation> translations = new ArrayList<>();
    public List<Emission> emissions = new ArrayList<>();

    public void load(String zipFilename) throws IOException {

        ZipFile zipFile = new ZipFile(zipFilename);

            String[] filesToLoad = {
                "agency.txt", "calendar.txt", "calendar_dates.txt", "emissions.txt",
                "fare_attributes.txt", "fare_rules.txt", "feed_info.txt", "routes.txt",
                "shapes.txt", "stop_times.txt", "stops.txt", "transfers.txt",
                "translations.txt", "trips.txt"
            };
        
            for (String file : filesToLoad) {
                readSample(zipFile, file);
            }
            loadAgencies(zipFile);
            loadServiceCalendars(zipFile);
            loadCalendarDates(zipFile);
            loadEmissions(zipFile);
            loadFareAttributes(zipFile);
            loadFareRules(zipFile);
            loadFeedInfo(zipFile);
            loadRoutes(zipFile);
            loadShapes(zipFile);
            loadStops(zipFile);
            loadTransfers(zipFile);
            loadTranslations(zipFile);
            loadTrips(zipFile);
            loadStopTimes(zipFile);

            System.err.println(" GTFS file loaded successfully.");
        
    }
    private void readSample(ZipFile zipFile, String name) throws IOException {
        ZipEntry entry = zipFile.getEntry(name);
        if (entry == null) {
            System.err.println("[Missing] " + name);
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
            System.err.println("Reading " + name + ":");
            String line;
            int count = 0;
           // while ((line = reader.readLine()) != null && count < 2) {
           //     System.err.println("  " + line);
           //     count++;
           // }
           // System.err.println();
        }
    }
    private void loadAgencies(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("agency.txt");
        if (entry == null) {
            System.err.println("[Missing] agency.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 7) {
                    Agency agency = new Agency(
                        parts[0], parts[1], parts[2], parts[3],
                        parts[4], parts[5], parts[6]
                    );
                    agencies.add(agency);
                    //System.err.println("Agency loaded: " + agency);
                }
            }
        }
    }
    private void loadServiceCalendars(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("calendar.txt");
        if (entry == null) {
            System.err.println("[Missing] calendar.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 10) {
                    Calendar calendar = new Calendar(
                        parts[0],
                        Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3]),
                        Integer.parseInt(parts[4]),
                        Integer.parseInt(parts[5]),
                        Integer.parseInt(parts[6]),
                        Integer.parseInt(parts[7]),
                        DateUtils.formatDate(parts[8]),
                        DateUtils.formatDate(parts[9])
                    );
                    calendars.add(calendar);
                    //System.err.println("Calendar loaded: " + calendar);
                }
            }
        }
    }
    private void loadCalendarDates(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("calendar_dates.txt");
        if (entry == null) {
            System.err.println("[Missing] calendar_dates.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 3) {
                    // Parse the date string into a CalendarDate object
                    String serviceID= parts[0];
                    String dateString = parts[1];
                    String exceptionTypeString = parts[2];
                    // Convert the date string to a CalendarDate object
                    String year= dateString.substring(0, 4);
                    String month= dateString.substring(4, 6);
                    String day= dateString.substring(6, 8);

                    Date dateObj = Date.valueOf(year + "-" + month + "-" + day);
                    int exceptionType = Integer.parseInt(exceptionTypeString);
                    CalendarDate date = new CalendarDate(
                        serviceID, dateObj, exceptionType
                    );
                    calendarDates.add(date);
                    System.err.println("CalendarDate loaded: " + date);
                }
            }
        }
    }
    private void loadEmissions(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("emissions.txt");
        if (entry == null) {
            System.err.println("[Missing] emissions.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 6) {
                    Emission emission = new Emission(
                        parts[0], parts[1], parts[2], parts[3],
                        Double.parseDouble(parts[4]), Double.parseDouble(parts[5])
                    );
                    emissions.add(emission);
                    //System.err.println("Emission loaded: " + emission);
                }
            }
        }
    }
    private void loadFareAttributes(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("fare_attributes.txt");
        if (entry == null) {
            System.err.println("[Missing] fare_attributes.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip
            String line;
    
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1); // -1 to preserve empty fields
    
                if (parts.length >= 6) {
                    FareAttribute attribute = new FareAttribute(
                        parts[0],
                        Double.parseDouble(parts[1]),
                        parts[2],
                        Integer.parseInt(parts[3]),
                        parts[4].isEmpty() ? null : Integer.parseInt(parts[4]),
                        Integer.parseInt(parts[5])
                    );
                    fareAttributes.add(attribute);
                    //System.err.println("FareAttribute loaded: " + attribute);
                }
            }
        }
    }
    private void loadFareRules(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("fare_rules.txt");
        if (entry == null) {
            System.err.println("[Missing] fare_rules.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 5) {
                    FareRule rule = new FareRule(
                        parts[0],
                        parts[1],
                        parts[2],
                        parts[3],
                        parts[4] // can be empty
                    );
                    fareRules.add(rule);
                    //System.err.println("FareRule loaded: " + rule);
                }
            }
        }
    }
    private void loadFeedInfo(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("feed_info.txt");
        if (entry == null) {
            System.err.println("[Missing] feed_info.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 6) {
                    // Parse the date string into a FeedInfo object
                    String publisherName = parts[0];
                    String publisherUrl = parts[1];
                    String language = parts[2];
                    // Convert the date string to a Date object
                    String startDateString = parts[3];
                    String endDateString = parts[4];

                    Date startDate = DateUtils.formatDate(startDateString);
                    Date endDate = DateUtils.formatDate(endDateString);

                    String version = parts[5];
                    FeedInfo info = new FeedInfo(
                        publisherName, publisherUrl, language, startDate,
                        endDate, version
                    );
                    feedInfos.add(info);
                    //System.err.println("FeedInfo loaded: " + info);
                }
            }
        }
    }
    private void loadRoutes(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("routes.txt");
        if (entry == null) {
            System.err.println("[Missing] routes.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 7) {
                    try {
                        Route route = new Route(
                            parts[0], parts[1], parts[2], parts[3],
                            parts[4], Integer.parseInt(parts[5]), parts[6]
                        );
                        routes.add(route);
                        //System.err.println("Route loaded: " + route);
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing route_type: " + parts[5]);
                    }
                }
            }
        }
    }
    private void loadShapes(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("shapes.txt");
        if (entry == null) {
            System.err.println("[Missing] shapes.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 5) {
                    try {
                        ShapePoint point = new ShapePoint(
                            parts[0],
                            Double.parseDouble(parts[1]),
                            Double.parseDouble(parts[2]),
                            Integer.parseInt(parts[3]),
                            Double.parseDouble(parts[4])
                        );
                        shapes.add(point);
                        //System.err.println("ShapePoint loaded: " + point);
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing shape point: " + line);
                    }
                }
            }
        }
    }
    private void loadStopTimes(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("stop_times.txt");
        if (entry == null) {
            System.err.println("[Missing] stop_times.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 10) {
                    try {
                        String tripId = parts[0];
                        Time arrivalTime = DateUtils.formatTime(parts[1]);
                        Time departureTime = DateUtils.formatTime(parts[2]);
                        String stopId = parts[3];
                        int stopSequence = safeParseInt(parts[4]);
                        String stopHeadsign = parts[5];
                        int pickupType = safeParseInt(parts[6]);
                        int dropOffType = safeParseInt(parts[7]);
                        double shapeDistTraveled = safeParseDouble(parts[8]);
                        int timepoint = safeParseInt(parts[9]);
                        
    
                        StopTime stopTime = new StopTime(
                            tripId, arrivalTime, departureTime, stopId,
                            stopSequence, stopHeadsign, pickupType,
                            dropOffType, shapeDistTraveled, timepoint
                        );
                        stopTimes.add(stopTime);
                        //System.err.println("StopTime loaded: " + stopTime);
                    } catch (Exception e) {
                        System.err.println("Error parsing stop_times.txt: " + line);
                    }
                } else {
                    System.err.println("Invalid line (too few columns): " + line);
                }
            }
        }
    }
    private void loadStops(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("stops.txt");
        if (entry == null) {
            System.err.println("[Missing] stops.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 14) {
                    try {
                        String stopId = parts[0];
                        String stopCode = parts[1];
                        String stopName = parts[2];
                        String stopDesc = parts[3];
                        double stopLat = safeParseDouble(parts[4]);
                        double stopLon = safeParseDouble(parts[5]);
                        String zoneId = parts[6];
                        String stopUrl = parts[7];
                        int locationType = safeParseInt(parts[8]);
                        String parentStation = parts[9];
                        int wheelchairBoarding = safeParseInt(parts[10]);
                        int platformCode = safeParseInt(parts[11]);
                        String vehicleType = parts[12];
                        double radius = safeParseDouble(parts[13]);
    
                        Stop stop = new Stop(
                            stopId, stopCode, stopName, stopDesc, stopLat, stopLon, zoneId,
                            stopUrl, locationType, parentStation, wheelchairBoarding,
                            platformCode, vehicleType, radius
                        );
                        stops.add(stop);
                        //System.err.println("Stop loaded: " + stop);
                    } catch (Exception e) {
                        System.err.println("Error parsing line in stops.txt: " + line);
                    }
                } else {
                    System.err.println("Invalid line in stops.txt (too few columns): " + line);
                }
            }
        }
    }
    private void loadTransfers(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("transfers.txt");
        if (entry == null) {
            System.err.println("[Missing] transfers.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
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
                        transfers.add(transfer);
                        //System.err.println("Transfer loaded: " + transfer);
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid number in transfers.txt: " + line);
                    }
                }
            }
        }
    }
    private void loadTranslations(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("translations.txt");
        if (entry == null) {
            System.err.println("[Missing] translations.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // Skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 7) {
                    Translation translation = new Translation(
                        parts[0], 
                        parts[1], 
                        parts[2], 
                        parts[3], 
                        parts[4], 
                        parts[5], 
                        parts[6]  
                    );
                    translations.add(translation);
                    //System.err.println("Translation loaded: " + translation);
                }
            }
        }
    }
    private void loadTrips(ZipFile zipFile) throws IOException {
        ZipEntry entry = zipFile.getEntry("trips.txt");
        if (entry == null) {
            System.err.println("[Missing] trips.txt");
            return;
        }
    
        try (InputStream stream = zipFile.getInputStream(entry);
             BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
    
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);
                try {
                    int directionId = Integer.parseInt(parts[4].trim());
                    int wheelchair = Integer.parseInt(parts[6].trim());
                    int bikes = Integer.parseInt(parts[7].trim());
                    int maxDelay = Integer.parseInt(parts[8].trim());
    
                    Trip trip = new Trip(
                        parts[0], parts[1], parts[2], parts[3],
                        directionId, parts[5], wheelchair, bikes, maxDelay
                    );
                    trips.add(trip);
                    //System.err.println("Trip loaded: " + trip);
                } catch (NumberFormatException e) {
                    //System.err.println("Invalid number in trips.txt: " + line);
                }
            }
        }
    }
    
    
    private int safeParseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    private double safeParseDouble(String s) {
        try {
            return Double.parseDouble(s.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
