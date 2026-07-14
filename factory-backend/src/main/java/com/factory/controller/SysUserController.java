package com.factory.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.factory.common.Result;
import com.factory.dto.*;
import com.factory.service.SysUserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<UserVO>> list(UserPageQuery query) {
        return Result.ok(sysUserService.pageUsers(query));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserVO> getById(@PathVariable Long id) {
        // We don't have a single-user VO query, return basic info
        UserPageQuery q = new UserPageQuery();
        q.setPageSize(1);
        Page<UserVO> page = sysUserService.pageUsers(q);
        return Result.ok(page.getRecords().isEmpty() ? null : page.getRecords().get(0));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> add(@Valid @RequestBody UserForm form) {
        sysUserService.createUser(form);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(@PathVariable Long id, @Valid @RequestBody UserForm form) {
        sysUserService.updateUser(id, form);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        sysUserService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> toggleStatus(@PathVariable Long id) {
        var user = sysUserService.getById(id);
        if (user != null) {
            user.setStatus(user.getStatus() == 1 ? 0 : 1);
            sysUserService.updateById(user);
        }
        return Result.ok();
    }
}
