package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.service;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao.DaoFactory;

public class ServiceFactory {
    private final DaoFactory daoFactory;

    public ServiceFactory(DaoFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    public GtfsService createGtfsService() {
        return new GtfsService(daoFactory);
    }

    public RoutingService createRoutingService() {
        return new RoutingService(daoFactory);
    }
}