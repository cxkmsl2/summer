package com.factory.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.dto.MaterialForm;
import com.factory.dto.MaterialQuery;
import com.factory.entity.Material;
import com.factory.mapper.MaterialMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class MaterialService extends ServiceImpl<MaterialMapper, Material> implements IMaterialService {

    @Override
    public Page<Material> pageMaterials(MaterialQuery query) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getMaterialCode())) {
            wrapper.like(Material::getMaterialCode, query.getMaterialCode());
        }
        if (StringUtils.hasText(query.getName())) {
            wrapper.like(Material::getName, query.getName());
        }
        if (query.getCategory() != null) {
            wrapper.eq(Material::getCategory, query.getCategory());
        }
        wrapper.orderByDesc(Material::getCreateTime);
        return page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
    }

    @Override
    public boolean createMaterial(MaterialForm form) {
        Material material = new Material();
        BeanUtils.copyProperties(form, material);
        return save(material);
    }

    @Override
    public boolean updateMaterial(Long id, MaterialForm form) {
        Material material = getById(id);
        if (material == null) {
            return false;
        }
        BeanUtils.copyProperties(form, material);
        material.setId(id);
        return updateById(material);
    }

    @Override
    public List<Material> listByCategory(Integer category) {
        return lambdaQuery().eq(Material::getCategory, category).list();
    }
}
