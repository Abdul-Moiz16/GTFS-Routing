package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.strategy;
import java.time.LocalTime;
import java.util.List;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.model.Point;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.model.Route;

public class AStarStrategy implements RoutingStrategy {
    @Override
    public Route compute(Point from, Point to, LocalTime startTime) {
        // TODO: implement A* with a geographic heuristic
        return new Route(/* steps */ List.of());
    }
}

