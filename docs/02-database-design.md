# 数据库设计

约定：审计字段 `create_by/create_time/update_by/update_time`；逻辑删除 `deleted`；表前缀 `sys_` / `biz_`；命名 snake_case。

## 1. 系统表

### sys_user
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT PK | |
| username | VARCHAR(64) UK | 登录名 |
| password | VARCHAR(128) | BCrypt |
| real_name | VARCHAR(64) | |
| phone | VARCHAR(32) | |
| email | VARCHAR(128) | |
| dept_id | BIGINT | 部门 |
| status | TINYINT | 1启用 0停用 |
| +审计+deleted | | |

### sys_role / sys_user_role / sys_menu / sys_role_menu / sys_dept / sys_dict_type / sys_dict_data
标准 RBAC + 部门树 + 字典。

## 2. 业务表

### biz_asset_category（资产类别）
id, parent_id, category_code, category_name, depreciation_method(straight_line), useful_life_months, residual_rate, sort, status, 审计

### biz_location（位置：楼栋/楼层/房间/区域）
id, parent_id, location_code, location_name, location_type(building/floor/room/area), sort, status, 审计

### biz_asset（资产档案）
| 字段 | 说明 |
|------|------|
| asset_code | 资产编号 UK |
| asset_name | 名称 |
| category_id | 类别 |
| brand, model | 品牌型号 |
| image_url | 图片 |
| purchase_date | 购置日期 |
| purchase_price | 原值 |
| supplier | 供应商 |
| sn_code | 序列号 |
| barcode, rfid_code | 条码/RFID UK |
| location_id | 当前位置 |
| user_id / dept_id | 使用人/使用部门 |
| status | in_use/idle/repairing/scrapped/transferring |
| depreciation_method | 折旧方法 |
| useful_life_months, residual_rate | |
| accumulated_depreciation, net_value | |
| start_use_date | 开始使用日期 |
| remark | |
| version | 乐观锁 |

### biz_asset_code_batch（批量编码任务）
id, batch_no, prefix, start_no, quantity, code_type(barcode/qrcode/rfid), status, print_template, 审计

### biz_asset_transfer / biz_asset_transfer_item
调拨主从表：transfer_no, from/to location/user/dept, reason, status(draft/pending/approved/rejected/executing/done), approve_by/time, execute_time

### biz_asset_status_log
资产状态变更流水：asset_id, from_status, to_status, biz_type, biz_id, remark

### biz_asset_depreciation
折旧记录：asset_id, period(yyyy-MM), method, original_value, depreciation_amount, accumulated, net_value, status

### biz_asset_inventory / biz_asset_inventory_item
盘点任务与明细：inventory_no, scope(location/category), status；明细：asset_id, book_location, actual_location, result(normal/profit/loss/missing), scan_time

### biz_asset_repair
报修工单：repair_no, asset_id, fault_desc, status(draft/pending/approved/rejected/processing/done/closed), reporter, assignee, cost, result_desc

### biz_asset_scrap
报废单：scrap_no, asset_id, reason, residual_value, status(流转同报修), approve/execute 信息

## 3. 索引要点

- biz_asset(asset_code), (barcode), (rfid_code), (category_id), (location_id), (status)
- 单据号 UK；盘点/调拨明细 (master_id, asset_id)
