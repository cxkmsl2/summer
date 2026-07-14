package com.factory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.common.BusinessException;
import com.factory.dto.BomForm;
import com.factory.dto.BomVO;
import com.factory.entity.Bom;
import com.factory.entity.BomDetail;
import com.factory.entity.Material;
import com.factory.mapper.BomDetailMapper;
import com.factory.mapper.BomMapper;
import com.factory.mapper.MaterialMapper;
import com.factory.service.IBomService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BomServiceImpl extends ServiceImpl<BomMapper, Bom> implements IBomService {

    @Autowired
    private BomDetailMapper bomDetailMapper;
    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public BomVO getBomVO(Long id) {
        Bom bom = getById(id);
        if (bom == null) return null;
        return toBomVO(bom);
    }

    @Override
    public List<BomVO> listBoms(Long materialId) {
        List<Bom> boms;
        if (materialId != null) {
            boms = lambdaQuery().eq(Bom::getParentMaterialId, materialId).list();
        } else {
            boms = lambdaQuery().eq(Bom::getStatus, 1).list();
        }
        return boms.stream().map(this::toBomVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean createBom(BomForm form) {
        Bom bom = new Bom();
        bom.setParentMaterialId(form.getParentMaterialId());
        bom.setVersion(form.getVersion());
        bom.setStatus(1);
        bom.setCreateTime(LocalDateTime.now());
        save(bom);

        for (var item : form.getItems()) {
            BomDetail detail = new BomDetail();
            detail.setBomId(bom.getId());
            detail.setChildMaterialId(item.getChildMaterialId());
            detail.setQuantity(item.getQuantity());
            detail.setPosition(item.getPosition());
            bomDetailMapper.insert(detail);
        }
        return true;
    }

    @Override
    @Transactional
    public boolean deleteBom(Long id) {
        bomDetailMapper.delete(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BomDetail>()
                .eq(BomDetail::getBomId, id));
        return removeById(id);
    }

    private BomVO toBomVO(Bom bom) {
        BomVO vo = new BomVO();
        BeanUtils.copyProperties(bom, vo);

        Material parent = materialMapper.selectById(bom.getParentMaterialId());
        if (parent != null) {
            vo.setParentMaterialName(parent.getName());
            vo.setParentMaterialCode(parent.getMaterialCode());
        }

        List<BomDetail> details = bomDetailMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<BomDetail>()
                        .eq(BomDetail::getBomId, bom.getId()));
        List<BomVO.BomDetailVO> detailVOs = new ArrayList<>();
        for (var d : details) {
            BomVO.BomDetailVO dvo = new BomVO.BomDetailVO();
            BeanUtils.copyProperties(d, dvo);
            Material child = materialMapper.selectById(d.getChildMaterialId());
            if (child != null) {
                dvo.setChildMaterialName(child.getName());
                dvo.setChildMaterialCode(child.getMaterialCode());
                dvo.setChildMaterialUnit(child.getUnit());
            }
            detailVOs.add(dvo);
        }
        vo.setItems(detailVOs);
        return vo;
    }
}
