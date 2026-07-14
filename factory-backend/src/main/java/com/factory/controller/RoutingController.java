package com.factory.controller;

import com.factory.common.Result;
import com.factory.dto.RoutingForm;
import com.factory.dto.RoutingVO;
import com.factory.service.IRoutingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/routings")
public class RoutingController {

    @Autowired
    private IRoutingService routingService;

    @GetMapping
    public Result<List<RoutingVO>> list(@RequestParam(required = false) Long materialId) {
        return Result.ok(routingService.listByMaterial(materialId));
    }

    @GetMapping("/{id}")
    public Result<RoutingVO> getById(@PathVariable Long id) {
        return Result.ok(routingService.getRoutingVO(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> create(@Valid @RequestBody RoutingForm form) {
        routingService.createRouting(form);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> delete(@PathVariable Long id) {
        routingService.deleteRouting(id);
        return Result.ok();
    }
}
