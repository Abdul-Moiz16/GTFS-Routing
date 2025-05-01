package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.Connection;
import java.sql.SQLException;

public interface StorageFactory {
    /* Open and return a JDBC Connection */
    Connection createConnection() throws SQLException;

    /* Create DAO for each file */
    AgencyDao createAgencyDao(Connection conn);
    CalendarDao createCalendarDao(Connection conn);
    CalendarDateDao createCalendarDateDao(Connection conn);
    EmissionDao createEmissionDao(Connection conn);
    FareAttributeDao createFareAttributeDao(Connection conn);
    FareRuleDao createFareRuleDao(Connection conn);
    FeedInfoDao createFeedInfoDao(Connection conn);
    RouteDao createRouteDao(Connection conn);
    ShapeDao createShapeDao(Connection conn);
    StopDao createStopDao(Connection conn);
    StopTimeDao createStopTimeDao(Connection conn);
    TransferDao createTransferDao(Connection conn);
    TranslationDao createTranslationDao(Connection conn);
    TripDao createTripDao(Connection conn);
}