package com.factory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.factory.common.Result;
import com.factory.dto.*;
import com.factory.entity.InventoryTransaction;
import com.factory.service.IInventoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    @Autowired
    private IInventoryService inventoryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE', 'PLANNER')")
    public Result<Page<InventoryVO>> list(InventoryQuery query) {
        return Result.ok(inventoryService.pageInventory(query));
    }

    @PostMapping("/issue")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<?> issueMaterial(@Valid @RequestBody PickingRequest request) {
        inventoryService.issueMaterial(request);
        return Result.ok();
    }

    @PostMapping("/receipt")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<?> receipt(@Valid @RequestBody ReceiptRequest request) {
        inventoryService.receiptGoods(request);
        return Result.ok();
    }

    @PostMapping("/ship/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<?> shipOrder(@PathVariable Long orderId) {
        inventoryService.shipOrder(orderId);
        return Result.ok();
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    public Result<List<InventoryTransaction>> transactions(@RequestParam(required = false) Long materialId) {
        return Result.ok(inventoryService.getTransactions(materialId));
    }
}
