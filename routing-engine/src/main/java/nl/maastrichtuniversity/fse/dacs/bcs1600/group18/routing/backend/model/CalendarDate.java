package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model;

import java.sql.Date;
import java.util.Objects;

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
                ", date=" + date +
                ", exceptionType=" + exceptionType +
                '}';
    }

    // This inner class helps represent the composite primary key
    public static class CalendarDateId {
        private final String serviceId;
        private final Date date;

        public CalendarDateId(String serviceId, Date date) {
            this.serviceId = serviceId;
            this.date = date;
        }

        public String getServiceId() {
            return serviceId;
        }

        public Date getDate() {
            return date;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CalendarDateId that = (CalendarDateId) o;
            return Objects.equals(serviceId, that.serviceId) && 
                   Objects.equals(date, that.date);
        }

        @Override
        public int hashCode() {
            return Objects.hash(serviceId, date);
        }

        @Override
        public String toString() {
            return "CalendarDateId{" +
                    "serviceId='" + serviceId + '\'' +
                    ", date=" + date +
                    '}';
        }
    }
}