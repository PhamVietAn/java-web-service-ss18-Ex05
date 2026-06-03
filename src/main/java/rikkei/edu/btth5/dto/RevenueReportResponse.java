package rikkei.edu.btth5.dto;

import java.math.BigDecimal;
import java.util.List;

public record RevenueReportResponse(
        String type,
        String scope,
        BigDecimal totalRevenue,
        List<RevenueReportEntry> entries
) {
}

