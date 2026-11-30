---
name: asset
---

## 强制开发流程

收到需求后**必须**按顺序执行：

```
1. 业务分析
2. 数据库设计
3. API 设计
4. 后端代码
5. 前端代码
6. 初始数据
7. Swagger 接口
```

每步完成后再进入下一步。禁止跳过设计直接写代码。

---

## 技术栈（强制）

### 后端

Java 8 · Spring Boot 2.x · MyBatis-Plus · H2（开发）· MySQL（生产）· Maven · JWT · Spring Security · Lombok · Swagger2 · Knife4j · Hutool · Spring Validation · Spring AOP · WebSocket（消息预留）

### 前端

Vue3 · TypeScript · Vite · Element Plus · Pinia · Vue Router · Axios · ECharts · SCSS · Dayjs · UnoCSS（可选）

**禁止**：Vue2 · 纯 JavaScript · Options API（默认 Composition API + setup 语法糖）

完整技术栈与版本约束见 [reference.md](reference.md#技术栈)。

---

## 代码生成规范（强制）

生成代码时**必须**：

- 一次生成完整代码，保证可运行
- import、依赖、结构规范完整
- 输出完整文件并标注文件路径
- 代码可直接复制运行

**禁止**：TODO · 伪代码 · 「自行实现」· any 泛滥

### 前端页面生成清单

生成页面时**必须同时生成**：

1. API（`src/api/`）
2. TS 类型（`src/types/`）
3. Vue 页面（`src/views/`）
4. 弹窗组件
5. 表格
6. 表单校验（Element Plus Form + rules + TS interface）
7. Pinia 状态（如需要）
8. 路由

### 页面 CRUD 规范

每个列表页必须包含：搜索区域 · 表格（loading/分页/排序/列配置）· 分页 · 新增 · 编辑 · 删除 · 批量操作

---

## 项目结构

```
com.company.asset/          # 后端：common/ + modules/
src/                      # 前端：api/ views/ stores/ router/ ...
```

---

## 核心约束速查

| 领域 | 强制要求 |
|------|----------|
| 数据库 | 审计字段 + 逻辑删除 + snake_case + sys_/biz_ 前缀 |
| 接口 | 统一 `Result<T>` + `ResultCode` 错误码 |
| 安全 | JWT + BCrypt + RBAC + SQL 注入防护 + XSS 过滤 |
| 库存 | 并发扣减 · 超卖防护 · 事务一致性 · 乐观锁/分布式锁预留 |
| 前端请求 | `request.ts` 统一封装：Token 自动携带 · 401 跳转 · 统一错误提示 |
| 路由 | 后端菜单 → 前端动态注册 → 权限过滤 → 按钮级权限 |
| Dashboard | ECharts：今日销售额 · 库存总量 · 出入库趋势 · 热销 · 库存预警 · 采购趋势 |

---

## 系统模块

| 模块 | Skills 编码 | 功能要点 |
|------|-------------|----------|
| 系统管理 | `system` | 登录鉴权、用户/角色/菜单/部门/字典、RBAC |
| 工作台 | `dashboard` | 资产总量、状态分布、价值趋势、待办单据 |
| 资产档案 | `asset-profile` | 编号、类别、品牌型号、图片、购置日期等建档 CRUD |
| RFID/条码绑定 | `asset-code` | 批量编码、快速登记、二维码/标签/RFID 打印数据 |
| 资产位置 | `asset-location` | 楼栋、楼层、房间、区域树形维护 |
| 资产调拨 | `asset-transfer` | 跨区域/人员调拨单据：提交→审批→执行 |
| 资产状态 | `asset-status` | 在用/闲置/维修/报废全生命周期与流水 |
| 资产折旧 | `asset-depreciation` | 直线法等、按月计提、累计折旧与净值 |
| 资产盘点 | `asset-inventory` | 手持扫码盘点、盘盈盘亏、差异分析 |
| 报修/报废 | `asset-workflow` | 工单创建、审批、执行、记录留存 |
| 资产台账 | `asset-ledger` | 多维查询、价值统计、使用情况分析 |

功能详细说明见 [docs/01-business-analysis.md](../docs/01-business-analysis.md)。  
库表见 [docs/02-database-design.md](../docs/02-database-design.md)。  
接口见 [docs/03-api-design.md](../docs/03-api-design.md)。

## 代码质量

始终遵守 SOLID · DRY · KISS。代码必须像真正大型 ERP/WMS 项目。

---

## 输出格式

生成代码时使用以下格式标注路径：

```text
src/views/product/index.vue
src/api/product.ts
src/stores/product.ts
```

---

## 附加资源

