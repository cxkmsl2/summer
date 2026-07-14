package com.factory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.*;
import com.factory.entity.Routing;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface IRoutingService extends IService<Routing> {
    RoutingVO getRoutingVO(Long id);
    java.util.List<RoutingVO> listByMaterial(Long materialId);
    boolean createRouting(RoutingForm form);
    boolean deleteRouting(Long id);
}
