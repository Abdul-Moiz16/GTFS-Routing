package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.gtfsFiles;

public class CalendarDate {
    public final String serviceId;
    public final String date;
    public final int exceptionType;

    public CalendarDate(String serviceId, String date, int exceptionType) {
        this.serviceId = serviceId;
        this.date = date;
        this.exceptionType = exceptionType;
    }

    @Override
    public String toString() {
        return "CalendarDate{" +
                "serviceId='" + serviceId + '\'' +
                ", date='" + date + '\'' +
                ", exceptionType=" + exceptionType +
                '}';
    }
}
