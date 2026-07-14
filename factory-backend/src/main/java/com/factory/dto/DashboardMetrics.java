package com.factory.dto;

import lombok.Data;

@Data
public class DashboardMetrics {
    private long todayOrders;
    private long activeWorkOrders;
    private long pendingQC;
    private double yieldRate;
}
