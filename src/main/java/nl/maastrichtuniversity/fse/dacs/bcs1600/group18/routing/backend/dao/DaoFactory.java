package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

import javax.sql.DataSource;

/**
 * Factory class for creating DAO instances.
 * This centralizes the creation of all DAOs and ensures they share the same DataSource.
 */
public class DaoFactory {
    
    // DAO instances - lazily initialized
    private AgencyDao agencyDao;
    private CalendarDao calendarDao;
    private CalendarDatesDao calendarDatesDao; 
    private RouteDao routeDao;
    private ShapeDao shapeDao;
    private StopDao stopDao;
    private StopTimeDao stopTimeDao;
    private TripDao tripDao;
    private TransferDao transferDao;
    
    /**
     * Creates a new DaoFactory with the specified DataSource.
     * 
     * @param dataSource The DataSource to be used by all DAOs
     */
    public DaoFactory() {
    }
    
    /**
     * Get the AgencyDao instance.
     * 
     * @return The AgencyDao
     */
    public AgencyDao getAgencyDao() {
        if (agencyDao == null) {
            agencyDao = new AgencyDao();
        }
        return agencyDao;
    }
    
    /**
     * Get the CalendarDao instance.
     * 
     * @return The CalendarDao
     */
    public CalendarDao getCalendarDao() {
        if (calendarDao == null) {
            calendarDao = new CalendarDao();
        }
        return calendarDao;
    }
    
    /**
     * Get the CalendarDatesDao instance.
     * 
     * @return The CalendarDatesDao
     */
    public CalendarDatesDao getCalendarDatesDao() {
        if (calendarDatesDao == null) {
            calendarDatesDao = new CalendarDatesDao();
        }
        return calendarDatesDao;
    }
    
    /**
     * Get the RouteDao instance.
     * 
     * @return The RouteDao
     */
    public RouteDao getRouteDao() {
        if (routeDao == null) {
            routeDao = new RouteDao();
        }
        return routeDao;
    }
    
    /**
     * Get the ShapeDao instance.
     * 
     * @return The ShapeDao
     */
    public ShapeDao getShapeDao() {
        if (shapeDao == null) {
            shapeDao = new ShapeDao();
        }
        return shapeDao;
    }
    
    /**
     * Get the StopDao instance.
     * 
     * @return The StopDao
     */
    public StopDao getStopDao() {
        if (stopDao == null) {
            stopDao = new StopDao();
        }
        return stopDao;
    }
    
    /**
     * Get the StopTimeDao instance.
     * 
     * @return The StopTimeDao
     */
    public StopTimeDao getStopTimeDao() {
        if (stopTimeDao == null) {
            stopTimeDao = new StopTimeDao();
        }
        return stopTimeDao;
    }
    
    /**
     * Get the TripDao instance.
     * 
     * @return The TripDao
     */
    public TripDao getTripDao() {
        if (tripDao == null) {
            tripDao = new TripDao();
        }
        return tripDao;
    }
    
    /**
     * Get the TransferDao instance.
     * 
     * @return The TransferDao
     */
    public TransferDao getTransferDao() {
        if (transferDao == null) {
            transferDao = new TransferDao();
        }
        return transferDao;
    }
}