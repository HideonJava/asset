package com.company.asset.common;

import lombok.Getter;

@Getter
public enum ResultCode {
    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    UNAUTHORIZED(401, "未认证或Token无效"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    VALIDATE_ERROR(400, "参数校验失败"),
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_DISABLED(1002, "用户已停用"),
    BAD_CREDENTIALS(1003, "用户名或密码错误"),
    USERNAME_EXISTS(1004, "用户名已存在"),
    ASSET_CODE_EXISTS(2001, "资产编号已存在"),
    ASSET_NOT_FOUND(2002, "资产不存在"),
    ASSET_STATUS_INVALID(2003, "资产状态不允许此操作"),
    CODE_ALREADY_BOUND(2004, "条码/RFID已被绑定"),
    TRANSFER_STATUS_INVALID(3001, "调拨单状态不允许此操作"),
    INVENTORY_STATUS_INVALID(4001, "盘点任务状态不允许此操作"),
    REPAIR_STATUS_INVALID(5001, "报修单状态不允许此操作"),
    SCRAP_STATUS_INVALID(6001, "报废单状态不允许此操作"),
    DEPRECIATION_EXISTS(7001, "该期间已计提折旧");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
