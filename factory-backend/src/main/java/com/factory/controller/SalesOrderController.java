package com.factory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.factory.common.Result;
import com.factory.dto.*;
import com.factory.service.ISalesOrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class SalesOrderController {

    @Autowired
    private ISalesOrderService salesOrderService;

    @GetMapping
    public Result<Page<SalesOrderVO>> list(SalesOrderQuery query) {
        return Result.ok(salesOrderService.pageOrders(query));
    }

    @GetMapping("/{id}")
    public Result<SalesOrderVO> getById(@PathVariable Long id) {
        return Result.ok(salesOrderService.getOrderVO(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> create(@Valid @RequestBody SalesOrderForm form) {
        salesOrderService.createOrder(form);
        return Result.ok();
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> approve(@PathVariable Long id) {
        salesOrderService.approveOrder(id);
        return Result.ok();
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> cancel(@PathVariable Long id) {
        salesOrderService.cancelOrder(id);
        return Result.ok();
    }
}
