package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.model;

import java.util.List;

public class Route {
    private final List<RouteStep> steps;
    public Route(List<RouteStep> steps) {
        this.steps = steps;
    }
    public List<RouteStep> getSteps() {
        return steps;
    }
}
