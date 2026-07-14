package com.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.common.BusinessException;
import com.factory.dto.*;
import com.factory.entity.*;
import com.factory.mapper.*;
import com.factory.service.IInventoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryServiceImpl extends ServiceImpl<InventoryMapper, Inventory> implements IInventoryService {

    @Autowired
    private InventoryTransactionMapper transactionMapper;
    @Autowired
    private MaterialMapper materialMapper;
    @Autowired
    private WorkOrderMapper workOrderMapper;
    @Autowired
    private SalesOrderMapper salesOrderMapper;
    @Autowired
    private SalesOrderItemMapper salesOrderItemMapper;

    @Override
    public Page<InventoryVO> pageInventory(InventoryQuery query) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        if (query.getMaterialId() != null) {
            wrapper.eq(Inventory::getMaterialId, query.getMaterialId());
        }
        if (query.getBatchNo() != null && !query.getBatchNo().isEmpty()) {
            wrapper.eq(Inventory::getBatchNo, query.getBatchNo());
        }
        wrapper.orderByDesc(Inventory::getId);

        Page<Inventory> page = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return (Page<InventoryVO>) page.convert(inv -> {
            InventoryVO vo = new InventoryVO();
            BeanUtils.copyProperties(inv, vo);
            Material m = materialMapper.selectById(inv.getMaterialId());
            if (m != null) {
                vo.setMaterialCode(m.getMaterialCode());
                vo.setMaterialName(m.getName());
                vo.setMaterialUnit(m.getUnit());
            }
            vo.setAvailableQty(inv.getQuantity().subtract(inv.getLockedQty()));
            return vo;
        });
    }

    @Override
    @Transactional
    public boolean issueMaterial(PickingRequest request) {
        WorkOrder wo = workOrderMapper.selectById(request.getWorkOrderId());
        if (wo == null) throw new BusinessException("Work order not found");

        BigDecimal qty = request.getQuantity() != null ? request.getQuantity() : BigDecimal.ONE;

        // Find inventory record
        Inventory inv = getOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getMaterialId, request.getMaterialId())
                .eq(Inventory::getBatchNo, request.getBatchNo()));
        if (inv == null) throw new BusinessException("Inventory not found for this material and batch");

        if (inv.getQuantity().subtract(inv.getLockedQty()).compareTo(qty) < 0) {
            throw new BusinessException("Insufficient available inventory");
        }

        inv.setQuantity(inv.getQuantity().subtract(qty));
        updateById(inv);

        InventoryTransaction tx = new InventoryTransaction();
        tx.setMaterialId(request.getMaterialId());
        tx.setBatchNo(request.getBatchNo());
        tx.setTransactionType(2); // production issuing
        tx.setQuantity(qty.negate());
        tx.setReferenceNo(wo.getWoNo());
        tx.setCreateTime(LocalDateTime.now());
        transactionMapper.insert(tx);
        return true;
    }

    @Override
    @Transactional
    public boolean receiptGoods(ReceiptRequest request) {
        WorkOrder wo = workOrderMapper.selectById(request.getWorkOrderId());
        if (wo == null) throw new BusinessException("Work order not found");

        // Add to inventory
        Inventory inv = getOne(new LambdaQueryWrapper<Inventory>()
                .eq(Inventory::getMaterialId, wo.getMaterialId())
                .eq(Inventory::getBatchNo, request.getBatchNo()));
        if (inv == null) {
            inv = new Inventory();
            inv.setMaterialId(wo.getMaterialId());
            inv.setBatchNo(request.getBatchNo());
            inv.setQuantity(request.getQuantity());
            inv.setLockedQty(BigDecimal.ZERO);
            save(inv);
        } else {
            inv.setQuantity(inv.getQuantity().add(request.getQuantity()));
            updateById(inv);
        }

        InventoryTransaction tx = new InventoryTransaction();
        tx.setMaterialId(wo.getMaterialId());
        tx.setBatchNo(request.getBatchNo());
        tx.setTransactionType(3); // finished goods receipt
        tx.setQuantity(request.getQuantity());
        tx.setReferenceNo(wo.getWoNo());
        tx.setCreateTime(LocalDateTime.now());
        transactionMapper.insert(tx);
        return true;
    }

    @Override
    @Transactional
    public boolean shipOrder(Long orderId) {
        SalesOrder order = salesOrderMapper.selectById(orderId);
        if (order == null) throw new BusinessException("Order not found");
        if (order.getStatus() == 4) throw new BusinessException("Order already shipped");

        List<SalesOrderItem> items = salesOrderItemMapper.selectList(
                new LambdaQueryWrapper<SalesOrderItem>().eq(SalesOrderItem::getOrderId, orderId));
        for (var item : items) {
            // Find inventory to deduct
            List<Inventory> invs = list(new LambdaQueryWrapper<Inventory>()
                    .eq(Inventory::getMaterialId, item.getMaterialId())
                    .gt(Inventory::getQuantity, 0)
                    .orderByAsc(Inventory::getId));
            if (invs.isEmpty()) throw new BusinessException("No inventory for material: " + item.getMaterialId());

            Inventory inv = invs.get(0);
            BigDecimal qty = BigDecimal.valueOf(item.getQuantity());
            if (inv.getQuantity().compareTo(qty) < 0) {
                throw new BusinessException("Insufficient inventory for shipping");
            }
            inv.setQuantity(inv.getQuantity().subtract(qty));
            updateById(inv);

            InventoryTransaction tx = new InventoryTransaction();
            tx.setMaterialId(item.getMaterialId());
            tx.setBatchNo(inv.getBatchNo());
            tx.setTransactionType(4); // sales shipping
            tx.setQuantity(qty.negate());
            tx.setReferenceNo(order.getOrderNo());
            tx.setCreateTime(LocalDateTime.now());
            transactionMapper.insert(tx);
        }

        order.setStatus(4); // shipped
        salesOrderMapper.updateById(order);
        return true;
    }

    @Override
    public List<InventoryTransaction> getTransactions(Long materialId) {
        LambdaQueryWrapper<InventoryTransaction> wrapper = new LambdaQueryWrapper<>();
        if (materialId != null) wrapper.eq(InventoryTransaction::getMaterialId, materialId);
        wrapper.orderByDesc(InventoryTransaction::getCreateTime);
        return transactionMapper.selectList(wrapper);
    }
}
