CREATE DATABASE IF NOT EXISTS toy_factory DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE toy_factory;

-- 1. 用户表 (sys_user)
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '登录账号',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `real_name` varchar(50) DEFAULT NULL COMMENT '真实姓名',
  `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `status` tinyint DEFAULT '1' COMMENT '状态 1启用 0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 角色表 (sys_role)
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_code` varchar(50) NOT NULL,
  `role_name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 初始化基础角色
INSERT INTO `sys_role` (id, role_code, role_name) VALUES 
(1, 'admin', '系统管理员'),
(2, 'planner', '计划调度员'),
(3, 'warehouse', '仓库管理员'),
(4, 'operator', '车间操作工'),
(5, 'qa', '质检员'),
(6, 'manager', '车间主管'),
(7, 'maintenance', '设备维护员');

-- 3. 物料表 (material)
CREATE TABLE `material` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `material_code` varchar(50) NOT NULL COMMENT '物料编码',
  `name` varchar(100) NOT NULL COMMENT '名称',
  `category` tinyint NOT NULL COMMENT '类别：1成品 2半成品 3原材料',
  `unit` varchar(10) DEFAULT 'PCS' COMMENT '单位',
  `spec` varchar(100) DEFAULT NULL COMMENT '规格',
  `enable_serial` tinyint DEFAULT '0' COMMENT '是否序列号管理 1是 0否',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_material_code` (`material_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料表';

-- 4. BOM表 (bom)
CREATE TABLE `bom` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `parent_material_id` bigint NOT NULL COMMENT '父项物料ID',
  `version` varchar(20) NOT NULL COMMENT '版本号',
  `status` tinyint DEFAULT '1' COMMENT '状态 1启用 0禁用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BOM表';

-- 5. BOM明细表 (bom_detail)
CREATE TABLE `bom_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `bom_id` bigint NOT NULL COMMENT '所属BOM',
  `child_material_id` bigint NOT NULL COMMENT '子项物料ID',
  `quantity` decimal(10,2) NOT NULL COMMENT '用量',
  `position` varchar(50) DEFAULT NULL COMMENT '位号说明',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='BOM明细表';

-- 6. 销售订单表 (sales_order)
CREATE TABLE `sales_order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `customer_name` varchar(100) NOT NULL COMMENT '客户名称',
  `order_date` datetime NOT NULL COMMENT '下单日期',
  `delivery_date` date NOT NULL COMMENT '交付日期',
  `status` tinyint DEFAULT '1' COMMENT '状态：1待审核 2已审核 3生产中 4已出货 5取消',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- 7. 销售订单明细 (sales_order_item)
CREATE TABLE `sales_order_item` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `material_id` bigint NOT NULL COMMENT '成品物料ID',
  `quantity` int NOT NULL COMMENT '数量',
  `price` decimal(10,2) DEFAULT NULL COMMENT '单价',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单明细';

-- 8. 生产工单表 (work_order)
CREATE TABLE `work_order` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `wo_no` varchar(50) NOT NULL COMMENT '工单号',
  `sales_order_id` bigint DEFAULT NULL COMMENT '关联销售订单',
  `material_id` bigint NOT NULL COMMENT '生产的成品物料ID',
  `quantity` int NOT NULL COMMENT '计划生产数量',
  `completed_qty` int DEFAULT '0' COMMENT '已完成数量',
  `status` tinyint DEFAULT '1' COMMENT '1已计划 2已下达 3生产中 4已完工 5已关闭',
  `plan_start_time` datetime DEFAULT NULL,
  `plan_end_time` datetime DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_wo_no` (`wo_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产工单表';

-- 9. 工序路线表 (routing)
CREATE TABLE `routing` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `material_id` bigint NOT NULL COMMENT '成品物料ID',
  `name` varchar(100) NOT NULL COMMENT '路线名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工序路线表';

-- 10. 工序步骤表 (routing_step)
CREATE TABLE `routing_step` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `routing_id` bigint NOT NULL COMMENT '路线ID',
  `step_seq` int NOT NULL COMMENT '顺序号',
  `step_name` varchar(100) NOT NULL COMMENT '步骤名称',
  `work_center` varchar(50) DEFAULT NULL COMMENT '工作中心编码',
  `default_man_hours` decimal(5,2) DEFAULT NULL COMMENT '标准工时',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工序步骤表';

-- 11. 工单工序表 (work_order_step)
CREATE TABLE `work_order_step` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `work_order_id` bigint NOT NULL COMMENT '工单ID',
  `step_seq` int NOT NULL COMMENT '顺序',
  `step_name` varchar(100) NOT NULL,
  `work_center` varchar(50) DEFAULT NULL,
  `plan_hours` decimal(5,2) DEFAULT NULL,
  `status` tinyint DEFAULT '1' COMMENT '1待生产 2生产中 3已完成',
  `start_time` datetime DEFAULT NULL,
  `end_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工单工序表';

-- 12. 报工记录表 (work_report)
CREATE TABLE `work_report` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `work_order_step_id` bigint NOT NULL COMMENT '工序步骤ID',
  `user_id` bigint NOT NULL COMMENT '操作工ID',
  `report_type` tinyint NOT NULL COMMENT '1开工 2完工报工',
  `good_qty` int DEFAULT '0' COMMENT '良品数',
  `defect_qty` int DEFAULT '0' COMMENT '不良数',
  `report_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `remark` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报工记录表';

-- 13. 不良记录表 (defect_record)
CREATE TABLE `defect_record` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `work_report_id` bigint NOT NULL COMMENT '关联报工记录',
  `defect_code` varchar(20) NOT NULL COMMENT '不良代码',
  `quantity` int NOT NULL COMMENT '数量',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='不良记录表';

-- 14. 库存表 (inventory)
CREATE TABLE `inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `material_id` bigint NOT NULL,
  `batch_no` varchar(50) NOT NULL COMMENT '批次号',
  `warehouse_id` bigint DEFAULT NULL,
  `quantity` decimal(10,2) NOT NULL DEFAULT '0.00',
  `locked_qty` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '已分配量',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 15. 库存事务表 (inventory_transaction)
CREATE TABLE `inventory_transaction` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `material_id` bigint NOT NULL,
  `batch_no` varchar(50) NOT NULL,
  `transaction_type` tinyint NOT NULL COMMENT '1采购入库 2生产发料 3完工入库 4销售出库 5报废出库',
  `quantity` decimal(10,2) NOT NULL COMMENT '正入库，负出库',
  `reference_no` varchar(50) DEFAULT NULL COMMENT '来源单号',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存事务表';

-- 16. 质检记录表 (qc_inspection)
CREATE TABLE `qc_inspection` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `inspection_type` tinyint NOT NULL COMMENT '1 IQC 2 IPQC 3 OQC',
  `source_id` bigint NOT NULL COMMENT '来源工单或收货单',
  `sample_qty` int NOT NULL COMMENT '抽样数',
  `defect_qty` int NOT NULL COMMENT '不合格数',
  `result` tinyint NOT NULL COMMENT '1合格 2不合格',
  `inspector_id` bigint NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检记录表';

-- 17. 异常呼叫表 (andon_call)
CREATE TABLE `andon_call` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `work_center` varchar(50) NOT NULL,
  `call_type` varchar(20) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `status` tinyint DEFAULT '1' COMMENT '1待处理 2处理中 3已解决',
  `caller_id` bigint NOT NULL,
  `handler_id` bigint DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `resolve_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常呼叫表';
