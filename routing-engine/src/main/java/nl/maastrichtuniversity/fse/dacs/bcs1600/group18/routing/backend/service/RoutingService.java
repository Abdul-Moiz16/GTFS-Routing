package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;

import javax.sql.DataSource;

public class RoutingService {
    private final DataSource ds;

    public RoutingService(DataSource ds) {
        this.ds = ds;
    }

    public void findShortestPath(String fromStopId, String toStopId) {
        // TODO: Implement routing logic
    }
}