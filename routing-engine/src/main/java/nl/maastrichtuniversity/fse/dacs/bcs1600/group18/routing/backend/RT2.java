package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.Map;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.core.AppContext;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.Graph;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.graph.GraphBuilder;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSDataStore;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.GTFSLoader;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service.GtfsService;

public class RT2 {
    private JSONReader requestReader = new JSONReader(new InputStreamReader(System.in));
    private JSONWriter<OutputStreamWriter> responseWriter = new JSONWriter<>(new OutputStreamWriter(System.out));
    

    public static void main(String[] args) throws IOException {
        new RT2().run();
    }
 
    public void run() throws IOException {
        try (var ctx = AppContext.open()) {
            System.out.println("GTFS schema up – backend starting");
            
            // Initialize the GTFS service
            GtfsService service = new GtfsService(ctx.dataSource());

            //GTFSLOADER TO POPULATE GRAPH USING OBJECTS

            GTFSLoader loader = new GTFSLoader();
            loader.load("C:\\Users\\imoiz\\OneDrive\\Desktop\\Project1-2\\group18\\routing-engine\\src\\main\\java\\n" + //
                                "l\\maastrichtuniversity\\fse\\dacs\\bcs1600\\group18\\backend\\utils\\hsl.zip"); // Load the zip file
            
            GTFSDataStore data = loader.data; // Access the public field after loading
            
            GraphBuilder graphBuilder = new GraphBuilder(data);
            Graph graph = graphBuilder.buildGraph();

            System.out.println("Total nodes in graph: " + graph.getNodeCount());
            System.out.println("Total edges in graph: " + graph.getEdgeCount());

            graph.printGraph();
            
            System.err.println("Starting");
        while (true) {
            Object json;
            try {
                json = requestReader.read();
            } catch (JSONSyntaxError e) {
                sendError("Bad JSON input");
                break;
            } catch (EOFException e) {
                System.err.println("End of input detected");
                break;
            }
            if (json instanceof Map<?, ?>) {
                Map<?, ?> request = (Map<?, ?>) json;
                // ping
                if (request.containsKey("ping")) {
                    sendOk(Map.of("pong", request.get("ping")));
                    continue;
                }
                // load
                if (request.containsKey("load")) {

                    Object file = request.get("load");

                    if (file instanceof String filename) {
                        try {
                            
                            service.loadGtfsData(filename);

                            sendOk("loaded");
                            
                        } catch (Exception e) {
                            sendError("File not found");
                            break;
                        }
                        continue;
                    }
                }
                if (request.containsKey("routeFrom") && request.containsKey("to") && request.containsKey("startingAt")) {
                    // routeRequest();
                    continue;
                }
            }
            sendError("Bad request");
        }
        }
        
    }
    private void routeRequest(Map<?, ?> request){
        // try {
        //     Map<String, Object> routeFrom = (Map<String, Object>) request.get("routeFrom");
        //     Map<String, Object> to = (Map<String, Object>) request.get("to");
        //     String startingAt = request.get("startingAt").toString();
    
        //     // Debug print for sanity check
        //     //System.err.println("routeFrom = " + routeFrom);
        //     //System.err.println("to = " + to);
        //     //System.err.println("startingAt = " + startingAt);
    
        //     // Extract lat/lon from routeFrom
        //     double fromLat = ((Number) routeFrom.get("lat")).doubleValue();
        //     double fromLon = ((Number) routeFrom.get("lon")).doubleValue();
    
        //     // Extract lat/lon from to
        //     double toLat = ((Number) to.get("lat")).doubleValue();
        //     double toLon = ((Number) to.get("lon")).doubleValue();
    
        //     // Debug print extracted coordinates
        //     //System.err.printf("Parsed from: (%.6f, %.6f)\n", fromLat, fromLon);
        //     //System.err.printf("Parsed to:   (%.6f, %.6f)\n", toLat, toLon);
    
        //     // Call closest stop logic or route computation
        //     // Find closest stop for the starting point
        //     Stop fromStop = GeoUtils.findClosestStop(loader.data.stops, fromLat, fromLon);
        //     Stop toStop = GeoUtils.findClosestStop(loader.data.stops, toLat, toLon);
            
            


        //     // Debug print: show the closest stops found
        //     System.err.println("\n Closest stop to FROM location: " + fromStop.getStopName() + " - (" + fromStop.getLat() + ", " + fromStop.getLon() + ")");
        //     System.err.println("\n Closest stop to TO location: " + toStop.getStopName() + " - (" + toStop.getLat() + ", " + toStop.getLon() + ")");

        //     double walkDistance = GeoUtils.haversine(fromLat, fromLon, fromStop.getLat(), fromStop.getLon());
        //     //System.err.printf("User must walk %.2f km to closest stop\n", walkDistance);

        //     // Calculate walking distance in km
        //     double walkDistanceKm = GeoUtils.haversine(fromLat, fromLon, fromStop.getLat(), fromStop.getLon());

        //     // Walking speed is 5 km/h → 5000 meters/hour → 83.33 meters/minute
        //     // Duration (in minutes) = distance (km) / speed (km/min)
        //     int walkDurationMin = (int) Math.ceil(walkDistanceKm / (5.0 / 60.0));  // 5 km/h

        //     System.err.printf("\n Walking distance to first stop: %.2f km (~%d minutes)\n", walkDistanceKm, walkDurationMin);

        //     //trip search logic
        //     //System.err.println("DEBUG: Total stopTimes loaded = " + loader.stopTimes.size());


        //     String tripId = null;
        //     //int loopCounter = 0;


        //     for (StopTime fromTime : loader.data.stopTimes) {
        //         // loopCounter++;
        //         // if (loopCounter % 10000 == 0) {
        //         //     System.err.println("Checked fromTime entries: " + loopCounter);
        //         // }

        //         if (!fromTime.getStopId().equals(fromStop.getStopId())) continue;

        //         String candidateTripId = fromTime.getTripId();
        //         int fromSeq = fromTime.getStopSequence();

        //         List<StopTime> toTimes = loader.data.stopTimesByTripId.get(candidateTripId);

        //         if (toTimes == null) continue;

        //         for (StopTime toTime : toTimes) {

        //             if (!toTime.getTripId().equals(candidateTripId)) continue;
        //             if (!toTime.getStopId().equals(toStop.getStopId())) continue;

        //             int toSeq = toTime.getStopSequence();

        //             if (toSeq > fromSeq) {
        //                 tripId = candidateTripId;
        //                 break;
        //             }
        //         }

        //         if (tripId != null) break;
        //     }
           
        
        //     // Check if tripId was found
        //     if (tripId == null) {
        //         // String jsonOutWalk = "{\n" +
        //         // "  \"ok\": [\n" +
        //         // "    {\n" +
        //         // "      \"mode\": \"walk\",\n" +
        //         // "      \"to\": {\"lat\": " + fromStop.getLat() + ", \"lon\": " + fromStop.getLon() + "},\n" +
        //         // "      \"duration\": " + walkDurationMin + "\n" +
        //         // "      \"startTime\": \"" + startingAt + "\"\n" + 
        //         // "    }" ;
        //         // System.out.println(jsonOutWalk); 
        //         sendError("No valid trip found from " + fromStop.getStopName() + " to " + toStop.getStopName());
        //         continue;
        //     }    

        //     if (tripId != null) {
        //         System.err.println("\n Trip ID found: " + tripId);

        //         Trip trip = loader.data.tripsById.get(tripId);
        //         Route route = loader.data.routesById.get(trip.getRouteId());

        //         List<StopTime> tripTimes = loader.data.stopTimesByTripId.get(tripId);
               

                 
        //         StopTime departureStopTime = null;
        //         StopTime arrivalStopTime = null;

        //         for (StopTime st : tripTimes) {
        //             if (st.getStopId().equals(fromStop.getStopId())) {
        //                 departureStopTime = st;
        //             } else if (st.getStopId().equals(toStop.getStopId())) {
        //                 arrivalStopTime = st;
        //             }
        //         }
        //         if (departureStopTime == null || arrivalStopTime == null) {
        //             System.err.println("Could not find departure or arrival StopTime for the trip.");
        //             return;
        //         }
                
        //         LocalTime depTime = LocalTime.parse(departureStopTime.getDepartureTime());
        //         LocalTime arrTime = LocalTime.parse(arrivalStopTime.getArrivalTime());
        //         long rideDurationMin = Duration.between(depTime, arrTime).toMinutes();

        //         if(walkDurationMin == 0) {

        //             Map<String, Object> rideStep = new LinkedHashMap<>();
        //             rideStep.put("mode", "ride");
        //             rideStep.put("to", Map.of("lat", toStop.getLat(), "lon", toStop.getLon()));
        //             rideStep.put("duration", rideDurationMin);
        //             rideStep.put("startTime", departureStopTime.getDepartureTime());
        //             rideStep.put("stop", toStop.getStopName());
                    
        //             Map<String, String> routeInfo = new LinkedHashMap<>();
        //             routeInfo.put("operator", "Helsingin seudun liikenne");
        //             routeInfo.put("shortName", route.getShortName());
        //             routeInfo.put("longName", route.getLongName());
        //             routeInfo.put("headSign", trip.getHeadSign());
                    
        //             rideStep.put("route", routeInfo);
                    
        //             // Final JSON structure with just one ride step
        //             Map<String, Object> response = Map.of("ok", List.of(rideStep));
                    
        //             responseWriter.write(response);
        //             responseWriter.getWriter().write('\n');
        //             responseWriter.getWriter().flush();
                    

        //         } else{
        //                 Map<String, Object> walkStep = new LinkedHashMap<>();
        //                 walkStep.put("mode", "walk");
        //                 walkStep.put("to", Map.of("lat", fromStop.getLat(), "lon", fromStop.getLon()));
        //                 walkStep.put("duration", walkDurationMin);
        //                 walkStep.put("startTime", startingAt);

        //                 Map<String, Object> rideStep = new LinkedHashMap<>();
        //                 rideStep.put("mode", "ride");
        //                 rideStep.put("to", Map.of("lat", toStop.getLat(), "lon", toStop.getLon()));
        //                 rideStep.put("duration", rideDurationMin);
        //                 rideStep.put("startTime", departureStopTime.getDepartureTime());
        //                 rideStep.put("stop", toStop.getStopName());

        //                 Map<String, String> routeInfo = new LinkedHashMap<>();
        //                 routeInfo.put("operator", "Helsingin seudun liikenne");
        //                 routeInfo.put("shortName", route.getShortName());
        //                 routeInfo.put("longName", route.getLongName());
        //                 routeInfo.put("headSign", trip.getHeadSign());

        //                 rideStep.put("route", routeInfo);

        //                 List<Object> steps = new ArrayList<>();
        //                 if (walkDurationMin > 0) steps.add(walkStep);
        //                 steps.add(rideStep);

        //                 Map<String, Object> response = Map.of("ok", steps);

        //                 responseWriter.write(response);
        //                 responseWriter.getWriter().write('\n');
        //                 responseWriter.getWriter().flush();
                
        //         }                        
            
        //     }
            

        // } catch (Exception e) {
        //     sendError("Invalid or malformed coordinates: " + e.getMessage());
        // }
    }

    private void sendOk(Object value) throws IOException {
        responseWriter.write(Map.of("ok", value));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }

    private void sendError(String message) throws IOException {
        responseWriter.write(Map.of("error", message));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }
}
