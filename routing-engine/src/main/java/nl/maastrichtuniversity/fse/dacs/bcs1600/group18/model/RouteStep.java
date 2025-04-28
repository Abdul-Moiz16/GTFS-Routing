package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.model;

import java.time.LocalTime;

public class RouteStep {
    public enum Mode { WALK, RIDE }
    private final Mode mode;
    private final Point to;
    private final int durationMinutes;
    private final LocalTime startTime;

    public RouteStep(Mode mode, Point to, int durationMinutes, LocalTime startTime) {
        this.mode = mode;
        this.to = to;
        this.durationMinutes = durationMinutes;
        this.startTime = startTime;
    }

    // TODO: getters…
}
