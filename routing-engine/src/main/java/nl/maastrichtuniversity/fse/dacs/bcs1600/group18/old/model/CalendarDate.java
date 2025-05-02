package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

import java.sql.Date;

public class CalendarDate {
    private final String serviceId;
    private final Date date;
    private final int exceptionType;

    public CalendarDate(String serviceId, Date date, int exceptionType) {
        this.serviceId = serviceId;
        this.date = date;
        this.exceptionType = exceptionType;
    }
    public String getServiceId() {
        return serviceId;
    }
    public Date getDate() {
        return date;
    }
    public int getExceptionType() {
        return exceptionType;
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
