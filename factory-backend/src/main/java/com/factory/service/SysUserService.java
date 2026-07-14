package com.factory.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.common.BusinessException;
import com.factory.dto.UserForm;
import com.factory.dto.UserPageQuery;
import com.factory.dto.UserVO;
import com.factory.entity.SysRole;
import com.factory.entity.SysUser;
import com.factory.mapper.SysRoleMapper;
import com.factory.mapper.SysUserMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class SysUserService extends ServiceImpl<SysUserMapper, SysUser> implements ISysUserService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public SysUser findByUsername(String username) {
        return lambdaQuery().eq(SysUser::getUsername, username).one();
    }

    @Override
    public String getRoleCodeById(Long roleId) {
        if (roleId == null) return "operator";
        SysRole role = sysRoleMapper.selectById(roleId);
        return role != null ? role.getRoleCode() : "operator";
    }

    @Override
    public Page<UserVO> pageUsers(UserPageQuery query) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getUsername())) {
            wrapper.like(SysUser::getUsername, query.getUsername());
        }
        if (StringUtils.hasText(query.getRealName())) {
            wrapper.like(SysUser::getRealName, query.getRealName());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> page = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);

        return (Page<UserVO>) page.convert(user -> {
            UserVO vo = new UserVO();
            BeanUtils.copyProperties(user, vo);
            SysRole role = sysRoleMapper.selectById(user.getRoleId());
            if (role != null) {
                vo.setRoleName(role.getRoleName());
            }
            return vo;
        });
    }

    @Override
    @Transactional
    public boolean createUser(UserForm form) {
        SysUser exist = findByUsername(form.getUsername());
        if (exist != null) {
            throw new BusinessException("Username already exists");
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(form, user);
        if (StringUtils.hasText(form.getPassword())) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        } else {
            user.setPassword(passwordEncoder.encode("123456"));
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        return save(user);
    }

    @Override
    @Transactional
    public boolean updateUser(Long id, UserForm form) {
        SysUser user = getById(id);
        if (user == null) {
            throw new BusinessException("User not found");
        }
        BeanUtils.copyProperties(form, user, "password", "username");
        if (StringUtils.hasText(form.getPassword())) {
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        user.setId(id);
        return updateById(user);
    }

    @Override
    public List<SysUser> listByRole(Long roleId) {
        return lambdaQuery().eq(SysUser::getRoleId, roleId).eq(SysUser::getStatus, 1).list();
    }
}
