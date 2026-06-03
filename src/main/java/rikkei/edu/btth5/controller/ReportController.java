package rikkei.edu.btth5.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import rikkei.edu.btth5.dto.RevenueReportResponse;
import rikkei.edu.btth5.entity.RevenueReportType;
import rikkei.edu.btth5.service.RevenueReportService;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final RevenueReportService revenueReportService;

    public ReportController(RevenueReportService revenueReportService) {
        this.revenueReportService = revenueReportService;
    }

    @GetMapping("/revenue")
    @PreAuthorize("hasRole('ADMIN')")
    public RevenueReportResponse getRevenueReport(@RequestParam(defaultValue = "month") String type,
                                                  @RequestParam(required = false) Integer year,
                                                  @RequestParam(required = false) Integer month,
                                                  @RequestParam(required = false) Integer day) {
        try {
            RevenueReportType reportType = RevenueReportType.from(type);
            return revenueReportService.getRevenueReport(reportType, year, month, day);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid report type: " + type);
        }
    }
}

