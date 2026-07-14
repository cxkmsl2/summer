package com.factory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.factory.common.Result;
import com.factory.dto.*;
import com.factory.service.IWorkOrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    @Autowired
    private IWorkOrderService workOrderService;

    @GetMapping
    public Result<Page<WorkOrderVO>> list(WorkOrderQuery query) {
        return Result.ok(workOrderService.pageWorkOrders(query));
    }

    @GetMapping("/{id}")
    public Result<WorkOrderVO> getById(@PathVariable Long id) {
        return Result.ok(workOrderService.getWorkOrderVO(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<Long> create(@Valid @RequestBody WorkOrderForm form) {
        return Result.ok(workOrderService.createWorkOrder(form));
    }

    @PutMapping("/{id}/release")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> release(@PathVariable Long id, @RequestBody WorkOrderReleaseDTO dto) {
        workOrderService.releaseWorkOrder(id, dto);
        return Result.ok();
    }

    @PutMapping("/{id}/close")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> close(@PathVariable Long id) {
        workOrderService.closeWorkOrder(id);
        return Result.ok();
    }
}
