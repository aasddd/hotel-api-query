package com.ceekee.hotel.query.enums;


import lombok.Getter;

/**
 * 战略渠道枚举
 */
@Getter
public enum AgentPlatIdEnum {

    /**
     * 中旅
     */
    ZHONG_LV(1001, "中旅"),

    /**
     * 及目旅行
     */
    JI_MU_TRAVEL(1002, "及目旅行"),

    /**
     * 深圳特航
     */
    SHEN_ZHEN_TE_HANG(1003, "深圳特航"),

    /**
     * 呈企通
     */
    DOSSEN(1004, "呈企通"),

    /**
     * 数智生活
     */
    SHU_ZHI_SHENG_HUO(1005, "数智生活"),

    /**
     * 行者网
     */
    XING_ZHE_NET(1006, "行者网"),

    /**
     * 上海锦旅
     */
    SHANG_HAI_JIN_JIANG_TRAVEL(1007, "上海锦旅"),

    /**
     * 易企住
     */
    YI_QI_ZHU(1008, "易企住"),

    /**
     * 铭砥国旅
     */
    MING_DI(1009, "铭砥国旅"),

    /**
     * 内蒙古柒个贰
     */
    NEI_MENG_GU(1010, "内蒙古柒个贰"),

    /**
     * 上海思威克
     */
    SI_WEI_KE(1011, "上海思威克"),

    /**
     * 太原龙之舟
     */
    LONG_ZHI_ZHOU(1012, "太原龙之舟"),

    /**
     * 系统演示账号
     */
    SYSTEM_DEMO(2001, "系统演示账号");

    private final int value;
    private final String description;

    AgentPlatIdEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据数值查找枚举
     */
    public static AgentPlatIdEnum fromValue(int value) {
        for (AgentPlatIdEnum agentPlatId : values()) {
            if (agentPlatId.value == value) {
                return agentPlatId;
            }
        }
        return null;
    }
}