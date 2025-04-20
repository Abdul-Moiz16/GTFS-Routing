package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Emission {
    public final String routeId;
    public final double co2Emission;

    public Emission(String routeId, double co2Emission) {
        this.routeId = routeId;
        this.co2Emission = co2Emission;
    }

    @Override
    public String toString() {
        return "Emission for route " + routeId + ": " + co2Emission + "g CO2";
    }
}
