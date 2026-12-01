package com.oudhtrade.util;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ValidationUtil {

    private static final Set<String> SUPPORTED_FORMATS = Set.of("PDF", "JPG", "JPEG", "PNG", "WEBP", "DOCX", "XLSX");

    private ValidationUtil() {
    }

    public static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public static boolean isAllFilter(String value, String allLabel) {
        if (!hasText(value)) {
            return true;
        }
        String lower = value.trim().toLowerCase();
        return "all".equals(lower) || allLabel.equals(lower);
    }

    public static UUID parseUuidOrNull(String value) {
        if (!hasText(value)) {
            return null;
        }
        try {
            return UUID.fromString(value.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public static String normalizeFormats(String formatsCsv) {
        if (!hasText(formatsCsv)) {
            return "PDF,JPG,PNG";
        }
        String normalized = Arrays.stream(formatsCsv.split(","))
                .map(String::trim)
                .map(String::toUpperCase)
                .filter(s -> !s.isEmpty() && SUPPORTED_FORMATS.contains(s))
                .distinct()
                .collect(Collectors.joining(","));
        return normalized.isEmpty() ? "PDF,JPG,PNG" : normalized;
    }
}
