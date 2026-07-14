package com.factory.service;

import com.factory.dto.DashboardMetrics;
import com.factory.dto.ProductionTrend;
import com.factory.dto.QualityDistribution;

import java.util.List;

public interface IDashboardService {
    DashboardMetrics getMetrics();
    List<ProductionTrend> getProductionTrend();
    List<QualityDistribution> getQualityDistribution();
}
