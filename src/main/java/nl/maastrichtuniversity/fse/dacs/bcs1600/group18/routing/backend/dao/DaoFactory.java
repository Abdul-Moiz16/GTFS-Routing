package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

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
    private StopDao stopDao;
    private StopTimeDao stopTimeDao;
    private TripDao tripDao;
    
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
    
}