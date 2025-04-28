package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.cli;

import java.util.Map;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.strategy.RoutingStrategy;

public class RouteCommand implements Command {
    private final RoutingStrategy strategy;

    public RouteCommand(RoutingStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public Object execute(Object request) {
        // TODO: parse source/dest/startTime, call strategy.compute(...), return List<RouteStep>
        return Map.of("ok", /* List<RouteStep> */ null);
    }
}