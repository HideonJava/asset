# API 设计

统一响应：`Result<T> { code, message, data }`；分页：`PageResult<T> { records, total, current, size }`。  
鉴权：`Authorization: Bearer <JWT>`。前缀：`/api/v1`。

## 认证与系统

| Method | Path | 说明 |
|--------|------|------|
| POST | /auth/login | 登录 |
| GET | /auth/info | 当前用户+菜单 |
| POST | /auth/logout | 登出 |
| CRUD | /system/users, /roles, /menus, /depts, /dicts | 系统管理 |

## 1. 资产档案 `/assets`

| Method | Path | 说明 |
|--------|------|------|
| GET | /assets | 分页查询 |
| GET | /assets/{id} | 详情 |
| POST | /assets | 新建 |
| PUT | /assets/{id} | 编辑 |
| DELETE | /assets/{id} | 删除 |
| DELETE | /assets/batch | 批量删除 |
| POST | /assets/{id}/image | 上传图片 |
| PUT | /assets/{id}/status | 变更状态 |
| GET | /assets/categories | 类别树 |
| POST/PUT/DELETE | /assets/categories | 类别维护 |

## 2. 编码绑定 `/asset-codes`

| Method | Path | 说明 |
|--------|------|------|
| POST | /asset-codes/bind | 绑定条码/RFID |
| POST | /asset-codes/batch | 创建批量编码 |
| GET | /asset-codes/batch | 批量任务列表 |
| POST | /asset-codes/batch/{id}/print | 生成打印数据 |
| POST | /asset-codes/quick-register | 扫码快速登记 |

## 3. 位置 `/locations`

| Method | Path | 说明 |
|--------|------|------|
| GET | /locations/tree | 位置树 |
| CRUD | /locations | 增删改查 |

## 4. 调拨 `/transfers`

| Method | Path | 说明 |
|--------|------|------|
| GET/POST | /transfers | 列表/创建 |
| GET/PUT | /transfers/{id} | 详情/编辑 |
| POST | /transfers/{id}/submit | 提交审批 |
| POST | /transfers/{id}/approve | 审批通过 |
| POST | /transfers/{id}/reject | 驳回 |
| POST | /transfers/{id}/execute | 执行调拨 |

## 5. 状态 `/asset-status`

| Method | Path | 说明 |
|--------|------|------|
| PUT | /asset-status/{assetId} | 维护状态 |
| GET | /asset-status/{assetId}/logs | 状态流水 |

## 6. 折旧 `/depreciations`

| Method | Path | 说明 |
|--------|------|------|
| POST | /depreciations/run | 按期间批量计提 |
| GET | /depreciations | 折旧记录分页 |
| GET | /depreciations/assets/{assetId} | 单资产折旧明细 |

## 7. 盘点 `/inventories`

| Method | Path | 说明 |
|--------|------|------|
| CRUD | /inventories | 盘点任务 |
| POST | /inventories/{id}/start | 开始盘点 |
| POST | /inventories/{id}/scan | 手持扫码录入 |
| GET | /inventories/{id}/diff | 差异分析 |
| POST | /inventories/{id}/complete | 完成并处理盈亏 |

## 8. 报修/报废 `/repairs` `/scraps`

标准单据：创建、提交、审批、驳回、执行/完工、关闭；列表与详情。

## 9. 台账 `/ledger`

| Method | Path | 说明 |
|--------|------|------|
| GET | /ledger/assets | 多维查询 |
| GET | /ledger/value-stats | 价值统计 |
| GET | /ledger/usage-analysis | 使用情况分析 |
| GET | /dashboard/summary | 工作台汇总 |
