package com.example.printshop.web;

import com.example.printshop.dto.DashboardSummary;
import com.example.printshop.dto.OrderDto;
import com.example.printshop.service.DashboardService;
import com.example.printshop.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.printshop.dto.DashboardSummary;
import com.example.printshop.service.DashboardService;


import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ReportService reports;
    private final DashboardService dashboard;

    public ApiController(ReportService reports, DashboardService dashboard) {
        this.reports = reports;
        this.dashboard = dashboard;
    }

    @GetMapping("/orders")
    public List<OrderDto> orders() {
        return reports.allOrders();
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDto> order(@PathVariable Long id) {
        return reports.order(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/dashboard")
    public DashboardSummary dashboard() {
        return dashboard.summary();
    }
}