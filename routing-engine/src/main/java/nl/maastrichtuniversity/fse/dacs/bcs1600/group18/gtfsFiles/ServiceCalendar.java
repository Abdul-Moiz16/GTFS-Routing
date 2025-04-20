package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class ServiceCalendar {
    public final String serviceId;
    public final boolean[] daysActive; // [sun, mon, tue, wed, thu, fri, sat]
    public final String startDate;
    public final String endDate;

    public ServiceCalendar(String serviceId, boolean[] daysActive, String startDate, String endDate) {
        this.serviceId = serviceId;
        this.daysActive = daysActive;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Override
    public String toString() {
        return serviceId + " => " + java.util.Arrays.toString(daysActive) + " [" + startDate + " - " + endDate + "]";
    }
}
