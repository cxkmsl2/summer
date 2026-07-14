package com.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.common.BusinessException;
import com.factory.dto.WorkOrderStepVO;
import com.factory.dto.WorkReportRequest;
import com.factory.entity.*;
import com.factory.mapper.*;
import com.factory.service.IWorkReportService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkReportServiceImpl extends ServiceImpl<WorkReportMapper, WorkReport> implements IWorkReportService {

    @Autowired
    private WorkOrderStepMapper stepMapper;
    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private DefectRecordMapper defectMapper;
    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    @Transactional
    public boolean startWork(WorkReportRequest request, Long userId) {
        WorkOrderStep step = stepMapper.selectById(request.getWorkOrderStepId());
        if (step == null) throw new BusinessException("Step not found");
        if (step.getStatus() != 1) throw new BusinessException("Step is not in pending status");

        step.setStatus(2); // in production
        step.setStartTime(LocalDateTime.now());
        stepMapper.updateById(step);

        // Update work order status
        WorkOrder wo = workOrderMapper.selectById(step.getWorkOrderId());
        if (wo != null) {
            if (wo.getStatus() == 2) { // released -> in production
                wo.setStatus(3);
                workOrderMapper.updateById(wo);
            }
        }

        WorkReport report = new WorkReport();
        report.setWorkOrderStepId(step.getId());
        report.setUserId(userId);
        report.setReportType(1); // start
        report.setReportTime(LocalDateTime.now());
        save(report);
        return true;
    }

    @Override
    @Transactional
    public boolean reportWork(WorkReportRequest request, Long userId) {
        WorkOrderStep step = stepMapper.selectById(request.getWorkOrderStepId());
        if (step == null) throw new BusinessException("Step not found");
        if (step.getStatus() != 2) throw new BusinessException("Step is not in production status");

        if (request.getGoodQty() == null && request.getDefectQty() == null) {
            throw new BusinessException("Please report good or defect quantity");
        }

        int goodQty = request.getGoodQty() != null ? request.getGoodQty() : 0;
        int defectQty = request.getDefectQty() != null ? request.getDefectQty() : 0;

        step.setStatus(3); // completed
        step.setEndTime(LocalDateTime.now());
        stepMapper.updateById(step);

        WorkReport report = new WorkReport();
        report.setWorkOrderStepId(step.getId());
        report.setUserId(userId);
        report.setReportType(2); // finish
        report.setGoodQty(goodQty);
        report.setDefectQty(defectQty);
        report.setRemark(request.getRemark());
        report.setReportTime(LocalDateTime.now());
        save(report);

        // Record defects
        if (request.getDefects() != null) {
            for (var d : request.getDefects()) {
                DefectRecord dr = new DefectRecord();
                dr.setWorkReportId(report.getId());
                dr.setDefectCode(d.getDefectCode());
                dr.setQuantity(d.getQuantity());
                defectMapper.insert(dr);
            }
        }

        // Update work order completed quantity
        WorkOrder wo = workOrderMapper.selectById(step.getWorkOrderId());
        if (wo != null) {
            wo.setCompletedQty((wo.getCompletedQty() != null ? wo.getCompletedQty() : 0) + goodQty);
            workOrderMapper.updateById(wo);

            // Check if this was the last step
            Long nextStepCount = stepMapper.selectCount(
                    new LambdaQueryWrapper<WorkOrderStep>()
                            .eq(WorkOrderStep::getWorkOrderId, wo.getId())
                            .eq(WorkOrderStep::getStatus, 1)); // still pending
            if (nextStepCount == 0) {
                wo.setStatus(4); // completed
                workOrderMapper.updateById(wo);
            }
        }

        return true;
    }

    @Override
    public List<WorkOrderStepVO> getOperatorTasks(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return List.of();

        // Get all pending or in-progress steps
        List<WorkOrderStep> steps = stepMapper.selectList(
                new LambdaQueryWrapper<WorkOrderStep>()
                        .in(WorkOrderStep::getStatus, 1, 2)
                        .orderByAsc(WorkOrderStep::getStepSeq));

        return steps.stream().map(s -> {
            WorkOrderStepVO vo = new WorkOrderStepVO();
            BeanUtils.copyProperties(s, vo);
            vo.setStatusText(s.getStatus() == 1 ? "待生产" : s.getStatus() == 2 ? "生产中" : "已完成");
            return vo;
        }).collect(Collectors.toList());
    }
}
