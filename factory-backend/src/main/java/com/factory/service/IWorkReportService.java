package com.factory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.WorkOrderStepVO;
import com.factory.dto.WorkReportRequest;
import com.factory.entity.WorkReport;

import java.util.List;

public interface IWorkReportService extends IService<WorkReport> {
    boolean startWork(WorkReportRequest request, Long userId);
    boolean reportWork(WorkReportRequest request, Long userId);
    List<WorkOrderStepVO> getOperatorTasks(Long userId);
}
