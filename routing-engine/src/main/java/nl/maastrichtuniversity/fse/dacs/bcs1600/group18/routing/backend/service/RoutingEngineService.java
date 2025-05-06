package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.core.AppContext;

/**
 * Service class that provides an API interface to the routing engine functionality
 */
public class RoutingEngineService {
    private final DataSource dataSource;
    private final GtfsService gtfsService;
    
    /**
     * Initializes the routing engine service with a database connection
     */
    public RoutingEngineService() {
        try {
            var ctx = AppContext.open();
            this.dataSource = ctx.dataSource();
            this.gtfsService = new GtfsService(dataSource);
            System.out.println("Routing Engine API service initialized");
        } catch (Exception e) {
            System.err.println("Failed to initialize routing engine service: " + e.getMessage());
            throw new RuntimeException("Failed to initialize routing engine service", e);
        }
    }
    
    /**
     * Loads GTFS data from a zip file
     * 
     * @param filePath Path to the GTFS zip file
     * @return CompletableFuture that completes when the data is loaded
     */
    public CompletableFuture<Boolean> loadGtfsData(String filePath) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                gtfsService.loadGtfsData(filePath);
                return true;
            } catch (Exception e) {
                System.err.println("Error loading GTFS data: " + e.getMessage());
                throw new RuntimeException("Failed to load GTFS data", e);
            }
        });
    }
    
    /**
     * Finds the shortest path between two stops
     * 
     * @param fromStopId The ID of the starting stop
     * @param toStopId The ID of the destination stop
     * @param departureTime The departure time in HH:MM:SS format
     * @return CompletableFuture with the route information
     */
    public CompletableFuture<Map<String, Object>> findRoute(String fromStopId, String toStopId, String departureTime) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                // This is a placeholder for the actual routing logic
                // You would implement this based on your routing engine's capabilities
                // For now, we'll return a dummy response
                return Map.of(
                    "fromStop", fromStopId,
                    "toStop", toStopId,
                    "departureTime", departureTime,
                    "arrivalTime", "09:30:00",
                    "duration", "01:30:00"
                );
            } catch (Exception e) {
                System.err.println("Error finding route: " + e.getMessage());
                throw new RuntimeException("Failed to find route", e);
            }
        });
    }
}