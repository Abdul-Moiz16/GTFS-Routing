package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySqlStorageFactory implements StorageFactory {
    private final String jdbcUrl;

    public MySqlStorageFactory(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    @Override
    public Connection createConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    @Override
    public StopDao createStopDao(Connection conn) {
        return new StopDao(conn);
    }
    @Override
    public RouteDao createRouteDao(Connection conn) {
        return new RouteDao(conn);
    }
    @Override
    public TripDao createTripDao(Connection conn) {
        return new TripDao(conn);
    }
    @Override
    public StopTimeDao createStopTimeDao(Connection conn) {
        return new StopTimeDao(conn);
    }
    @Override
    public ShapeDao createShapeDao(Connection conn) {
        return new ShapeDao(conn);
    }
    @Override
    public CalendarDao createCalendarDao(Connection conn) {
        return new CalendarDao(conn);
    }
    @Override
    public CalendarDateDao createCalendarDateDao(Connection conn) {
        return new CalendarDateDao(conn);
    }
    @Override
    public FareAttributeDao createFareAttributeDao(Connection conn) {
        return new FareAttributeDao(conn);
    }
    @Override
    public FareRuleDao createFareRuleDao(Connection conn) {
        return new FareRuleDao(conn);
    }
    @Override
    public TransferDao createTransferDao(Connection conn) {
        return new TransferDao(conn);
    }
    @Override
    public AgencyDao createAgencyDao(Connection conn) {
        return new AgencyDao(conn);
    }
    @Override
    public FeedInfoDao createFeedInfoDao(Connection conn) {
        return new FeedInfoDao(conn);
    }
    @Override
    public EmissionDao createEmissionDao(Connection conn) {
        return new EmissionDao(conn);
    }
    @Override
    public TranslationDao createTranslationDao(Connection conn) {
        return new TranslationDao(conn);
    }
}
