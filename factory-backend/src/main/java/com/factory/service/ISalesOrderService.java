package com.factory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.SalesOrderForm;
import com.factory.dto.SalesOrderQuery;
import com.factory.dto.SalesOrderVO;
import com.factory.entity.SalesOrder;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface ISalesOrderService extends IService<SalesOrder> {
    Page<SalesOrderVO> pageOrders(SalesOrderQuery query);
    SalesOrderVO getOrderVO(Long id);
    boolean createOrder(SalesOrderForm form);
    boolean approveOrder(Long id);
    boolean cancelOrder(Long id);
}
