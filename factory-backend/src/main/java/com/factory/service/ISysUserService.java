package com.factory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.*;
import com.factory.entity.SysUser;

import java.util.List;

public interface ISysUserService extends IService<SysUser> {
    SysUser findByUsername(String username);
    String getRoleCodeById(Long roleId);
    Page<UserVO> pageUsers(UserPageQuery query);
    boolean createUser(UserForm form);
    boolean updateUser(Long id, UserForm form);
    List<SysUser> listByRole(Long roleId);
}
