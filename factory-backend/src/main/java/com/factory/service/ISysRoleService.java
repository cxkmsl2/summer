package com.factory.service;

import com.factory.entity.SysRole;

import java.util.List;

public interface ISysRoleService {
    List<SysRole> listAll();
    SysRole getById(Long id);
}
