package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.enums;

/** trips.direction_id – 0 = outbound, 1 = inbound. */
public enum Direction {
    OUTBOUND(0),
    INBOUND (1);

    private final int code;
    Direction(int c){ code = c; }
    public int code(){ return code; }

    public static Direction of(int c){ return c == 1 ? INBOUND : OUTBOUND; }
}

