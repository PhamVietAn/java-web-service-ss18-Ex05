package rikkei.edu.btth5.entity;

public enum RevenueReportType {
    DAY,
    MONTH,
    YEAR;

    public static RevenueReportType from(String value) {
        if (value == null || value.isBlank()) {
            return MONTH;
        }
        return RevenueReportType.valueOf(value.trim().toUpperCase());
    }
}

