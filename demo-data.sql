-- Clear existing non-admin data if necessary, or just insert new ones
INSERT IGNORE INTO material (material_code, name, category, unit, spec, enable_serial) VALUES 
('RAW-CHASSIS-01', '碳纤维底盘', 1, '件', '标准版', 0),
('RAW-MOTOR-01', '高扭矩电机', 1, '个', '12V 500W', 0),
('RAW-WHEEL-01', '防滑橡胶轮胎', 1, '条', '4寸', 0),
('RAW-BATTERY-01', '聚合物锂电池', 1, '块', '5000mAh', 1),
('PRD-CAR-01', '越野先锋-遥控玩具车', 3, '辆', '旗舰版', 1);

INSERT IGNORE INTO bom (parent_material_id, version, status) VALUES 
((SELECT id FROM material WHERE material_code = 'PRD-CAR-01'), 'V1.0', 1);

INSERT IGNORE INTO bom_detail (bom_id, child_material_id, quantity, position) VALUES 
((SELECT id FROM bom WHERE version = 'V1.0' LIMIT 1), (SELECT id FROM material WHERE material_code = 'RAW-CHASSIS-01'), 1, '底盘'),
((SELECT id FROM bom WHERE version = 'V1.0' LIMIT 1), (SELECT id FROM material WHERE material_code = 'RAW-MOTOR-01'), 2, '后驱'),
((SELECT id FROM bom WHERE version = 'V1.0' LIMIT 1), (SELECT id FROM material WHERE material_code = 'RAW-WHEEL-01'), 4, '轮轴'),
((SELECT id FROM bom WHERE version = 'V1.0' LIMIT 1), (SELECT id FROM material WHERE material_code = 'RAW-BATTERY-01'), 1, '电池仓');

INSERT IGNORE INTO sales_order (order_no, customer_name, order_date, delivery_date, status) VALUES 
('SO-20260708-01', '天猫海外旗舰店', CURRENT_TIMESTAMP, '2026-08-15', 1),
('SO-20260708-02', '京东自营仓库', CURRENT_TIMESTAMP, '2026-09-01', 0);

INSERT IGNORE INTO sales_order_item (order_id, material_id, quantity, price) VALUES 
((SELECT id FROM sales_order WHERE order_no = 'SO-20260708-01'), (SELECT id FROM material WHERE material_code = 'PRD-CAR-01'), 500, 199.99),
((SELECT id FROM sales_order WHERE order_no = 'SO-20260708-02'), (SELECT id FROM material WHERE material_code = 'PRD-CAR-01'), 1000, 189.99);

INSERT IGNORE INTO work_order (wo_no, sales_order_id, material_id, quantity, status) VALUES 
('WO-20260708-001', (SELECT id FROM sales_order WHERE order_no = 'SO-20260708-01'), (SELECT id FROM material WHERE material_code = 'PRD-CAR-01'), 200, 1),
('WO-20260708-002', (SELECT id FROM sales_order WHERE order_no = 'SO-20260708-01'), (SELECT id FROM material WHERE material_code = 'PRD-CAR-01'), 300, 0);
