package com.factory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.entity.SysRole;
import com.factory.mapper.SysRoleMapper;
import com.factory.service.ISysRoleService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {

    @Override
    public List<SysRole> listAll() {
        return list();
    }

    @Override
    public SysRole getById(Long id) {
        return super.getById(id);
    }
}
