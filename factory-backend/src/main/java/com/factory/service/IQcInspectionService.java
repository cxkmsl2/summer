package com.factory.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.factory.dto.*;
import com.factory.entity.QcInspection;

public interface IQcInspectionService extends IService<QcInspection> {
    Page<QcInspectionVO> pageInspections(InspectionQuery query);
    QcInspectionVO getInspectionVO(Long id);
    boolean createInspection(QcInspectionForm form, Long inspectorId);
}
