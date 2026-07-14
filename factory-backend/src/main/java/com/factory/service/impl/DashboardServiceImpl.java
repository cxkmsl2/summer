package com.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.factory.dto.DashboardMetrics;
import com.factory.dto.ProductionTrend;
import com.factory.dto.QualityDistribution;
import com.factory.entity.*;
import com.factory.mapper.*;
import com.factory.service.IDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashboardServiceImpl implements IDashboardService {

    @Autowired
    private SalesOrderMapper salesOrderMapper;
    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private QcInspectionMapper qcInspectionMapper;
    @Autowired
    private WorkReportMapper workReportMapper;

    @Override
    public DashboardMetrics getMetrics() {
        DashboardMetrics metrics = new DashboardMetrics();

        // Today's orders
        LocalDate today = LocalDate.now();
        metrics.setTodayOrders(salesOrderMapper.selectCount(
                new LambdaQueryWrapper<SalesOrder>()
                        .ge(SalesOrder::getOrderDate, today.atStartOfDay())));

        // Active work orders (in production)
        metrics.setActiveWorkOrders(workOrderMapper.selectCount(
                new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getStatus, 3)));

        // Pending QC (recent reports that may need QC)
        metrics.setPendingQC(qcInspectionMapper.selectCount(
                new LambdaQueryWrapper<QcInspection>().eq(QcInspection::getResult, 0)));

        // Yield rate
        Long totalQc = qcInspectionMapper.selectCount(null);
        Long passedQc = qcInspectionMapper.selectCount(
                new LambdaQueryWrapper<QcInspection>().eq(QcInspection::getResult, 1));
        metrics.setYieldRate(totalQc > 0 ? Math.round(passedQc * 10000.0 / totalQc) / 100.0 : 100.0);

        return metrics;
    }

    @Override
    public List<ProductionTrend> getProductionTrend() {
        List<ProductionTrend> trends = new ArrayList<>();
        // Return last 7 days with aggregated good_qty from work_reports
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));

            // Aggregate reports for that day
            Long qty = workReportMapper.selectList(
                    new LambdaQueryWrapper<WorkReport>()
                            .eq(WorkReport::getReportType, 2)
                            .ge(WorkReport::getReportTime, date.atStartOfDay())
                            .lt(WorkReport::getReportTime, date.plusDays(1).atStartOfDay()))
                    .stream().mapToLong(r -> r.getGoodQty() != null ? r.getGoodQty().longValue() : 0).sum();

            trends.add(new ProductionTrend(dateStr, qty));
        }
        return trends;
    }

    @Override
    public List<QualityDistribution> getQualityDistribution() {
        List<QualityDistribution> list = new ArrayList<>();

        Long passed = qcInspectionMapper.selectCount(
                new LambdaQueryWrapper<QcInspection>().eq(QcInspection::getResult, 1));
        Long failed = qcInspectionMapper.selectCount(
                new LambdaQueryWrapper<QcInspection>().eq(QcInspection::getResult, 2));

        list.add(new QualityDistribution("合格", passed));
        list.add(new QualityDistribution("不合格", failed));
        return list;
    }
}
