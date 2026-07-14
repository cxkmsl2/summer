package com.factory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.factory.common.Result;
import com.factory.dto.*;
import com.factory.entity.Material;
import com.factory.service.MaterialService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/materials")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    @GetMapping
    public Result<Page<Material>> list(MaterialQuery query) {
        return Result.ok(materialService.pageMaterials(query));
    }

    @GetMapping("/all")
    public Result<List<Material>> all(@RequestParam(required = false) Integer category) {
        if (category != null) {
            return Result.ok(materialService.listByCategory(category));
        }
        return Result.ok(materialService.list());
    }

    @GetMapping("/{id}")
    public Result<Material> getById(@PathVariable Long id) {
        return Result.ok(materialService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> add(@Valid @RequestBody MaterialForm form) {
        materialService.createMaterial(form);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLANNER')")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody MaterialForm form) {
        materialService.updateMaterial(id, form);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        materialService.removeById(id);
        return Result.ok();
    }
}
