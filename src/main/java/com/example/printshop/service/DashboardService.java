package com.example.printshop.service;

import com.example.printshop.dto.DashboardSummary;
import com.example.printshop.model.OrderStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;

@Service
public class DashboardService {

    private final ReportService reports;
    private final ExchangeRateService exchangeRates;

    public DashboardService(ReportService reports, ExchangeRateService exchangeRates) {
        this.reports = reports;
        this.exchangeRates = exchangeRates;
    }

    public DashboardSummary summary() {
        Map<OrderStatus, Long> counts = reports.countsByStatus();
        BigDecimal openTotal = reports.openOrdersTotal();
        Optional<ExchangeRateService.Rate> rate = exchangeRates.cadToUsd();

        BigDecimal openTotalUsd = rate
                .map(r -> openTotal.multiply(r.rate()).setScale(2, RoundingMode.HALF_UP))
                .orElse(null);

        return new DashboardSummary(
                counts,
                counts.values().stream().mapToLong(Long::longValue).sum(),
                openTotal,
                openTotalUsd,
                rate.map(ExchangeRateService.Rate::rate).orElse(null),
                rate.map(ExchangeRateService.Rate::date).orElse(null));
    }
}