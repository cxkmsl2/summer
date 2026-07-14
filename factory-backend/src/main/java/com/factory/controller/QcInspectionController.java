package com.factory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.factory.common.Result;
import com.factory.dto.*;
import com.factory.service.IQcInspectionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qc")
public class QcInspectionController {

    @Autowired
    private IQcInspectionService qcService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'QA', 'MANAGER')")
    public Result<Page<QcInspectionVO>> list(InspectionQuery query) {
        return Result.ok(qcService.pageInspections(query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'QA', 'MANAGER')")
    public Result<QcInspectionVO> getById(@PathVariable Long id) {
        return Result.ok(qcService.getInspectionVO(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'QA')")
    public Result<?> create(@Valid @RequestBody QcInspectionForm form, Authentication auth) {
        Long inspectorId = Long.valueOf(auth.getPrincipal().toString());
        qcService.createInspection(form, inspectorId);
        return Result.ok();
    }
}
