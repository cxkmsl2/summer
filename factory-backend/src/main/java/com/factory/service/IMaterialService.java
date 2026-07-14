package com.factory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.MaterialForm;
import com.factory.dto.MaterialQuery;
import com.factory.entity.Material;

import java.util.List;

public interface IMaterialService extends IService<Material> {
    Page<Material> pageMaterials(MaterialQuery query);
    boolean createMaterial(MaterialForm form);
    boolean updateMaterial(Long id, MaterialForm form);
    List<Material> listByCategory(Integer category);
}
