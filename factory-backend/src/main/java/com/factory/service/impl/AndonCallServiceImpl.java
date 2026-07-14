package com.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.common.BusinessException;
import com.factory.dto.AndonCallForm;
import com.factory.dto.AndonCallVO;
import com.factory.dto.AndonResolveDTO;
import com.factory.entity.AndonCall;
import com.factory.entity.SysUser;
import com.factory.mapper.AndonCallMapper;
import com.factory.mapper.SysUserMapper;
import com.factory.service.IAndonCallService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AndonCallServiceImpl extends ServiceImpl<AndonCallMapper, AndonCall> implements IAndonCallService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public List<AndonCallVO> listActive() {
        List<AndonCall> calls = list(new LambdaQueryWrapper<AndonCall>()
                .in(AndonCall::getStatus, 1, 2)
                .orderByDesc(AndonCall::getCreateTime));
        return calls.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean triggerAndon(AndonCallForm form, Long callerId) {
        AndonCall call = new AndonCall();
        BeanUtils.copyProperties(form, call);
        call.setCallerId(callerId);
        call.setStatus(1);
        call.setCreateTime(LocalDateTime.now());
        return save(call);
    }

    @Override
    @Transactional
    public boolean handleAndon(Long id, Long handlerId) {
        AndonCall call = getById(id);
        if (call == null) throw new BusinessException("Andon call not found");
        if (call.getStatus() != 1) throw new BusinessException("Only pending calls can be handled");
        call.setStatus(2);
        call.setHandlerId(handlerId);
        return updateById(call);
    }

    @Override
    @Transactional
    public boolean resolveAndon(Long id, AndonResolveDTO dto) {
        AndonCall call = getById(id);
        if (call == null) throw new BusinessException("Andon call not found");
        call.setStatus(3);
        call.setHandlerId(dto.getHandlerId());
        call.setResolveTime(LocalDateTime.now());
        return updateById(call);
    }

    private AndonCallVO toVO(AndonCall call) {
        AndonCallVO vo = new AndonCallVO();
        BeanUtils.copyProperties(call, vo);
        vo.setStatusText(statusText(call.getStatus()));

        SysUser caller = sysUserMapper.selectById(call.getCallerId());
        if (caller != null) vo.setCallerName(caller.getRealName());

        if (call.getHandlerId() != null) {
            SysUser handler = sysUserMapper.selectById(call.getHandlerId());
            if (handler != null) vo.setHandlerName(handler.getRealName());
        }
        return vo;
    }

    private String statusText(Integer status) {
        return switch (status) {
            case 1 -> "待处理";
            case 2 -> "处理中";
            case 3 -> "已解决";
            default -> "未知";
        };
    }
}
