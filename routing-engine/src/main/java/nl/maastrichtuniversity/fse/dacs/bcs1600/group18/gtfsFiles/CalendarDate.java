package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class CalendarDate {
    public final String serviceId;
    public final String date;
    public final int exceptionType; // 1 = added, 2 = removed

    public CalendarDate(String serviceId, String date, int exceptionType) {
        this.serviceId = serviceId;
        this.date = date;
        this.exceptionType = exceptionType;
    }

    @Override
    public String toString() {
        return serviceId + " => " + (exceptionType == 1 ? "Added" : "Removed") + " on " + date;
    }
}
