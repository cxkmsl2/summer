package com.factory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.AndonCallForm;
import com.factory.dto.AndonCallVO;
import com.factory.dto.AndonResolveDTO;
import com.factory.entity.AndonCall;

import java.util.List;

public interface IAndonCallService extends IService<AndonCall> {
    List<AndonCallVO> listActive();
    boolean triggerAndon(AndonCallForm form, Long callerId);
    boolean handleAndon(Long id, Long handlerId);
    boolean resolveAndon(Long id, AndonResolveDTO dto);
}
