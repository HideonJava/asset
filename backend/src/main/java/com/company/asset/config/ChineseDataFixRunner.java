package com.company.asset.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 用 Java 源码中的 Unicode 字符串回写中文基础数据，避免 Windows 下 SQL 脚本编码导致乱码。
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class ChineseDataFixRunner implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        fixDepts();
        fixRoles();
        fixUsers();
        fixMenus();
        fixDicts();
        fixCategories();
        fixLocations();
        fixAssets();
        fixBizDocs();
        log.info("中文基础数据已按 UTF-8 校正完成");
    }

    private void fixDepts() {
        update("UPDATE sys_dept SET dept_name=?, leader=? WHERE id=?", "总公司", "张总", 1L);
        update("UPDATE sys_dept SET dept_name=?, leader=? WHERE id=?", "信息技术部", "李经理", 2L);
        update("UPDATE sys_dept SET dept_name=?, leader=? WHERE id=?", "行政部", "王经理", 3L);
        update("UPDATE sys_dept SET dept_name=?, leader=? WHERE id=?", "财务部", "赵经理", 4L);
    }

    private void fixRoles() {
        update("UPDATE sys_role SET role_name=?, remark=? WHERE id=?", "系统管理员", "全部权限", 1L);
        update("UPDATE sys_role SET role_name=?, remark=? WHERE id=?", "资产管理员", "资产管理", 2L);
        update("UPDATE sys_role SET role_name=?, remark=? WHERE id=?", "部门资产员", "本部门资产", 3L);
        update("UPDATE sys_role SET role_name=?, remark=? WHERE id=?", "审批人", "单据审批", 4L);
        update("UPDATE sys_role SET role_name=?, remark=? WHERE id=?", "维修人员", "报修执行", 5L);
        update("UPDATE sys_role SET role_name=?, remark=? WHERE id=?", "只读审计", "台账查询", 6L);
    }

    private void fixUsers() {
        update("UPDATE sys_user SET real_name=? WHERE id=?", "系统管理员", 1L);
        update("UPDATE sys_user SET real_name=? WHERE id=?", "资产管理员", 2L);
        update("UPDATE sys_user SET real_name=? WHERE id=?", "部门资产员", 3L);
        update("UPDATE sys_user SET real_name=? WHERE id=?", "审批人", 4L);
    }

    private void fixMenus() {
        Object[][] menus = {
                {1L, "工作台", "Odometer", "/dashboard"},
                {2L, "资产管理", "Box", "/asset"},
                {3L, "资产档案", "Document", "profile"},
                {4L, "编码绑定", "Ticket", "code"},
                {5L, "资产位置", "Location", "location"},
                {6L, "资产调拨", "Sort", "transfer"},
                {7L, "资产状态", "SetUp", "status"},
                {8L, "资产折旧", "Coin", "depreciation"},
                {9L, "资产盘点", "List", "inventory"},
                {10L, "报修管理", "Tools", "repair"},
                {11L, "报废管理", "Delete", "scrap"},
                {12L, "资产台账", "DataAnalysis", "ledger"},
                {13L, "系统管理", "Setting", "/system"},
                {14L, "用户管理", "User", "users"},
                {15L, "角色管理", "UserFilled", "roles"},
                {16L, "菜单管理", "Menu", "menus"},
                {17L, "部门管理", "OfficeBuilding", "depts"},
                {18L, "字典管理", "Collection", "dicts"},
                {19L, "新增资产", null, null},
                {20L, "编辑资产", null, null},
                {21L, "删除资产", null, null},
        };
        for (Object[] m : menus) {
            if (m[2] == null) {
                update("UPDATE sys_menu SET menu_name=? WHERE id=?", m[1], m[0]);
            } else {
                update("UPDATE sys_menu SET menu_name=?, icon=?, path=? WHERE id=?", m[1], m[2], m[3], m[0]);
            }
        }
        // 对齐前端路由组件路径
        update("UPDATE sys_menu SET component=? WHERE id=?", "dashboard/index", 1L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "asset/index", 3L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "code/index", 4L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "location/index", 5L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "transfer/index", 6L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "status/index", 7L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "depreciation/index", 8L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "inventory/index", 9L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "repair/index", 10L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "scrap/index", 11L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "ledger/index", 12L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "system/users", 14L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "system/roles", 15L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "system/menus", 16L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "system/depts", 17L);
        update("UPDATE sys_menu SET component=? WHERE id=?", "system/dicts", 18L);
    }

    private void fixDicts() {
        update("UPDATE sys_dict_type SET dict_name=? WHERE id=?", "资产状态", 1L);
        update("UPDATE sys_dict_type SET dict_name=? WHERE id=?", "位置类型", 2L);
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "在用", "asset_status", "in_use");
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "闲置", "asset_status", "idle");
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "维修中", "asset_status", "repairing");
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "报废", "asset_status", "scrapped");
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "调拨中", "asset_status", "transferring");
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "楼栋", "location_type", "building");
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "楼层", "location_type", "floor");
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "房间", "location_type", "room");
        update("UPDATE sys_dict_data SET dict_label=? WHERE dict_type=? AND dict_value=?", "区域", "location_type", "area");
    }

    private void fixCategories() {
        update("UPDATE biz_asset_category SET category_name=? WHERE id=?", "信息技术设备", 1L);
        update("UPDATE biz_asset_category SET category_name=? WHERE id=?", "台式计算机", 2L);
        update("UPDATE biz_asset_category SET category_name=? WHERE id=?", "笔记本电脑", 3L);
        update("UPDATE biz_asset_category SET category_name=? WHERE id=?", "打印机", 4L);
        update("UPDATE biz_asset_category SET category_name=? WHERE id=?", "办公家具", 5L);
        update("UPDATE biz_asset_category SET category_name=? WHERE id=?", "办公桌椅", 6L);
    }

    private void fixLocations() {
        update("UPDATE biz_location SET location_name=? WHERE id=?", "一号楼", 1L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "一号楼1层", 2L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "一号楼2层", 3L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "101会议室", 4L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "102办公区", 5L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "201机房", 6L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "A区工位", 7L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "二号楼", 8L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "二号楼1层", 9L);
        update("UPDATE biz_location SET location_name=? WHERE id=?", "301仓储室", 10L);
    }

    private void fixAssets() {
        update("UPDATE biz_asset SET asset_name=?, supplier=?, remark=? WHERE id=?",
                "ThinkPad X1 Carbon", "联想经销商", "研发用笔记本", 1L);
        update("UPDATE biz_asset SET asset_name=?, supplier=? WHERE id=?",
                "Dell OptiPlex 7090", "戴尔中国", 2L);
        update("UPDATE biz_asset SET asset_name=?, supplier=?, remark=? WHERE id=?",
                "HP LaserJet Pro", "惠普代理", "会议室打印机", 3L);
        update("UPDATE biz_asset SET asset_name=?, brand=?, supplier=? WHERE id=?",
                "办公桌组合", "欧林", "办公家具城", 4L);
        update("UPDATE biz_asset SET asset_name=?, supplier=?, remark=? WHERE id=?",
                "MacBook Pro 14", "苹果授权店", "服务器运维", 5L);
        update("UPDATE biz_asset SET asset_name=?, supplier=?, remark=? WHERE id=?",
                "备用台式机", "联想经销商", "已接近残值", 6L);
        update("UPDATE biz_asset_status_log SET remark=? WHERE biz_type=?", "初始建档", "create");
    }

    private void fixBizDocs() {
        update("UPDATE biz_asset_transfer SET reason=? WHERE id=?", "岗位调整调拨", 1L);
        update("UPDATE biz_asset_transfer SET reason=? WHERE id=?", "闲置设备入库仓储", 2L);
        update("UPDATE biz_asset_transfer_item SET remark=? WHERE transfer_id=? AND asset_id=?", "笔记本随人调拨", 1L, 1L);
        update("UPDATE biz_asset_transfer_item SET remark=? WHERE transfer_id=? AND asset_id=?", "打印机暂存仓储室", 2L, 3L);
        update("UPDATE biz_asset_inventory SET title=?, remark=? WHERE id=?", "一号楼1层年度盘点", "年度例行盘点", 1L);
        update("UPDATE biz_asset_inventory SET title=?, remark=? WHERE id=?", "信息技术设备专项盘点", "IT 类资产核对", 2L);
        update("UPDATE biz_asset_repair SET fault_desc=? WHERE id=?", "无法开机，疑似电源故障", 1L);
        update("UPDATE biz_asset_repair SET fault_desc=? WHERE id=?", "主机风扇异响，需更换", 2L);
        update("UPDATE biz_asset_scrap SET reason=? WHERE id=?", "设备老化，维修成本过高", 1L);
    }

    private void update(String sql, Object... args) {
        jdbcTemplate.update(sql, args);
    }
}
