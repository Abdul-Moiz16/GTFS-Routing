package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.strategy;

import java.time.LocalTime;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.model.Route;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.model.Point;

public interface RoutingStrategy {
    Route compute(Point from, Point to, LocalTime startTime);
}
