package rikkei.edu.btth5.dto;

import java.math.BigDecimal;

public record RevenueReportEntry(
        String period,
        BigDecimal revenue,
        long orderCount
) {
}

