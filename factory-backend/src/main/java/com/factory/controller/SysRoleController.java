package com.factory.controller;

import com.factory.common.Result;
import com.factory.dto.RoleDTO;
import com.factory.entity.SysRole;
import com.factory.service.ISysRoleService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/roles")
public class SysRoleController {

    @Autowired
    private ISysRoleService sysRoleService;

    @GetMapping
    public Result<List<RoleDTO>> list() {
        List<SysRole> roles = sysRoleService.listAll();
        List<RoleDTO> dtos = roles.stream().map(r -> {
            RoleDTO dto = new RoleDTO();
            BeanUtils.copyProperties(r, dto);
            return dto;
        }).collect(Collectors.toList());
        return Result.ok(dtos);
    }
}
