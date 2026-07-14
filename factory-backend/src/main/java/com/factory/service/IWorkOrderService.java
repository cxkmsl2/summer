package com.factory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.*;
import com.factory.entity.WorkOrder;

public interface IWorkOrderService extends IService<WorkOrder> {
    Page<WorkOrderVO> pageWorkOrders(WorkOrderQuery query);
    WorkOrderVO getWorkOrderVO(Long id);
    Long createWorkOrder(WorkOrderForm form);
    boolean releaseWorkOrder(Long id, WorkOrderReleaseDTO dto);
    boolean closeWorkOrder(Long id);
    String generateWoNo();
}
