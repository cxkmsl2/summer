package com.factory.controller;

import com.factory.common.Result;
import com.factory.dto.BomForm;
import com.factory.dto.BomVO;
import com.factory.service.IBomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/boms")
public class BomController {

    @Autowired
    private IBomService bomService;

    @GetMapping
    public Result<List<BomVO>> list(@RequestParam(required = false) Long materialId) {
        return Result.ok(bomService.listBoms(materialId));
    }

    @GetMapping("/{id}")
    public Result<BomVO> getById(@PathVariable Long id) {
        return Result.ok(bomService.getBomVO(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> create(@Valid @RequestBody BomForm form) {
        bomService.createBom(form);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> delete(@PathVariable Long id) {
        bomService.deleteBom(id);
        return Result.ok();
    }
}
