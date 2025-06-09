package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.utils;

import java.sql.Date;
import java.sql.Time;
import java.time.LocalTime;

public class DateUtils {
    public static Date formatDate(String date) {
        String year = date.substring(0, 4);
        String month = date.substring(4, 6);
        String day = date.substring(6, 8);
        return Date.valueOf(year + "-" + month + "-" + day);
    }
    public static Time formatTime(String time) {
        String[] timeParts = time.split(":");
        String hour = timeParts[0];
        String minute = timeParts[1];
        String second = timeParts[2];
        return Time.valueOf(hour + ":" + minute + ":" + second);
        }

    public static String getCurrentDate() {
        java.util.Date date = new java.util.Date();
        return new java.text.SimpleDateFormat("yyyy-MM-dd").format(date);
    }
    public static String formatToTimeString(LocalTime time){
        return String.valueOf(time.getHour())+ ":" + String.valueOf(time.getMinute());
    }
}
