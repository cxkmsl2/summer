package com.factory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.BomForm;
import com.factory.dto.BomVO;
import com.factory.entity.Bom;

import java.util.List;

public interface IBomService extends IService<Bom> {
    BomVO getBomVO(Long id);
    List<BomVO> listBoms(Long materialId);
    boolean createBom(BomForm form);
    boolean deleteBom(Long id);
}
