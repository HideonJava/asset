-- 部门
INSERT INTO sys_dept (id, parent_id, dept_name, dept_code, sort, leader, phone, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 0, '总公司', 'ROOT', 1, '张总', '13800000001', 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(2, 1, '信息技术部', 'IT', 1, '李经理', '13800000002', 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(3, 1, '行政部', 'ADMIN', 2, '王经理', '13800000003', 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(4, 1, '财务部', 'FIN', 3, '赵经理', '13800000004', 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0);

-- 角色
INSERT INTO sys_role (id, role_code, role_name, sort, status, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'admin', '系统管理员', 1, 1, '全部权限', 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(2, 'asset_admin', '资产管理员', 2, 1, '资产管理', 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(3, 'dept_asset', '部门资产员', 3, 1, '本部门资产', 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(4, 'approver', '审批人', 4, 1, '单据审批', 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(5, 'repairer', '维修人员', 5, 1, '报修执行', 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(6, 'auditor', '只读审计', 6, 1, '台账查询', 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0);

-- 用户 admin/admin123
INSERT INTO sys_user (id, username, password, real_name, phone, email, dept_id, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', '13800000000', 'admin@company.com', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(2, 'asset01', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '资产管理员', '13800000010', 'asset01@company.com', 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(3, 'dept01', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '部门资产员', '13800000011', 'dept01@company.com', 3, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(4, 'approver01', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '审批人', '13800000012', 'approver@company.com', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0);

INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 4);

-- 菜单
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort, visible, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 0, '工作台', 'M', '/dashboard', 'dashboard/index', 'dashboard:view', 'dashboard', 1, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(2, 0, '资产管理', 'M', '/asset', 'Layout', NULL, 'asset', 2, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(3, 2, '资产档案', 'C', 'profile', 'asset/profile/index', 'asset:list', 'list', 1, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(4, 2, '编码绑定', 'C', 'code', 'asset/code/index', 'asset:code', 'qrcode', 2, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(5, 2, '资产位置', 'C', 'location', 'asset/location/index', 'asset:location', 'location', 3, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(6, 2, '资产调拨', 'C', 'transfer', 'asset/transfer/index', 'asset:transfer', 'transfer', 4, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(7, 2, '资产状态', 'C', 'status', 'asset/status/index', 'asset:status', 'status', 5, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(8, 2, '资产折旧', 'C', 'depreciation', 'asset/depreciation/index', 'asset:depreciation', 'money', 6, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(9, 2, '资产盘点', 'C', 'inventory', 'asset/inventory/index', 'asset:inventory', 'inventory', 7, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(10, 2, '报修管理', 'C', 'repair', 'asset/repair/index', 'asset:repair', 'repair', 8, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(11, 2, '报废管理', 'C', 'scrap', 'asset/scrap/index', 'asset:scrap', 'scrap', 9, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(12, 2, '资产台账', 'C', 'ledger', 'asset/ledger/index', 'asset:ledger', 'ledger', 10, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(13, 0, '系统管理', 'M', '/system', 'Layout', NULL, 'system', 9, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(14, 13, '用户管理', 'C', 'users', 'system/users', 'system:user', 'User', 1, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(15, 13, '角色管理', 'C', 'roles', 'system/roles', 'system:role', 'UserFilled', 2, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(16, 13, '菜单管理', 'C', 'menus', 'system/menus', 'system:menu', 'Menu', 3, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(17, 13, '部门管理', 'C', 'depts', 'system/depts', 'system:dept', 'OfficeBuilding', 4, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(18, 13, '字典管理', 'C', 'dicts', 'system/dicts', 'system:dict', 'Collection', 5, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(19, 3, '新增资产', 'F', NULL, NULL, 'asset:add', NULL, 1, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(20, 3, '编辑资产', 'F', NULL, NULL, 'asset:edit', NULL, 2, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(21, 3, '删除资产', 'F', NULL, NULL, 'asset:delete', NULL, 3, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6), (2, 7), (2, 8), (2, 9), (2, 10), (2, 11), (2, 12),
(2, 19), (2, 20), (2, 21),
(3, 1), (3, 2), (3, 3), (3, 4), (3, 6), (3, 9), (3, 10),
(4, 1), (4, 6), (4, 10), (4, 11),
(5, 1), (5, 10),
(6, 1), (6, 12);

-- 字典
INSERT INTO sys_dict_type (id, dict_type, dict_name, status, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'asset_status', '资产状态', 1, NULL, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(2, 'location_type', '位置类型', 1, NULL, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0);

INSERT INTO sys_dict_data (dict_type, dict_label, dict_value, sort, status, create_by, create_time, update_by, update_time, deleted) VALUES
('asset_status', '在用', 'in_use', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
('asset_status', '闲置', 'idle', 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
('asset_status', '维修中', 'repairing', 3, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
('asset_status', '报废', 'scrapped', 4, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
('asset_status', '调拨中', 'transferring', 5, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
('location_type', '楼栋', 'building', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
('location_type', '楼层', 'floor', 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
('location_type', '房间', 'room', 3, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
('location_type', '区域', 'area', 4, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0);

-- 资产类别
INSERT INTO biz_asset_category (id, parent_id, category_code, category_name, depreciation_method, useful_life_months, residual_rate, sort, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 0, 'IT', '信息技术设备', 'straight_line', 60, 0.0500, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(2, 1, 'IT-PC', '台式计算机', 'straight_line', 36, 0.0500, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(3, 1, 'IT-NB', '笔记本电脑', 'straight_line', 36, 0.0500, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(4, 1, 'IT-PRT', '打印机', 'straight_line', 60, 0.0500, 3, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(5, 0, 'OFFICE', '办公家具', 'straight_line', 120, 0.0500, 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(6, 5, 'OFF-DESK', '办公桌椅', 'straight_line', 120, 0.0500, 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0);

-- 位置
INSERT INTO biz_location (id, parent_id, location_code, location_name, location_type, sort, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 0, 'B1', '一号楼', 'building', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(2, 1, 'B1-F1', '一号楼1层', 'floor', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(3, 1, 'B1-F2', '一号楼2层', 'floor', 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(4, 2, 'B1-F1-101', '101会议室', 'room', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(5, 2, 'B1-F1-102', '102办公区', 'room', 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(6, 3, 'B1-F2-201', '201机房', 'room', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(7, 5, 'B1-F1-102-A', 'A区工位', 'area', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(8, 0, 'B2', '二号楼', 'building', 2, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(9, 8, 'B2-F1', '二号楼1层', 'floor', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0),
(10, 9, 'B2-F1-301', '301仓储室', 'room', 1, 1, 'system', CURRENT_TIMESTAMP, 'system', CURRENT_TIMESTAMP, 0);

-- 资产
INSERT INTO biz_asset (id, asset_code, asset_name, category_id, brand, model, image_url, purchase_date, purchase_price, supplier, sn_code, barcode, rfid_code, location_id, user_id, dept_id, status, depreciation_method, useful_life_months, residual_rate, accumulated_depreciation, net_value, start_use_date, remark, version, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'AST20240001', 'ThinkPad X1 Carbon', 3, 'Lenovo', 'X1 Carbon Gen11', 'https://img.example.com/x1.jpg', '2024-01-15', 12000.00, '联想经销商', 'SN-X1-001', 'BC000001', 'RF000001', 7, 2, 2, 'in_use', 'straight_line', 36, 0.0500, 950.00, 11050.00, '2024-01-20', '研发用笔记本', 0, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(2, 'AST20240002', 'Dell OptiPlex 7090', 2, 'Dell', '7090', 'https://img.example.com/dell.jpg', '2024-02-01', 5800.00, '戴尔中国', 'SN-DL-002', 'BC000002', 'RF000002', 5, 3, 3, 'in_use', 'straight_line', 36, 0.0500, 458.33, 5341.67, '2024-02-05', NULL, 0, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(3, 'AST20240003', 'HP LaserJet Pro', 4, 'HP', 'M404dn', NULL, '2023-06-10', 3200.00, '惠普代理', 'SN-HP-003', 'BC000003', NULL, 4, NULL, 3, 'repairing', 'straight_line', 60, 0.0500, 1520.00, 1680.00, '2023-06-15', '会议室打印机', 0, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(4, 'AST20240004', '办公桌组合', 6, '欧林', 'OL-Desk-A', NULL, '2022-03-01', 2500.00, '办公家具城', 'SN-DS-004', 'BC000004', NULL, 7, 2, 2, 'in_use', 'straight_line', 120, 0.0500, 950.00, 1550.00, '2022-03-01', NULL, 0, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(5, 'AST20240005', 'MacBook Pro 14', 3, 'Apple', 'M3 Pro', 'https://img.example.com/mbp.jpg', '2024-05-20', 18999.00, '苹果授权店', 'SN-MB-005', 'BC000005', 'RF000005', 6, 1, 2, 'in_use', 'straight_line', 36, 0.0500, 0.00, 18999.00, '2024-05-25', '服务器运维', 0, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(6, 'AST20240006', '备用台式机', 2, 'Lenovo', 'M920t', NULL, '2021-08-01', 4500.00, '联想经销商', 'SN-LN-006', 'BC000006', NULL, 10, NULL, 2, 'idle', 'straight_line', 36, 0.0500, 4275.00, 225.00, '2021-08-10', '已接近残值', 0, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);

INSERT INTO biz_asset_status_log (asset_id, from_status, to_status, biz_type, biz_id, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, NULL, 'in_use', 'create', 1, '初始建档', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(2, NULL, 'in_use', 'create', 2, '初始建档', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(3, NULL, 'idle', 'create', 3, '初始建档', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(4, NULL, 'in_use', 'create', 4, '初始建档', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(5, NULL, 'in_use', 'create', 5, '初始建档', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(6, NULL, 'idle', 'create', 6, '初始建档', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);

INSERT INTO biz_asset_depreciation (asset_id, period, method, original_value, depreciation_amount, accumulated, net_value, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, '2024-02', 'straight_line', 12000.00, 316.67, 316.67, 11683.33, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(1, '2024-03', 'straight_line', 12000.00, 316.67, 633.34, 11366.66, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(2, '2024-03', 'straight_line', 5800.00, 152.78, 152.78, 5647.22, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);

INSERT INTO biz_asset_code_batch (batch_no, prefix, start_no, quantity, code_type, status, print_template, create_by, create_time, update_by, update_time, deleted) VALUES
('BC20240001', 'AST', 100, 20, 'barcode', 'created', 'default', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);

INSERT INTO biz_asset_transfer (id, transfer_no, from_location_id, to_location_id, from_user_id, to_user_id, from_dept_id, to_dept_id, reason, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'TF20240001', 7, 5, 2, 3, 2, 3, '岗位调整调拨', 'pending', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(2, 'TF20240002', 5, 10, 3, NULL, 3, 2, '闲置设备入库仓储', 'draft', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);

INSERT INTO biz_asset_transfer_item (transfer_id, asset_id, remark) VALUES
(1, 1, '笔记本随人调拨'),
(2, 3, '打印机暂存仓储室');

INSERT INTO biz_asset_inventory (id, inventory_no, title, scope_type, scope_id, status, remark, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'IV20240001', '一号楼1层年度盘点', 'location', 2, 'processing', '年度例行盘点', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(2, 'IV20240002', '信息技术设备专项盘点', 'category', 1, 'draft', 'IT 类资产核对', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);

INSERT INTO biz_asset_repair (id, repair_no, asset_id, fault_desc, status, reporter_id, assignee_id, cost, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'RP20240001', 3, '无法开机，疑似电源故障', 'pending', 3, NULL, 0, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(2, 'RP20240002', 2, '主机风扇异响，需更换', 'processing', 3, 1, 180.00, 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);

INSERT INTO biz_asset_scrap (id, scrap_no, asset_id, reason, residual_value, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, 'SC20240001', 6, '设备老化，维修成本过高', 200.00, 'pending', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);

-- 补充折旧期间，供工作台价值趋势展示
INSERT INTO biz_asset_depreciation (asset_id, period, method, original_value, depreciation_amount, accumulated, net_value, status, create_by, create_time, update_by, update_time, deleted) VALUES
(1, '2024-04', 'straight_line', 12000.00, 316.67, 950.01, 11049.99, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(1, '2024-05', 'straight_line', 12000.00, 316.67, 1266.68, 10733.32, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(2, '2024-04', 'straight_line', 5800.00, 152.78, 305.56, 5494.44, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(2, '2024-05', 'straight_line', 5800.00, 152.78, 458.34, 5341.66, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(3, '2024-04', 'straight_line', 3200.00, 50.67, 1570.67, 1629.33, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0),
(5, '2024-06', 'straight_line', 18999.00, 527.75, 527.75, 18471.25, 'done', 'admin', CURRENT_TIMESTAMP, 'admin', CURRENT_TIMESTAMP, 0);
