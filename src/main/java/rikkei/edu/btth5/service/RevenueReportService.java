package rikkei.edu.btth5.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rikkei.edu.btth5.dto.RevenueReportEntry;
import rikkei.edu.btth5.dto.RevenueReportResponse;
import rikkei.edu.btth5.entity.Order;
import rikkei.edu.btth5.entity.OrderStatus;
import rikkei.edu.btth5.entity.RevenueReportType;
import rikkei.edu.btth5.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RevenueReportService {

    private final OrderRepository orderRepository;

    public RevenueReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public RevenueReportResponse getRevenueReport(RevenueReportType type, Integer year, Integer month, Integer day) {
        List<Order> paidOrders = orderRepository.findByStatus(OrderStatus.PAID);
        List<Order> filtered = paidOrders.stream()
                .filter(order -> matchesScope(order.getOrderDate(), type, year, month, day))
                .toList();

        Map<String, RevenueAccumulator> grouped = new LinkedHashMap<>();
        for (Order order : filtered) {
            String period = periodLabel(order.getOrderDate(), type);
            grouped.computeIfAbsent(period, key -> new RevenueAccumulator()).accept(order.getTotalAmount());
        }

        List<RevenueReportEntry> entries = grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> new RevenueReportEntry(
                        entry.getKey(),
                        entry.getValue().revenue,
                        entry.getValue().orderCount
                ))
                .collect(Collectors.toCollection(ArrayList::new));

        BigDecimal totalRevenue = filtered.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new RevenueReportResponse(type.name(), scopeLabel(type, year, month, day), totalRevenue, entries);
    }

    private boolean matchesScope(LocalDateTime orderDate, RevenueReportType type, Integer year, Integer month, Integer day) {
        return switch (type) {
            case DAY -> {
                LocalDate target = LocalDate.of(year != null ? year : LocalDate.now().getYear(),
                        month != null ? month : LocalDate.now().getMonthValue(),
                        day != null ? day : LocalDate.now().getDayOfMonth());
                yield orderDate.toLocalDate().equals(target);
            }
            case MONTH -> {
                int targetYear = year != null ? year : LocalDate.now().getYear();
                int targetMonth = month != null ? month : LocalDate.now().getMonthValue();
                yield YearMonth.from(orderDate).equals(YearMonth.of(targetYear, targetMonth));
            }
            case YEAR -> {
                int targetYear = year != null ? year : LocalDate.now().getYear();
                yield orderDate.getYear() == targetYear;
            }
        };
    }

    private String periodLabel(LocalDateTime orderDate, RevenueReportType type) {
        return switch (type) {
            case DAY -> orderDate.toLocalDate().toString();
            case MONTH -> orderDate.toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            case YEAR -> orderDate.getYear() + "-" + String.format("%02d", orderDate.getMonthValue());
        };
    }

    private String scopeLabel(RevenueReportType type, Integer year, Integer month, Integer day) {
        return switch (type) {
            case DAY -> LocalDate.of(year != null ? year : LocalDate.now().getYear(),
                    month != null ? month : LocalDate.now().getMonthValue(),
                    day != null ? day : LocalDate.now().getDayOfMonth()).toString();
            case MONTH -> YearMonth.of(year != null ? year : LocalDate.now().getYear(),
                    month != null ? month : LocalDate.now().getMonthValue()).toString();
            case YEAR -> String.valueOf(year != null ? year : Year.now().getValue());
        };
    }

    private static class RevenueAccumulator {
        private BigDecimal revenue = BigDecimal.ZERO;
        private long orderCount = 0L;

        private void accept(BigDecimal amount) {
            revenue = revenue.add(amount);
            orderCount++;
        }
    }
}

