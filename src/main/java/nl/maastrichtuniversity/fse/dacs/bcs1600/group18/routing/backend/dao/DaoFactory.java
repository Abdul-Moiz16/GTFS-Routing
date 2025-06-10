package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.dao;

// Factory class for creating DAO instances
// This centralizes the creation of all DAOs
public class DaoFactory {
    
    private AgencyDao agencyDao;
    private CalendarDao calendarDao;
    private CalendarDatesDao calendarDatesDao; 
    private RouteDao routeDao;
    private StopDao stopDao;
    private StopTimeDao stopTimeDao;
    private TripDao tripDao;
    
    public DaoFactory() {
    }
    
    // Get the AgencyDao instance
    public AgencyDao getAgencyDao() {
        if (agencyDao == null) {
            agencyDao = new AgencyDao();
        }
        return agencyDao;
    }
    
    // Get the CalendarDao instance
    public CalendarDao getCalendarDao() {
        if (calendarDao == null) {
            calendarDao = new CalendarDao();
        }
        return calendarDao;
    }
    
    // Get the CalendarDatesDao instance
    public CalendarDatesDao getCalendarDatesDao() {
        if (calendarDatesDao == null) {
            calendarDatesDao = new CalendarDatesDao();
        }
        return calendarDatesDao;
    }
    
    // Get the RouteDao instance
    public RouteDao getRouteDao() {
        if (routeDao == null) {
            routeDao = new RouteDao();
        }
        return routeDao;
    }
    
    // Get the StopDao instance
    public StopDao getStopDao() {
        if (stopDao == null) {
            stopDao = new StopDao();
        }
        return stopDao;
    }
    
    // Get the StopTimeDao instance
    public StopTimeDao getStopTimeDao() {
        if (stopTimeDao == null) {
            stopTimeDao = new StopTimeDao();
        }
        return stopTimeDao;
    }
    
    // Get the TripDao instance
    public TripDao getTripDao() {
        if (tripDao == null) {
            tripDao = new TripDao();
        }
        return tripDao;
    }
    
}