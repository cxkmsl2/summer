package com.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.common.BusinessException;
import com.factory.dto.*;
import com.factory.entity.*;
import com.factory.mapper.*;
import com.factory.service.IWorkOrderService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WorkOrderServiceImpl extends ServiceImpl<WorkOrderMapper, WorkOrder> implements IWorkOrderService {

    @Autowired
    private WorkOrderStepMapper stepMapper;
    @Autowired
    private RoutingMapper routingMapper;
    @Autowired
    private RoutingStepMapper routingStepMapper;
    @Autowired
    private MaterialMapper materialMapper;
    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Override
    public Page<WorkOrderVO> pageWorkOrders(WorkOrderQuery query) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getWoNo())) {
            wrapper.like(WorkOrder::getWoNo, query.getWoNo());
        }
        if (query.getStatus() != null) {
            wrapper.eq(WorkOrder::getStatus, query.getStatus());
        }
        if (query.getMaterialId() != null) {
            wrapper.eq(WorkOrder::getMaterialId, query.getMaterialId());
        }
        wrapper.orderByDesc(WorkOrder::getCreateTime);

        Page<WorkOrder> page = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return (Page<WorkOrderVO>) page.convert(this::toVO);
    }

    @Override
    public WorkOrderVO getWorkOrderVO(Long id) {
        WorkOrder wo = getById(id);
        return wo != null ? toVO(wo) : null;
    }

    @Override
    @Transactional
    public Long createWorkOrder(WorkOrderForm form) {
        Material material = materialMapper.selectById(form.getMaterialId());
        if (material == null) throw new BusinessException("Material not found");
        if (material.getCategory() != 1) throw new BusinessException("Only finished goods can have work orders");

        WorkOrder wo = new WorkOrder();
        wo.setWoNo(generateWoNo());
        wo.setMaterialId(form.getMaterialId());
        wo.setQuantity(form.getQuantity());
        wo.setCompletedQty(0);
        wo.setStatus(1); // planned
        wo.setSalesOrderId(form.getSalesOrderId());
        wo.setCreateTime(LocalDateTime.now());
        save(wo);

        // Copy routing steps to work_order_step
        List<Routing> routings = routingMapper.selectList(
                new LambdaQueryWrapper<Routing>().eq(Routing::getMaterialId, form.getMaterialId()));
        if (!routings.isEmpty()) {
            Routing routing = routings.get(0);
            List<RoutingStep> steps = routingStepMapper.selectList(
                    new LambdaQueryWrapper<RoutingStep>()
                            .eq(RoutingStep::getRoutingId, routing.getId())
                            .orderByAsc(RoutingStep::getStepSeq));
            for (RoutingStep rs : steps) {
                WorkOrderStep wos = new WorkOrderStep();
                wos.setWorkOrderId(wo.getId());
                wos.setStepSeq(rs.getStepSeq());
                wos.setStepName(rs.getStepName());
                wos.setWorkCenter(rs.getWorkCenter());
                wos.setPlanHours(rs.getDefaultManHours());
                wos.setStatus(1); // pending
                stepMapper.insert(wos);
            }
        }

        // If linked to sales order, update its status
        if (form.getSalesOrderId() != null) {
            SalesOrder so = salesOrderMapper.selectById(form.getSalesOrderId());
            if (so != null && so.getStatus() == 2) {
                so.setStatus(3); // in production
                salesOrderMapper.updateById(so);
            }
        }

        return wo.getId();
    }

    @Override
    @Transactional
    public boolean releaseWorkOrder(Long id, WorkOrderReleaseDTO dto) {
        WorkOrder wo = getById(id);
        if (wo == null) throw new BusinessException("Work order not found");
        if (wo.getStatus() != 1) throw new BusinessException("Only planned orders can be released");
        wo.setStatus(2); // released
        wo.setPlanStartTime(dto.getPlanStartTime());
        wo.setPlanEndTime(dto.getPlanEndTime());
        return updateById(wo);
    }

    @Override
    @Transactional
    public boolean closeWorkOrder(Long id) {
        WorkOrder wo = getById(id);
        if (wo == null) throw new BusinessException("Work order not found");
        if (wo.getStatus() != 4) throw new BusinessException("Only completed orders can be closed");
        wo.setStatus(5); // closed
        return updateById(wo);
    }

    @Override
    public String generateWoNo() {
        return "WO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    private WorkOrderVO toVO(WorkOrder wo) {
        WorkOrderVO vo = new WorkOrderVO();
        BeanUtils.copyProperties(wo, vo);
        vo.setStatusText(statusText(wo.getStatus()));

        Material m = materialMapper.selectById(wo.getMaterialId());
        if (m != null) {
            vo.setMaterialName(m.getName());
            vo.setMaterialCode(m.getMaterialCode());
        }
        if (wo.getSalesOrderId() != null) {
            SalesOrder so = salesOrderMapper.selectById(wo.getSalesOrderId());
            if (so != null) vo.setSalesOrderNo(so.getOrderNo());
        }

        List<WorkOrderStep> steps = stepMapper.selectList(
                new LambdaQueryWrapper<WorkOrderStep>()
                        .eq(WorkOrderStep::getWorkOrderId, wo.getId())
                        .orderByAsc(WorkOrderStep::getStepSeq));
        List<WorkOrderStepVO> stepVOs = new ArrayList<>();
        for (var s : steps) {
            WorkOrderStepVO svo = new WorkOrderStepVO();
            BeanUtils.copyProperties(s, svo);
            svo.setStatusText(stepStatusText(s.getStatus()));
            stepVOs.add(svo);
        }
        vo.setSteps(stepVOs);
        return vo;
    }

    private String statusText(Integer status) {
        return switch (status) {
            case 1 -> "已计划";
            case 2 -> "已下达";
            case 3 -> "生产中";
            case 4 -> "已完工";
            case 5 -> "已关闭";
            default -> "未知";
        };
    }

    private String stepStatusText(Integer status) {
        return switch (status) {
            case 1 -> "待生产";
            case 2 -> "生产中";
            case 3 -> "已完成";
            default -> "未知";
        };
    }
}
