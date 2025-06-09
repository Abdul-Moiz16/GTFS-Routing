package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils;

import java.util.List;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.Stop;


public class GeoUtils {

    // Finds the closest stop to a given lat/lon from a list of stops
    public static Stop findClosestStop(List<Stop> stops, double lat, double lon) {
        Stop closest = null;
        double minDistance = Double.MAX_VALUE;

        for (Stop stop : stops) {
            if (stop == null) {
                System.err.println("Found null stop!");
                continue;
            }

            double stopLat = stop.getLat();
            double stopLon = stop.getLon();
            double d = haversine(lat, lon, stopLat, stopLon);

            if (d < minDistance) {
                minDistance = d;
                closest = stop;
            }
        }

        return closest;
    }

    // Haversine distance between two lat/lon points
    public static double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of the earth in km
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
    public static double calculateWalkingDuration(double lat1, double lon1, double lat2, double lon2, double walkingSpeedKmh) {
        double distanceKm = haversine(lat1, lon1, lat2, lon2);
        return (distanceKm / walkingSpeedKmh) * 60.0; // Convert hours to minutes
    }
    
}

