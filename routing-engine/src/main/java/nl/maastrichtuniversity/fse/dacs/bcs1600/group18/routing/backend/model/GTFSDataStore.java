package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GTFSDataStore {

    public List<Stop> stops = new ArrayList<>();
    public List<StopTime> stopTimes = new ArrayList<>();
    public List<Trip> trips = new ArrayList<>();
    public List<Route> routes = new ArrayList<>();
    public List<Transfer> transfers = new ArrayList<>();
    public List<Agency> agencies = new ArrayList<>();
    public List<FeedInfo> feedInfos = new ArrayList<>();

    public Map<String, Route> routesById = new HashMap<>();
    public Map<String, Trip> tripsById = new HashMap<>();
    public Map<String, List<StopTime>> stopTimesByTripId = new HashMap<>();
}
