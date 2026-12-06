package com.example.printshop.dto;

import com.example.printshop.model.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record DashboardSummary(Map<OrderStatus, Long> countsByStatus, long totalOrders,
                               BigDecimal openOrdersTotal, BigDecimal openOrdersTotalUsd,
                               BigDecimal cadToUsd, LocalDate rateDate) {
}
