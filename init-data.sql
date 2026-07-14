-- ============================================================
-- 玩具汽车制造工厂系统 - 初始化数据脚本
-- ============================================================
CREATE DATABASE IF NOT EXISTS toy_factory DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE toy_factory;

SET NAMES utf8mb4;

-- ============================================================
-- 1. 角色表 (sys_role)
-- ============================================================
DROP TABLE IF EXISTS andon_call;
DROP TABLE IF EXISTS qc_inspection;
DROP TABLE IF EXISTS inventory_transaction;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS defect_record;
DROP TABLE IF EXISTS work_report;
DROP TABLE IF EXISTS work_order_step;
DROP TABLE IF EXISTS routing_step;
DROP TABLE IF EXISTS routing;
DROP TABLE IF EXISTS work_order;
DROP TABLE IF EXISTS sales_order_item;
DROP TABLE IF EXISTS sales_order;
DROP TABLE IF EXISTS bom_detail;
DROP TABLE IF EXISTS bom;
DROP TABLE IF EXISTS material;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;

CREATE TABLE sys_role (
  id bigint NOT NULL AUTO_INCREMENT,
  role_code varchar(50) NOT NULL,
  role_name varchar(50) NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO sys_role (id, role_code, role_name) VALUES
(1, 'admin', '系统管理员'),
(2, 'planner', '计划调度员'),
(3, 'warehouse', '仓库管理员'),
(4, 'operator', '车间操作工'),
(5, 'qa', '质检员'),
(6, 'manager', '车间主管'),
(7, 'maintenance', '设备维护员');

-- ============================================================
-- 2. 用户表 (sys_user)
-- ============================================================
CREATE TABLE sys_user (
  id bigint NOT NULL AUTO_INCREMENT,
  username varchar(50) NOT NULL,
  password varchar(255) NOT NULL,
  real_name varchar(50) DEFAULT NULL,
  role_id bigint DEFAULT NULL,
  phone varchar(20) DEFAULT NULL,
  status tinyint DEFAULT '1',
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 密码均为 123456 的 BCrypt 编码
INSERT INTO sys_user (id, username, password, real_name, role_id, phone, status) VALUES
(1,  'admin',        '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '系统管理员', 1, '13800000001', 1),
(2,  'planner',      '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '张计划',     2, '13800000002', 1),
(3,  'planner2',     '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '刘排产',     2, '13800000003', 1),
(4,  'warehouse',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '李仓管',     3, '13800000004', 1),
(5,  'warehouse2',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '赵库房',     3, '13800000005', 1),
(6,  'operator1',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '王操作',     4, '13800000006', 1),
(7,  'operator2',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '孙工位',     4, '13800000007', 1),
(8,  'operator3',    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '周生产',     4, '13800000008', 1),
(9,  'qa',           '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '赵质检',     5, '13800000009', 1),
(10, 'qa2',          '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '钱检验',     5, '13800000010', 1),
(11, 'manager',      '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '陈主管',     6, '13800000011', 1),
(12, 'maintenance',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '刘维护',     7, '13800000012', 1),
(13, 'maintenance2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '吴设备',     7, '13800000013', 1);

-- ============================================================
-- 3. 物料表 (material)
-- ============================================================
CREATE TABLE material (
  id bigint NOT NULL AUTO_INCREMENT,
  material_code varchar(50) NOT NULL,
  name varchar(100) NOT NULL,
  category tinyint NOT NULL,
  unit varchar(10) DEFAULT 'PCS',
  spec varchar(100) DEFAULT NULL,
  enable_serial tinyint DEFAULT '0',
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY idx_material_code (material_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 原材料 (category=3)
INSERT INTO material (id, material_code, name, category, unit, spec, enable_serial) VALUES
(1,  'RAW-001', 'ABS塑料颗粒',   3, 'KG',  '通用级 PA-757', 0),
(2,  'RAW-002', '微型直流马达',   3, 'PCS', '3V 15000RPM',  0),
(3,  'RAW-003', '橡胶轮胎',       3, 'PCS', '直径30mm 黑色', 0),
(4,  'RAW-004', '2.4G遥控电路板', 3, 'PCS', '2.4GHz 4CH',   0),
(5,  'RAW-005', '螺丝包(M2)',     3, 'BAG', 'M2x6 十字 100粒/包', 0),
(6,  'RAW-006', '回力发条',       3, 'PCS', '锌合金 标准型', 0),
(7,  'RAW-007', '惯性飞轮',       3, 'PCS', '铁质 30g',     0),
(8,  'RAW-008', '车轴',           3, 'PCS', '不锈钢 3mmx60mm', 0),
(9,  'RAW-009', '齿轮组',         3, 'SET', '4齿+8齿+12齿', 0),
(10, 'RAW-010', '车身贴纸',       3, 'PCS', 'PVC防水 A4',   0),
(11, 'RAW-011', '电池片',         3, 'PCS', 'AA簧片 镀镍',   0),
(12, 'RAW-012', '包装彩盒',       3, 'PCS', '350g灰板纸 20x12x10cm', 0),
(13, 'RAW-013', '弹簧',           3, 'PCS', '不锈钢 线径0.5mm', 0),
(14, 'RAW-014', '润滑油',         3, 'ML',  '锂基脂 3#',     0),
(15, 'RAW-015', '遥控器外壳',     3, 'PCS', 'ABS 黑色',     0),
(16, 'RAW-016', 'LED灯珠',        3, 'PCS', '5mm 红色',     0),
(17, 'RAW-017', '天线管',         3, 'PCS', '铜管 2mmx80mm', 0),
(18, 'RAW-018', 'PCB板',          3, 'PCS', 'FR4 1.6mm 50x30mm', 0);

-- 半成品 (category=2)
INSERT INTO material (id, material_code, name, category, unit, spec, enable_serial) VALUES
(19, 'SEMI-001', '注塑车壳(遥控车)',  2, 'PCS', 'ABS 红色 1:24',   1),
(20, 'SEMI-002', '注塑车壳(回力车)',  2, 'PCS', 'ABS 蓝色 1:32',   1),
(21, 'SEMI-003', '组装底盘(遥控车)',  2, 'PCS', '含马达+齿轮+车轴',  1),
(22, 'SEMI-004', '组装底盘(回力车)',  2, 'PCS', '含发条+车轴',      1),
(23, 'SEMI-005', '焊接主控板',        2, 'PCS', '已焊IC+晶振+天线座', 1),
(24, 'SEMI-006', '喷漆车壳(遥控车)',  2, 'PCS', '金属红 三层喷涂',   1),
(25, 'SEMI-007', '组装转向机构',      2, 'PCS', '含舵机+拉杆',      1),
(26, 'SEMI-008', '轮胎组件',          2, 'SET', '4轮+轮毂',         1);

-- 成品 (category=1)
INSERT INTO material (id, material_code, name, category, unit, spec, enable_serial) VALUES
(27, 'FIN-001', '遥控赛车',    1, 'PCS', '1:24 2.4GHz 红色',   1),
(28, 'FIN-002', '回力小车',    1, 'PCS', '1:32 蓝色 标准款',   1),
(29, 'FIN-003', '惯性模型车',  1, 'PCS', '1:20 合金车模 黄色', 1);

-- ============================================================
-- 4. BOM表 (bom)
-- ============================================================
CREATE TABLE bom (
  id bigint NOT NULL AUTO_INCREMENT,
  parent_material_id bigint NOT NULL,
  version varchar(20) NOT NULL,
  status tinyint DEFAULT '1',
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO bom (id, parent_material_id, version, status) VALUES
(1, 27, 'V1.0', 1),  -- 遥控赛车 BOM
(2, 21, 'V1.0', 1),  -- 组装底盘(遥控车) BOM
(3, 26, 'V1.0', 1),  -- 轮胎组件 BOM
(4, 28, 'V1.0', 1),  -- 回力小车 BOM
(5, 22, 'V1.0', 1),  -- 组装底盘(回力车) BOM
(6, 29, 'V1.0', 1);  -- 惯性模型车 BOM

-- ============================================================
-- 5. BOM明细表 (bom_detail)
-- ============================================================
CREATE TABLE bom_detail (
  id bigint NOT NULL AUTO_INCREMENT,
  bom_id bigint NOT NULL,
  child_material_id bigint NOT NULL,
  quantity decimal(10,2) NOT NULL,
  position varchar(50) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- BOM-1: 遥控赛车 = 车壳 + 底盘 + 主控板 + 轮胎组件 + 转向机构 + 遥控器 + 贴纸 + 包装
INSERT INTO bom_detail (id, bom_id, child_material_id, quantity, position) VALUES
(1,  1, 24, 1, '喷漆车壳'),
(2,  1, 21, 1, '组装底盘'),
(3,  1, 23, 1, '主控板'),
(4,  1, 26, 1, '轮胎组件'),
(5,  1, 25, 1, '转向机构'),
(6,  1, 15, 1, '遥控器'),
(7,  1, 10, 1, '贴纸'),
(8,  1, 12, 1, '包装盒');

-- BOM-2: 组装底盘(遥控车) = 马达 + 齿轮组 + 车轴 + 螺丝 + 润滑油 + 电池片 + 弹簧
INSERT INTO bom_detail (id, bom_id, child_material_id, quantity, position) VALUES
(9,  2, 2,  1,    '马达'),
(10, 2, 9,  1,    '齿轮组'),
(11, 2, 8,  2,    '车轴'),
(12, 2, 5,  0.1,  '螺丝'),
(13, 2, 14, 2,    '润滑油(ml)'),
(14, 2, 11, 4,    '电池片'),
(15, 2, 13, 2,    '弹簧');

-- BOM-3: 轮胎组件 = 4个轮胎
INSERT INTO bom_detail (id, bom_id, child_material_id, quantity, position) VALUES
(16, 3, 3, 4, '轮胎');

-- BOM-4: 回力小车 = 车壳 + 底盘 + 轮胎组件 + 贴纸 + 包装
INSERT INTO bom_detail (id, bom_id, child_material_id, quantity, position) VALUES
(17, 4, 20, 1, '注塑车壳(回力车)'),
(18, 4, 22, 1, '组装底盘(回力车)'),
(19, 4, 26, 1, '轮胎组件'),
(20, 4, 10, 1, '贴纸'),
(21, 4, 12, 1, '包装盒');

-- BOM-5: 组装底盘(回力车) = 发条 + 车轴 + 螺丝 + 润滑油
INSERT INTO bom_detail (id, bom_id, child_material_id, quantity, position) VALUES
(22, 5, 6,  1,    '回力发条'),
(23, 5, 8,  2,    '车轴'),
(24, 5, 5,  0.05, '螺丝'),
(25, 5, 14, 1,    '润滑油(ml)');

-- BOM-6: 惯性模型车 = ABS颗粒(注塑用料) + 惯性飞轮 + 车轴 + 齿轮组 + 轮胎组件 + 弹簧 + 贴纸 + 包装
INSERT INTO bom_detail (id, bom_id, child_material_id, quantity, position) VALUES
(26, 6, 1,  0.05, 'ABS颗粒 (注塑车壳)'),
(27, 6, 7,  1,    '惯性飞轮'),
(28, 6, 8,  2,    '车轴'),
(29, 6, 9,  1,    '齿轮组'),
(30, 6, 26, 1,    '轮胎组件'),
(31, 6, 13, 1,    '弹簧'),
(32, 6, 10, 1,    '贴纸'),
(33, 6, 12, 1,    '包装盒');

-- ============================================================
-- 6. 工序路线表 (routing)
-- ============================================================
CREATE TABLE routing (
  id bigint NOT NULL AUTO_INCREMENT,
  material_id bigint NOT NULL,
  name varchar(100) NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO routing (id, material_id, name) VALUES
(1, 27, '遥控赛车标准工艺'),
(2, 28, '回力小车标准工艺'),
(3, 29, '惯性模型车标准工艺'),
(4, 19, '注塑成型工艺'),
(5, 24, '喷漆工艺');

-- ============================================================
-- 7. 工序步骤表 (routing_step)
-- ============================================================
CREATE TABLE routing_step (
  id bigint NOT NULL AUTO_INCREMENT,
  routing_id bigint NOT NULL,
  step_seq int NOT NULL,
  step_name varchar(100) NOT NULL,
  work_center varchar(50) DEFAULT NULL,
  default_man_hours decimal(5,2) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 遥控赛车: 6道工序
INSERT INTO routing_step (id, routing_id, step_seq, step_name, work_center, default_man_hours) VALUES
(1,  1, 1, '注塑成型',      'WC-01', 30),
(2,  1, 2, '半成品组装',    'WC-02', 45),
(3,  1, 3, '电路板焊接',    'WC-03', 20),
(4,  1, 4, '总装装配',      'WC-04', 40),
(5,  1, 5, '功能测试',      'WC-05', 15),
(6,  1, 6, '包装入库',      'WC-06', 10);

-- 回力小车: 4道工序
INSERT INTO routing_step (id, routing_id, step_seq, step_name, work_center, default_man_hours) VALUES
(7,  2, 1, '注塑成型',      'WC-01', 20),
(8,  2, 2, '底盘组装',      'WC-02', 25),
(9,  2, 3, '总装装配',      'WC-04', 25),
(10, 2, 4, '包装入库',      'WC-06', 8);

-- 惯性模型车: 5道工序
INSERT INTO routing_step (id, routing_id, step_seq, step_name, work_center, default_man_hours) VALUES
(11, 3, 1, '注塑成型',      'WC-01', 25),
(12, 3, 2, '飞轮装配',      'WC-07', 20),
(13, 3, 3, '底盘组装',      'WC-02', 20),
(14, 3, 4, '总装测试',      'WC-05', 20),
(15, 3, 5, '包装入库',      'WC-06', 8);

-- 注塑成型工艺 (半成品)
INSERT INTO routing_step (id, routing_id, step_seq, step_name, work_center, default_man_hours) VALUES
(16, 4, 1, '原料烘干',      'WC-01', 5),
(17, 4, 2, '注塑成型',      'WC-01', 20),
(18, 4, 3, '去毛刺修边',    'WC-01', 10),
(19, 4, 4, '外观检查',      'WC-05', 5);

-- 喷漆工艺
INSERT INTO routing_step (id, routing_id, step_seq, step_name, work_center, default_man_hours) VALUES
(20, 5, 1, '表面打磨',      'WC-08', 10),
(21, 5, 2, '底漆喷涂',      'WC-08', 8),
(22, 5, 3, '色漆喷涂',      'WC-08', 10),
(23, 5, 4, '烘干固化',      'WC-08', 30),
(24, 5, 5, '品质检验',      'WC-05', 5);

-- ============================================================
-- 8. 销售订单表 (sales_order)
-- ============================================================
CREATE TABLE sales_order (
  id bigint NOT NULL AUTO_INCREMENT,
  order_no varchar(50) NOT NULL,
  customer_name varchar(100) NOT NULL,
  order_date datetime NOT NULL,
  delivery_date date NOT NULL,
  status tinyint DEFAULT '1',
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO sales_order (id, order_no, customer_name, order_date, delivery_date, status) VALUES
(1, 'SO20240701001', '玩具城批发有限公司',   '2024-07-01 09:00:00', '2024-07-20', 4), -- 已出货
(2, 'SO20240703001', '东方儿童玩具连锁',     '2024-07-03 10:30:00', '2024-07-25', 3), -- 生产中
(3, 'SO20240705001', '乐淘玩具商行',         '2024-07-05 14:00:00', '2024-07-30', 2), -- 已审核
(4, 'SO20240706001', '南方百货批发部',       '2024-07-06 08:30:00', '2024-08-01', 2), -- 已审核
(5, 'SO20240708001', '京东自营玩具',         '2024-07-08 11:00:00', '2024-08-05', 1), -- 待审核
(6, 'SO20240708002', '天猫旗舰店(玩具)',     '2024-07-08 15:30:00', '2024-08-10', 1), -- 待审核
(7, 'SO20240625001', '华联超市采购',         '2024-06-25 09:00:00', '2024-07-15', 5); -- 已取消

-- ============================================================
-- 9. 销售订单明细 (sales_order_item)
-- ============================================================
CREATE TABLE sales_order_item (
  id bigint NOT NULL AUTO_INCREMENT,
  order_id bigint NOT NULL,
  material_id bigint NOT NULL,
  quantity int NOT NULL,
  price decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO sales_order_item (id, order_id, material_id, quantity, price) VALUES
-- SO20240701001: 遥控车500 + 回力车1000 (已出货)
(1,  1, 27, 500,  35.00),
(2,  1, 28, 1000, 8.50),
-- SO20240703001: 遥控车300 + 惯性车200 (生产中)
(3,  2, 27, 300,  36.00),
(4,  2, 29, 200,  25.00),
-- SO20240705001: 回力车2000 (已审核)
(5,  3, 28, 2000, 8.00),
-- SO20240706001: 遥控车800 (已审核)
(6,  4, 27, 800,  34.50),
-- SO20240708001: 遥控车200 + 回力车500 + 惯性车150 (待审核)
(7,  5, 27, 200,  35.50),
(8,  5, 28, 500,  9.00),
(9,  5, 29, 150,  26.00),
-- SO20240708002: 回力车3000 (待审核)
(10, 6, 28, 3000, 7.80),
-- SO20240625001: (已取消)
(11, 7, 29, 100,  25.50);

-- ============================================================
-- 10. 生产工单表 (work_order)
-- ============================================================
CREATE TABLE work_order (
  id bigint NOT NULL AUTO_INCREMENT,
  wo_no varchar(50) NOT NULL,
  sales_order_id bigint DEFAULT NULL,
  material_id bigint NOT NULL,
  quantity int NOT NULL,
  completed_qty int DEFAULT '0',
  status tinyint DEFAULT '1',
  plan_start_time datetime DEFAULT NULL,
  plan_end_time datetime DEFAULT NULL,
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY idx_wo_no (wo_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO work_order (id, wo_no, sales_order_id, material_id, quantity, completed_qty, status, plan_start_time, plan_end_time) VALUES
-- 关联 SO20240701001 (已出货)
(1, 'WO20240702001', 1, 27, 500, 500, 5, '2024-07-02 08:00:00', '2024-07-10 18:00:00'),
(2, 'WO20240702002', 1, 28, 1000, 1000, 5, '2024-07-02 08:00:00', '2024-07-12 18:00:00'),
-- 关联 SO20240703001 (生产中)
(3, 'WO20240704001', 2, 27, 300, 180, 3, '2024-07-04 08:00:00', '2024-07-18 18:00:00'),
(4, 'WO20240704002', 2, 29, 200, 0,   2, '2024-07-04 08:00:00', '2024-07-16 18:00:00'),
-- 关联 SO20240706001 (已下达)
(5, 'WO20240707001', 4, 27, 800, 0,   2, '2024-07-10 08:00:00', '2024-07-28 18:00:00'),
-- 独立工单（补库存）
(6, 'WO20240708001', NULL, 28, 500, 0,  1, NULL, NULL),
(7, 'WO20240709001', NULL, 29, 300, 0,  1, NULL, NULL);

-- ============================================================
-- 11. 工单工序表 (work_order_step)
-- ============================================================
CREATE TABLE work_order_step (
  id bigint NOT NULL AUTO_INCREMENT,
  work_order_id bigint NOT NULL,
  step_seq int NOT NULL,
  step_name varchar(100) NOT NULL,
  work_center varchar(50) DEFAULT NULL,
  plan_hours decimal(5,2) DEFAULT NULL,
  status tinyint DEFAULT '1',
  start_time datetime DEFAULT NULL,
  end_time datetime DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- WO-1: 遥控赛车(已完工)
INSERT INTO work_order_step (id, work_order_id, step_seq, step_name, work_center, plan_hours, status, start_time, end_time) VALUES
(1,  1, 1, '注塑成型',   'WC-01', 30, 3, '2024-07-02 08:00:00', '2024-07-04 17:00:00'),
(2,  1, 2, '半成品组装', 'WC-02', 45, 3, '2024-07-04 08:00:00', '2024-07-07 17:00:00'),
(3,  1, 3, '电路板焊接', 'WC-03', 20, 3, '2024-07-05 08:00:00', '2024-07-06 17:00:00'),
(4,  1, 4, '总装装配',   'WC-04', 40, 3, '2024-07-08 08:00:00', '2024-07-09 17:00:00'),
(5,  1, 5, '功能测试',   'WC-05', 15, 3, '2024-07-10 08:00:00', '2024-07-10 12:00:00'),
(6,  1, 6, '包装入库',   'WC-06', 10, 3, '2024-07-10 13:00:00', '2024-07-10 17:00:00');

-- WO-2: 回力小车(已完工)
INSERT INTO work_order_step (id, work_order_id, step_seq, step_name, work_center, plan_hours, status, start_time, end_time) VALUES
(7,  2, 1, '注塑成型',   'WC-01', 20, 3, '2024-07-02 08:00:00', '2024-07-05 17:00:00'),
(8,  2, 2, '底盘组装',   'WC-02', 25, 3, '2024-07-06 08:00:00', '2024-07-09 17:00:00'),
(9,  2, 3, '总装装配',   'WC-04', 25, 3, '2024-07-10 08:00:00', '2024-07-11 17:00:00'),
(10, 2, 4, '包装入库',   'WC-06', 8,  3, '2024-07-12 08:00:00', '2024-07-12 15:00:00');

-- WO-3: 遥控赛车(生产中)
INSERT INTO work_order_step (id, work_order_id, step_seq, step_name, work_center, plan_hours, status, start_time, end_time) VALUES
(11, 3, 1, '注塑成型',   'WC-01', 30, 3, '2024-07-04 08:00:00', '2024-07-06 17:00:00'),
(12, 3, 2, '半成品组装', 'WC-02', 45, 3, '2024-07-07 08:00:00', '2024-07-10 17:00:00'),
(13, 3, 3, '电路板焊接', 'WC-03', 20, 3, '2024-07-08 08:00:00', '2024-07-09 17:00:00'),
(14, 3, 4, '总装装配',   'WC-04', 40, 2, '2024-07-11 08:00:00', NULL), -- 当前正在生产
(15, 3, 5, '功能测试',   'WC-05', 15, 1, NULL, NULL),
(16, 3, 6, '包装入库',   'WC-06', 10, 1, NULL, NULL);

-- WO-4: 惯性模型车(已下达)
INSERT INTO work_order_step (id, work_order_id, step_seq, step_name, work_center, plan_hours, status) VALUES
(17, 4, 1, '注塑成型',   'WC-01', 25, 1),
(18, 4, 2, '飞轮装配',   'WC-07', 20, 1),
(19, 4, 3, '底盘组装',   'WC-02', 20, 1),
(20, 4, 4, '总装测试',   'WC-05', 20, 1),
(21, 4, 5, '包装入库',   'WC-06', 8,  1);

-- WO-5: 遥控赛车(已下达)
INSERT INTO work_order_step (id, work_order_id, step_seq, step_name, work_center, plan_hours, status) VALUES
(22, 5, 1, '注塑成型',   'WC-01', 30, 1),
(23, 5, 2, '半成品组装', 'WC-02', 45, 1),
(24, 5, 3, '电路板焊接', 'WC-03', 20, 1),
(25, 5, 4, '总装装配',   'WC-04', 40, 1),
(26, 5, 5, '功能测试',   'WC-05', 15, 1),
(27, 5, 6, '包装入库',   'WC-06', 10, 1);

-- ============================================================
-- 12. 报工记录表 (work_report)
-- ============================================================
CREATE TABLE work_report (
  id bigint NOT NULL AUTO_INCREMENT,
  work_order_step_id bigint NOT NULL,
  user_id bigint NOT NULL,
  report_type tinyint NOT NULL,
  good_qty int DEFAULT '0',
  defect_qty int DEFAULT '0',
  report_time datetime DEFAULT CURRENT_TIMESTAMP,
  remark varchar(500) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- WO-1 各工序的开工+报工记录 (已完工的遥控车)
INSERT INTO work_report (id, work_order_step_id, user_id, report_type, good_qty, defect_qty, report_time, remark) VALUES
(1,  1, 6, 1, 0,   0,  '2024-07-02 08:05:00', '开工-注塑成型'),
(2,  1, 6, 2, 490, 10, '2024-07-04 16:50:00', '完工(缩水10pcs)'),
(3,  2, 7, 1, 0,   0,  '2024-07-04 08:10:00', '开工-半成品组装'),
(4,  2, 7, 2, 485, 5,  '2024-07-07 16:45:00', '完工(装配不良5pcs)'),
(5,  3, 8, 1, 0,   0,  '2024-07-05 08:02:00', '开工-电路板焊接'),
(6,  3, 8, 2, 498, 2,  '2024-07-06 16:55:00', '完工(虚焊2pcs)'),
(7,  4, 6, 1, 0,   0,  '2024-07-08 08:03:00', '开工-总装装配'),
(8,  4, 6, 2, 480, 5,  '2024-07-09 16:50:00', '完工(装配划伤5pcs)'),
(9,  5, 7, 1, 0,   0,  '2024-07-10 08:01:00', '开工-功能测试'),
(10, 5, 7, 2, 478, 2,  '2024-07-10 11:55:00', '完工(遥控距离不足2pcs)'),
(11, 6, 8, 1, 0,   0,  '2024-07-10 13:02:00', '开工-包装入库'),
(12, 6, 8, 2, 478, 0,  '2024-07-10 16:50:00', '完工');

-- WO-2 部分报工记录
INSERT INTO work_report (id, work_order_step_id, user_id, report_type, good_qty, defect_qty, report_time, remark) VALUES
(13, 7,  6, 1, 0,    0,  '2024-07-02 08:02:00', '开工-注塑成型'),
(14, 7,  6, 2, 980,  20, '2024-07-05 16:55:00', '完工(毛刺20pcs)'),
(15, 8,  7, 1, 0,    0,  '2024-07-06 08:05:00', '开工-底盘组装'),
(16, 8,  7, 2, 975,  5,  '2024-07-09 17:00:00', '完工(发条卡滞5pcs)'),
(17, 9,  8, 1, 0,    0,  '2024-07-10 08:10:00', '开工-总装装配'),
(18, 9,  8, 2, 970,  5,  '2024-07-11 16:45:00', '完工(贴纸歪斜5pcs)'),
(19, 10, 6, 1, 0,    0,  '2024-07-12 08:01:00', '开工-包装入库'),
(20, 10, 6, 2, 970,  0,  '2024-07-12 14:55:00', '完工');

-- WO-3 部分工序的报工记录 (当前进行中)
INSERT INTO work_report (id, work_order_step_id, user_id, report_type, good_qty, defect_qty, report_time, remark) VALUES
(21, 11, 6, 1, 0,   0,  '2024-07-04 08:03:00', '开工-注塑成型'),
(22, 11, 6, 2, 295, 5,  '2024-07-06 16:50:00', '完工'),
(23, 12, 7, 1, 0,   0,  '2024-07-07 08:05:00', '开工-半成品组装'),
(24, 12, 7, 2, 290, 5,  '2024-07-10 17:00:00', '完工'),
(25, 13, 8, 1, 0,   0,  '2024-07-08 08:02:00', '开工-电路板焊接'),
(26, 13, 8, 2, 298, 2,  '2024-07-09 16:45:00', '完工'),
(27, 14, 6, 1, 0,   0,  '2024-07-11 08:02:00', '开工-总装装配(进行中)');

-- ============================================================
-- 13. 不良记录表 (defect_record)
-- ============================================================
CREATE TABLE defect_record (
  id bigint NOT NULL AUTO_INCREMENT,
  work_report_id bigint NOT NULL,
  defect_code varchar(20) NOT NULL,
  quantity int NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO defect_record (id, work_report_id, defect_code, quantity) VALUES
(1,  2,  'D01', 10),  -- 缩水
(2,  4,  'D03', 5),   -- 装配不良
(3,  6,  'D05', 2),   -- 焊接虚焊
(4,  8,  'D04', 5),   -- 划伤
(5,  10, 'D06', 2),   -- 功能不符
(6,  14, 'D02', 20),  -- 毛刺
(7,  16, 'D03', 5),   -- 装配不良
(8,  18, 'D07', 5),   -- 外观缺陷
(9,  22, 'D01', 5),   -- 缩水
(10, 24, 'D08', 5),   -- 尺寸超差
(11, 26, 'D05', 2);   -- 焊接虚焊

-- ============================================================
-- 14. 库存表 (inventory) - 原材料+半成品+成品
-- ============================================================
CREATE TABLE inventory (
  id bigint NOT NULL AUTO_INCREMENT,
  material_id bigint NOT NULL,
  batch_no varchar(50) NOT NULL,
  warehouse_id bigint DEFAULT NULL,
  quantity decimal(10,2) NOT NULL DEFAULT '0.00',
  locked_qty decimal(10,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO inventory (id, material_id, batch_no, warehouse_id, quantity, locked_qty) VALUES
-- 原材料库存
(1,  1,  'B-20240701-001', 1, 500.00,  0),
(2,  1,  'B-20240705-002', 1, 300.00,  0),
(3,  2,  'B-20240620-001', 1, 800.00,  50.00),
(4,  3,  'B-20240701-001', 1, 2000.00, 100.00),
(5,  4,  'B-20240615-001', 1, 350.00,  30.00),
(6,  5,  'B-20240701-001', 1, 50.00,   0),
(7,  6,  'B-20240701-001', 1, 600.00,  0),
(8,  7,  'B-20240628-001', 1, 150.00,  0),
(9,  8,  'B-20240701-001', 1, 3000.00, 200.00),
(10, 9,  'B-20240625-001', 1, 400.00,  0),
(11, 10, 'B-20240705-001', 1, 1200.00, 0),
(12, 11, 'B-20240701-001', 1, 5000.00, 0),
(13, 12, 'B-20240708-001', 1, 2000.00, 0),
(14, 13, 'B-20240701-001', 1, 1000.00, 0),
(15, 14, 'B-20240701-001', 1, 10.00,   0),
(16, 15, 'B-20240620-001', 1, 200.00,  20.00),
(17, 16, 'B-20240701-001', 1, 5000.00, 0),
(18, 17, 'B-20240701-001', 1, 1000.00, 0),
(19, 18, 'B-20240615-001', 1, 200.00,  10.00),
-- 半成品库存 (注塑车壳、底盘等)
(20, 19, 'B-20240703-001', 2, 120.00,  0),
(21, 20, 'B-20240703-002', 2, 300.00,  0),
(22, 21, 'B-20240705-001', 2, 250.00,  50.00),
(23, 22, 'B-20240705-002', 2, 180.00,  30.00),
(24, 23, 'B-20240706-001', 2, 100.00,  0),
(25, 26, 'B-20240705-003', 2, 500.00,  0),
-- 成品库存
(26, 27, 'B-20240710-001', 3, 478.00,  0),
(27, 28, 'B-20240712-001', 3, 970.00,  0);

-- ============================================================
-- 15. 库存事务表 (inventory_transaction)
-- ============================================================
CREATE TABLE inventory_transaction (
  id bigint NOT NULL AUTO_INCREMENT,
  material_id bigint NOT NULL,
  batch_no varchar(50) NOT NULL,
  transaction_type tinyint NOT NULL,
  quantity decimal(10,2) NOT NULL,
  reference_no varchar(50) DEFAULT NULL,
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO inventory_transaction (id, material_id, batch_no, transaction_type, quantity, reference_no, create_time) VALUES
-- 采购入库
(1,  1,  'B-20240701-001', 1, 500.00,   'PO20240630-001', '2024-07-01 09:00:00'),
(2,  1,  'B-20240705-002', 1, 300.00,   'PO20240704-001', '2024-07-05 09:00:00'),
(3,  2,  'B-20240620-001', 1, 1000.00,  'PO20240618-001', '2024-06-20 09:00:00'),
(4,  3,  'B-20240701-001', 1, 2500.00,  'PO20240630-002', '2024-07-01 09:30:00'),
(5,  4,  'B-20240615-001', 1, 500.00,   'PO20240612-001', '2024-06-15 10:00:00'),
-- 生产发料 (扣减)
(6,  1,  'B-20240701-001', 2, -50.00,   'WO20240702001',  '2024-07-02 08:15:00'),
(7,  2,  'B-20240620-001', 2, -200.00,  'WO20240702001',  '2024-07-02 08:20:00'),
(8,  3,  'B-20240701-001', 2, -500.00,  'WO20240702001',  '2024-07-02 08:25:00'),
(9,  4,  'B-20240615-001', 2, -150.00,  'WO20240702001',  '2024-07-02 08:30:00'),
(10, 1,  'B-20240705-002', 2, -20.00,   'WO20240704001',  '2024-07-04 08:10:00'),
-- 完工入库
(11, 27, 'B-20240710-001', 3, 478.00,   'WO20240702001',  '2024-07-10 17:00:00'),
(12, 28, 'B-20240712-001', 3, 970.00,   'WO20240702002',  '2024-07-12 15:00:00'),
-- 销售出库
(13, 27, 'B-20240710-001', 4, -478.00,  'SO20240701001',  '2024-07-13 10:00:00'),
(14, 28, 'B-20240712-001', 4, -970.00,  'SO20240701001',  '2024-07-13 10:30:00');

-- ============================================================
-- 16. 质检记录表 (qc_inspection)
-- ============================================================
CREATE TABLE qc_inspection (
  id bigint NOT NULL AUTO_INCREMENT,
  inspection_type tinyint NOT NULL,
  source_id bigint NOT NULL,
  sample_qty int NOT NULL,
  defect_qty int NOT NULL,
  result tinyint NOT NULL,
  inspector_id bigint NOT NULL,
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO qc_inspection (id, inspection_type, source_id, sample_qty, defect_qty, result, inspector_id, create_time) VALUES
-- IQC 来料检验
(1,  1, 1,  20, 0, 1, 9,  '2024-07-01 10:00:00'),  -- ABS塑料颗粒 合格
(2,  1, 3,  20, 1, 1, 9,  '2024-07-01 10:30:00'),  -- 橡胶轮胎 合格(让步)
(3,  1, 5,  50, 0, 1, 10, '2024-06-15 11:00:00'),  -- 电路板 合格
-- IPQC 过程检验
(4,  2, 1,  10, 1, 1, 9,  '2024-07-03 14:00:00'),  -- 注塑首检(WO-1) 合格
(5,  2, 1,  10, 0, 1, 10, '2024-07-06 10:00:00'),  -- 装配巡检(WO-1) 合格
(6,  2, 2,  15, 2, 2, 9,  '2024-07-08 15:00:00'),  -- 回力车抽检(WO-2) 不合格
(7,  2, 3,  10, 0, 1, 10, '2024-07-09 14:00:00'),  -- 电路板焊接后巡检 合格
-- OQC 出货检验
(8,  3, 1,  20, 0, 1, 9,  '2024-07-12 16:00:00'),  -- 出货前抽检(遥控车) 合格
(9,  3, 2,  30, 1, 1, 10, '2024-07-12 16:30:00');  -- 出货前抽检(回力车) 合格(让步)

-- ============================================================
-- 17. 异常呼叫表 (andon_call)
-- ============================================================
CREATE TABLE andon_call (
  id bigint NOT NULL AUTO_INCREMENT,
  work_center varchar(50) NOT NULL,
  call_type varchar(20) NOT NULL,
  description varchar(255) DEFAULT NULL,
  status tinyint DEFAULT '1',
  caller_id bigint NOT NULL,
  handler_id bigint DEFAULT NULL,
  create_time datetime DEFAULT CURRENT_TIMESTAMP,
  resolve_time datetime DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO andon_call (id, work_center, call_type, description, status, caller_id, handler_id, create_time, resolve_time) VALUES
(1, 'WC-01', '设备故障', '注塑机A-1# 加热圈温度异常，无法正常升温到210℃',       3, 6,  12, '2024-07-03 10:30:00', '2024-07-03 11:45:00'),
(2, 'WC-02', '缺料',     '流水线2号线缺少M2螺丝，已暂停生产',                      3, 7,  4,  '2024-07-06 14:00:00', '2024-07-06 14:30:00'),
(3, 'WC-04', '设备故障', '总装线自动螺丝机卡料，螺丝变形',                          3, 6,  13, '2024-07-09 09:15:00', '2024-07-09 10:00:00'),
(4, 'WC-03', '质量问题', '焊接站发现电路板来料有锈蚀，需要IQC复检',                  3, 8,  9,  '2024-07-09 14:30:00', '2024-07-09 15:15:00'),
(5, 'WC-06', '缺料',     '包装线包装彩盒库存不足，剩余约100个',                     2, 6,  4,  '2024-07-12 10:00:00', NULL),
(6, 'WC-05', '设备故障', '测试架3号位显示屏无背光，无法读取测试数据',                 1, 7,  NULL, '2024-07-12 15:30:00', NULL),
(7, 'WC-01', '其他',     '注塑车间通风系统异常，室内温度过高影响操作',                1, 8,  NULL, '2024-07-12 16:00:00', NULL);

-- ============================================================
-- 完成
-- ============================================================
SELECT 'Database initialization complete!' AS message;
SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema = 'toy_factory';
