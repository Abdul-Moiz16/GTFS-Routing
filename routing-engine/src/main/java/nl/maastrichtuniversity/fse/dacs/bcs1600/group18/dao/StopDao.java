package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.model.Point;

public interface StopDao {
    /** Insert a stop record into the DB */
    void insertStop(Point location, String stopId) throws SQLException;

    /** Find nearest stops to a given point */
    List<String> findNearestStops(Point location, int limit) throws SQLException;
}
