package com.oudhtrade.admin.util;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class DateUtil {
    private static final DateTimeFormatter IST_FORMAT =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm 'IST'", Locale.ENGLISH)
                    .withZone(ZoneId.of("Asia/Kolkata"));

    private DateUtil() {
    }

    public static String formatIst(Instant instant) {
        return IST_FORMAT.format(instant);
    }
}
