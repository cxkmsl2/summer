package com.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.common.BusinessException;
import com.factory.dto.SalesOrderForm;
import com.factory.dto.SalesOrderItemForm;
import com.factory.dto.SalesOrderQuery;
import com.factory.dto.SalesOrderVO;
import com.factory.entity.Material;
import com.factory.entity.SalesOrder;
import com.factory.entity.SalesOrderItem;
import com.factory.mapper.MaterialMapper;
import com.factory.mapper.SalesOrderItemMapper;
import com.factory.mapper.SalesOrderMapper;
import com.factory.service.ISalesOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SalesOrderServiceImpl extends ServiceImpl<SalesOrderMapper, SalesOrder> implements ISalesOrderService {

    @Autowired
    private SalesOrderItemMapper itemMapper;
    @Autowired
    private MaterialMapper materialMapper;
    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Override
    public Page<SalesOrderVO> pageOrders(SalesOrderQuery query) {
        LambdaQueryWrapper<SalesOrder> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getOrderNo())) {
            wrapper.like(SalesOrder::getOrderNo, query.getOrderNo());
        }
        if (StringUtils.hasText(query.getCustomerName())) {
            wrapper.like(SalesOrder::getCustomerName, query.getCustomerName());
        }
        if (query.getStatus() != null) {
            wrapper.eq(SalesOrder::getStatus, query.getStatus());
        }
        wrapper.orderByDesc(SalesOrder::getCreateTime);

        Page<SalesOrder> page = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return (Page<SalesOrderVO>) page.convert(this::toVO);
    }

    @Override
    public SalesOrderVO getOrderVO(Long id) {
        SalesOrder order = getById(id);
        return order != null ? toVO(order) : null;
    }

    @Override
    @Transactional
    public boolean createOrder(SalesOrderForm form) {
        SalesOrder order = new SalesOrder();
        order.setOrderNo("SO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));
        order.setCustomerName(form.getCustomerName());
        order.setOrderDate(LocalDateTime.now());
        order.setDeliveryDate(form.getDeliveryDate());
        order.setStatus(1);
        save(order);

        for (SalesOrderItemForm itemForm : form.getItems()) {
            SalesOrderItem item = new SalesOrderItem();
            item.setOrderId(order.getId());
            item.setMaterialId(itemForm.getMaterialId());
            item.setQuantity(itemForm.getQuantity());
            item.setPrice(itemForm.getPrice());
            itemMapper.insert(item);
        }
        return true;
    }

    @Override
    @Transactional
    public boolean approveOrder(Long id) {
        SalesOrder order = getById(id);
        if (order == null) throw new BusinessException("Order not found");
        if (order.getStatus() != 1) throw new BusinessException("Only pending orders can be approved");
        order.setStatus(2);
        return updateById(order);
    }

    @Override
    @Transactional
    public boolean cancelOrder(Long id) {
        SalesOrder order = getById(id);
        if (order == null) throw new BusinessException("Order not found");
        if (order.getStatus() == 4) throw new BusinessException("Shipped orders cannot be cancelled");
        order.setStatus(5);
        return updateById(order);
    }

    private SalesOrderVO toVO(SalesOrder order) {
        SalesOrderVO vo = new SalesOrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setCustomerName(order.getCustomerName());
        vo.setOrderDate(order.getOrderDate());
        vo.setDeliveryDate(order.getDeliveryDate());
        vo.setStatus(order.getStatus());
        vo.setCreateTime(order.getCreateTime());
        vo.setStatusText(statusText(order.getStatus()));

        List<SalesOrderItem> items = itemMapper.selectList(
                new LambdaQueryWrapper<SalesOrderItem>().eq(SalesOrderItem::getOrderId, order.getId()));
        List<SalesOrderVO.SalesOrderItemVO> itemVOs = items.stream().map(item -> {
            SalesOrderVO.SalesOrderItemVO ivo = new SalesOrderVO.SalesOrderItemVO();
            ivo.setId(item.getId());
            ivo.setMaterialId(item.getMaterialId());
            ivo.setQuantity(item.getQuantity());
            ivo.setPrice(item.getPrice());
            Material m = materialMapper.selectById(item.getMaterialId());
            if (m != null) {
                ivo.setMaterialName(m.getName());
                ivo.setMaterialCode(m.getMaterialCode());
            }
            return ivo;
        }).collect(Collectors.toList());
        vo.setItems(itemVOs);
        return vo;
    }

    private String statusText(Integer status) {
        return switch (status) {
            case 1 -> "待审核";
            case 2 -> "已审核";
            case 3 -> "生产中";
            case 4 -> "已出货";
            case 5 -> "已取消";
            default -> "未知";
        };
    }
}
