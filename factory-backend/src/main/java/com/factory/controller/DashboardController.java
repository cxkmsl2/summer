package com.factory.controller;

import com.factory.common.Result;
import com.factory.dto.DashboardMetrics;
import com.factory.dto.ProductionTrend;
import com.factory.dto.QualityDistribution;
import com.factory.service.IDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private IDashboardService dashboardService;

    @GetMapping("/metrics")
    public Result<DashboardMetrics> metrics() {
        return Result.ok(dashboardService.getMetrics());
    }

    @GetMapping("/production-trend")
    public Result<List<ProductionTrend>> productionTrend() {
        return Result.ok(dashboardService.getProductionTrend());
    }

    @GetMapping("/quality-distribution")
    public Result<List<QualityDistribution>> qualityDistribution() {
        return Result.ok(dashboardService.getQualityDistribution());
    }
}
