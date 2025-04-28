package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.Connection;
import java.sql.SQLException;

public interface StorageFactory {
    /* Open and return a JDBC Connection */
    Connection createConnection() throws SQLException;

    /* Create DAO for each file */
    StopDao createAgencyDao(Connection conn);
    StopDao createCalendarDao(Connection conn);
    StopDao createCalendarDateDao(Connection conn);
    StopDao createEmissionDao(Connection conn);
    StopDao createFareAttributeDao(Connection conn);
    StopDao createFareRuleDao(Connection conn);
    StopDao createFeedInfoDao(Connection conn);
    StopDao createRouteDao(Connection conn);
    StopDao createShapeDao(Connection conn);
    StopDao createStopDao(Connection conn);
    StopDao createStopTimeDao(Connection conn);
    StopDao createTransferDao(Connection conn);
    StopDao createTranslationDao(Connection conn);
    StopDao createTripDao(Connection conn);
}