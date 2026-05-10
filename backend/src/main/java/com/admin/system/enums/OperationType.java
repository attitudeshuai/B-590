package com.admin.system.enums;

/**
 * 操作类型枚举
 */
public enum OperationType {

    UPDATE_ROLE("UPDATE_ROLE", "修改用户角色"),
    UPDATE_STATUS("UPDATE_STATUS", "修改用户状态");

    private final String code;
    private final String desc;

    OperationType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static String getDescByCode(String code) {
        for (OperationType type : values()) {
            if (type.getCode().equals(code)) {
                return type.getDesc();
            }
        }
        return code;
    }
}
