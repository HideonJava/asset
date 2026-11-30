# 固定资产管理系统

企事业单位固定资产全生命周期管理：建档、编码绑定、位置、调拨、状态、折旧、盘点、报修/报废、台账分析。

## 技术栈

| 端 | 技术 |
|----|------|
| 后端 | Java 8 · Spring Boot 2.7 · MyBatis-Plus · H2/MySQL · JWT · Security · Knife4j |
| 前端 | Vue3 · TypeScript · Vite · Element Plus · Pinia · ECharts |

## 模块与 Skills

| 模块 | Skills | 功能 |
|------|--------|------|
| 系统管理 | `system` | 登录鉴权、用户/角色/菜单、RBAC |
| 工作台 | `dashboard` | 资产概览、状态分布、价值趋势 |
| 资产档案 | `asset-profile` | 编号、类别、品牌型号、图片、购置日期 |
| RFID/条码 | `asset-code` | 批量编码、快速登记、标签打印数据 |
| 资产位置 | `asset-location` | 楼栋 / 楼层 / 房间 / 区域 |
| 资产调拨 | `asset-transfer` | 跨区域/人员调拨审批流转 |
| 资产状态 | `asset-status` | 在用、闲置、维修、报废 |
| 资产折旧 | `asset-depreciation` | 直线法计提、净值计算 |
| 资产盘点 | `asset-inventory` | 手持扫码、盘盈盘亏、差异分析 |
| 报修/报废 | `asset-workflow` | 工单创建、审批、执行、留存 |
| 资产台账 | `asset-ledger` | 多维查询、价值统计、使用分析 |

设计文档：`docs/` · 开发规范：`skills/SKILL.md` · 提交规范：`rules/git-commit-push.mdc`

## 快速启动

### 后端

```bash
cd backend
mvn spring-boot:run
```

- API：http://localhost:8080  
- Knife4j：http://localhost:8080/doc.html  
- 账号：`admin` / `admin123`

### 前端

```bash
cd frontend
npm install
npm run dev
```

- 页面：http://localhost:5173  
- 开发代理：`/api` → `http://localhost:8080`
