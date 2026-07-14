package com.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.dto.RoutingForm;
import com.factory.dto.RoutingVO;
import com.factory.entity.Material;
import com.factory.entity.Routing;
import com.factory.entity.RoutingStep;
import com.factory.mapper.MaterialMapper;
import com.factory.mapper.RoutingMapper;
import com.factory.mapper.RoutingStepMapper;
import com.factory.service.IRoutingService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoutingServiceImpl extends ServiceImpl<RoutingMapper, Routing> implements IRoutingService {

    @Autowired
    private RoutingStepMapper stepMapper;
    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public RoutingVO getRoutingVO(Long id) {
        Routing routing = getById(id);
        if (routing == null) return null;
        return toVO(routing);
    }

    @Override
    public List<RoutingVO> listByMaterial(Long materialId) {
        List<Routing> routings;
        if (materialId != null) {
            routings = lambdaQuery().eq(Routing::getMaterialId, materialId).list();
        } else {
            routings = list();
        }
        return routings.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean createRouting(RoutingForm form) {
        Routing routing = new Routing();
        routing.setMaterialId(form.getMaterialId());
        routing.setName(form.getName());
        save(routing);

        for (var sf : form.getSteps()) {
            RoutingStep step = new RoutingStep();
            step.setRoutingId(routing.getId());
            step.setStepSeq(sf.getStepSeq());
            step.setStepName(sf.getStepName());
            step.setWorkCenter(sf.getWorkCenter());
            step.setDefaultManHours(sf.getDefaultManHours());
            stepMapper.insert(step);
        }
        return true;
    }

    @Override
    @Transactional
    public boolean deleteRouting(Long id) {
        stepMapper.delete(new LambdaQueryWrapper<RoutingStep>().eq(RoutingStep::getRoutingId, id));
        return removeById(id);
    }

    private RoutingVO toVO(Routing routing) {
        RoutingVO vo = new RoutingVO();
        BeanUtils.copyProperties(routing, vo);

        Material m = materialMapper.selectById(routing.getMaterialId());
        if (m != null) {
            vo.setMaterialName(m.getName());
            vo.setMaterialCode(m.getMaterialCode());
        }

        List<RoutingStep> steps = stepMapper.selectList(
                new LambdaQueryWrapper<RoutingStep>()
                        .eq(RoutingStep::getRoutingId, routing.getId())
                        .orderByAsc(RoutingStep::getStepSeq));
        List<RoutingVO.RoutingStepVO> stepVOs = new ArrayList<>();
        for (var s : steps) {
            RoutingVO.RoutingStepVO svo = new RoutingVO.RoutingStepVO();
            BeanUtils.copyProperties(s, svo);
            stepVOs.add(svo);
        }
        vo.setSteps(stepVOs);
        return vo;
    }
}
