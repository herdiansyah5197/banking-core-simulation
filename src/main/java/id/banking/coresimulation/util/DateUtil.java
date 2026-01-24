package id.banking.coresimulation.util;

import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class DateUtil {

    private static final String DEFAULT_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static String convertDatetoString(Date date, String pattern) {
        if (date == null) return null;
        if (pattern == null || pattern.isBlank()) pattern = DEFAULT_FORMAT;
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        return sdf.format(date);
    }

    // Convert String -> Date
    public static Date convertStringToDate(String dateStr, String pattern) {
        if (dateStr == null || dateStr.isBlank()) return null;
        if (pattern == null || pattern.isBlank()) pattern = DEFAULT_FORMAT;
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        try {
            return sdf.parse(dateStr);
        } catch (ParseException e) {
            throw new IllegalArgumentException("Invalid date string: " + dateStr + " for pattern: " + pattern, e);
        }
    }
}
