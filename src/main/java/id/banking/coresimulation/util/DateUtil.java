package id.banking.coresimulation.util;

import org.springframework.stereotype.Component;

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
}
