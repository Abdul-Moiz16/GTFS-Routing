package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

public class Emission {
    private final String routeId;
    private final String agencyId;
    private final String routeShortName;
    private final String type;
    private final double avgCO2PerVehiclePerKm;
    private final double avgPassengerCount;

    public Emission(String routeId, String agencyId, String routeShortName, String type,
                    double avgCO2PerVehiclePerKm, double avgPassengerCount) {
        this.routeId = routeId;
        this.agencyId = agencyId;
        this.routeShortName = routeShortName;
        this.type = type;
        this.avgCO2PerVehiclePerKm = avgCO2PerVehiclePerKm;
        this.avgPassengerCount = avgPassengerCount;
    }
    public String getRouteId() {
        return routeId;
    }
    public String getAgencyId() {
        return agencyId;
    }
    public String getRouteShortName() {
        return routeShortName;
    }
    public String getType() {
        return type;
    }
    public double getAvgCO2PerVehiclePerKm() {
        return avgCO2PerVehiclePerKm;
    }
    public double getAvgPassengerCount() {
        return avgPassengerCount;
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
