package com.secondhand.util;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class TimeUtils {
    
    public static LocalDateTime now() {
        return LocalDateTime.now(ZoneId.systemDefault());
    }
    
    public static LocalDateTime addDays(LocalDateTime dateTime, int days) {
        return dateTime.plusDays(days);
    }
    
    public static LocalDateTime addHours(LocalDateTime dateTime, int hours) {
        return dateTime.plusHours(hours);
    }
    
    public static boolean isBeforeNow(LocalDateTime dateTime) {
        return dateTime.isBefore(now());
    }
}