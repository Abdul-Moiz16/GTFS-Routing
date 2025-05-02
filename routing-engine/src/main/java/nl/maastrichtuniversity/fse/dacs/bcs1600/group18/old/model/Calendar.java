package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.core.model;

import java.sql.Date;

public class Calendar {
    private final String serviceId;
    private final Integer monday;
    private final Integer tuesday;
    private final Integer wednesday;
    private final Integer thursday;
    private final Integer friday;
    private final Integer saturday;
    private final Integer sunday;
    private final Date startDate;
    private final Date endDate;

    public Calendar(String serviceId, Integer monday, Integer tuesday, Integer wednesday, Integer thursday, Integer friday, Integer saturday, Integer sunday, Date startDate, Date endDate) {
        this.serviceId = serviceId;
        this.monday = monday;
        this.tuesday = tuesday;
        this.wednesday = wednesday;
        this.thursday = thursday;
        this.friday = friday;
        this.saturday = saturday;
        this.sunday = sunday;
        this.startDate = new Date(startDate.getTime());
        this.endDate = new Date(endDate.getTime());
    }

    @Override
    public String toString() {
        return "Calendar{" +
                "serviceId='" + serviceId + '\'' +
                ", monday='" + monday + '\'' +
                ", tuesday='" + tuesday + '\'' +
                ", wednesday='" + wednesday + '\'' +
                ", thursday='" + thursday + '\'' +
                ", friday='" + friday + '\'' +
                ", saturday='" + saturday + '\'' +
                ", sunday='" + sunday + '\'' +
                ", startDate='" + startDate + '\'' +
                ", endDate='" + endDate + '\'' +
                '}';
    }
    public String getServiceId() {
        return serviceId;
    }
    public Boolean isMonday() {
        if (monday == 1) {
            return true;
        }
        else {
            return false;
        }
    }
    public Boolean isTuesday() {
        if (tuesday == 1) {
            return true;
        }
        else {
            return false;
        }
    }
    public Boolean isWednesday() {
        if (wednesday == 1) {
            return true;
        }
        else {
            return false;
        }
    }
    public Boolean isThursday() {
        if (thursday == 1) {
            return true;
        }
        else {
            return false;
        }
    }
    public Boolean isFriday() {
        if (friday == 1) {
            return true;
        }
        else {
            return false;
        }
    }
    public Boolean isSaturday() {
        if (saturday == 1) {
            return true;
        }
        else {
            return false;
        }
    }
    public Boolean isSunday() {
        if (sunday == 1) {
            return true;
        }
        else {
            return false;
        }
    }
    public Date getStartDate() {
        return startDate;
    }
    public Date getEndDate() {
        return endDate;
    }
}
