package com.oudhtrade.util;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class DateUtil {

    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter IST_FORMATTER =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH).withZone(IST_ZONE);

    private DateUtil() {
    }

    public static String formatIst(Instant instant) {
        if (instant == null) {
            return null;
        }
        return IST_FORMATTER.format(instant) + " IST";
    }
}
