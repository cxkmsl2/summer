package com.factory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.*;
import com.factory.entity.Inventory;
import com.factory.entity.InventoryTransaction;

import java.util.List;

public interface IInventoryService extends IService<Inventory> {
    Page<InventoryVO> pageInventory(InventoryQuery query);
    boolean issueMaterial(PickingRequest request);
    boolean receiptGoods(ReceiptRequest request);
    boolean shipOrder(Long orderId);
    List<InventoryTransaction> getTransactions(Long materialId);
}
