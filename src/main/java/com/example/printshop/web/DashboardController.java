package com.example.printshop.web;

import com.example.printshop.service.DashboardService;
import com.example.printshop.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;

@Controller
public class DashboardController {

    private final DashboardService dashboard;
    private final ReportService reports;

    public DashboardController(DashboardService dashboard, ReportService reports) {
        this.dashboard = dashboard;
        this.reports = reports;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("summary", dashboard.summary());
        model.addAttribute("recent", reports.allOrders().stream().limit(5).toList());
        return "dashboard";
    }
}