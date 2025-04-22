package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class Emission {
    public final String routeId;
    public final String agencyId;
    public final String routeShortName;
    public final String type;
    public final double avgCO2PerVehiclePerKm;
    public final double avgPassengerCount;

    public Emission(String routeId, String agencyId, String routeShortName, String type,
                    double avgCO2PerVehiclePerKm, double avgPassengerCount) {
        this.routeId = routeId;
        this.agencyId = agencyId;
        this.routeShortName = routeShortName;
        this.type = type;
        this.avgCO2PerVehiclePerKm = avgCO2PerVehiclePerKm;
        this.avgPassengerCount = avgPassengerCount;
    }

    @Override
    public String toString() {
        return "Emission{" +
                "routeId='" + routeId + '\'' +
                ", agencyId='" + agencyId + '\'' +
                ", routeShortName='" + routeShortName + '\'' +
                ", type='" + type + '\'' +
                ", avgCO2=" + avgCO2PerVehiclePerKm +
                ", passengers=" + avgPassengerCount +
                '}';
    }
}
