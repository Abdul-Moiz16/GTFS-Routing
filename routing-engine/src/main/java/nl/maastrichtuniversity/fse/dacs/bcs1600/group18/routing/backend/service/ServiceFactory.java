package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;

import javax.sql.DataSource;

public class ServiceFactory {
    private final DataSource ds;

    public ServiceFactory(DataSource ds) {
        this.ds = ds;
    }

    public GtfsService createGtfsService() {
        return new GtfsService(ds);
    }

    public RoutingService createRoutingService() {
        return new RoutingService(ds);
    }
}