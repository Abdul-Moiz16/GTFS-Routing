package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

public class ServiceCalendar {
    private final String serviceId;
    private final int monday, tuesday, wednesday, thursday, friday, saturday, sunday;
    private final String startDate;
    private final String endDate;

    public ServiceCalendar(String serviceId, int monday, int tuesday, int wednesday,
                           int thursday, int friday, int saturday, int sunday,
                           String startDate, String endDate) {
        this.serviceId = serviceId;
        this.monday = monday;
        this.tuesday = tuesday;
        this.wednesday = wednesday;
        this.thursday = thursday;
        this.friday = friday;
        this.saturday = saturday;
        this.sunday = sunday;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Override
    public String toString() {
            return "ServiceCalendar{" +
                    "serviceId='" + serviceId + '\'' +
                    ", monday=" + monday +
                    ", tuesday=" + tuesday +
                    ", wednesday=" + wednesday +
                    ", thursday=" + thursday +
                    ", friday=" + friday +
                    ", saturday=" + saturday +
                    ", sunday=" + sunday +
                    ", startDate='" + startDate + '\'' +
                    ", endDate='" + endDate + '\'' +
                    '}';
    }
}