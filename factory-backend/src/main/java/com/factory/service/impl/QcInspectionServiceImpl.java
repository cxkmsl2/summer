package com.factory.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.factory.dto.InspectionQuery;
import com.factory.dto.QcInspectionForm;
import com.factory.dto.QcInspectionVO;
import com.factory.entity.QcInspection;
import com.factory.entity.SysUser;
import com.factory.entity.WorkOrder;
import com.factory.mapper.QcInspectionMapper;
import com.factory.mapper.SysUserMapper;
import com.factory.mapper.WorkOrderMapper;
import com.factory.service.IQcInspectionService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class QcInspectionServiceImpl extends ServiceImpl<QcInspectionMapper, QcInspection> implements IQcInspectionService {

    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private WorkOrderMapper workOrderMapper;

    @Override
    public Page<QcInspectionVO> pageInspections(InspectionQuery query) {
        LambdaQueryWrapper<QcInspection> wrapper = new LambdaQueryWrapper<>();
        if (query.getInspectionType() != null) {
            wrapper.eq(QcInspection::getInspectionType, query.getInspectionType());
        }
        if (query.getResult() != null) {
            wrapper.eq(QcInspection::getResult, query.getResult());
        }
        wrapper.orderByDesc(QcInspection::getCreateTime);

        Page<QcInspection> page = page(new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return (Page<QcInspectionVO>) page.convert(this::toVO);
    }

    @Override
    public QcInspectionVO getInspectionVO(Long id) {
        QcInspection qc = getById(id);
        return qc != null ? toVO(qc) : null;
    }

    @Override
    @Transactional
    public boolean createInspection(QcInspectionForm form, Long inspectorId) {
        QcInspection qc = new QcInspection();
        BeanUtils.copyProperties(form, qc);
        qc.setInspectorId(inspectorId);
        qc.setCreateTime(LocalDateTime.now());
        if (qc.getDefectQty() == null) qc.setDefectQty(0);
        return save(qc);
    }

    private QcInspectionVO toVO(QcInspection qc) {
        QcInspectionVO vo = new QcInspectionVO();
        BeanUtils.copyProperties(qc, vo);
        vo.setInspectionTypeText(typeText(qc.getInspectionType()));
        vo.setResultText(qc.getResult() == 1 ? "合格" : "不合格");

        SysUser inspector = sysUserMapper.selectById(qc.getInspectorId());
        if (inspector != null) vo.setInspectorName(inspector.getRealName());

        WorkOrder wo = workOrderMapper.selectById(qc.getSourceId());
        if (wo != null) vo.setSourceNo(wo.getWoNo());

        return vo;
    }

    private String typeText(Integer type) {
        return switch (type) {
            case 1 -> "IQC (来料检验)";
            case 2 -> "IPQC (过程检验)";
            case 3 -> "OQC (出货检验)";
            default -> "未知";
        };
    }
}
