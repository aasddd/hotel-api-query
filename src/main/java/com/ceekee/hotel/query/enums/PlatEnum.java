package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 平台枚举
 */
@Getter
public enum PlatEnum {
    /**
     * IOS
     */
    APP(1001, "IOS"),
    /**
     * H5
     */
    H5(1002, "h5"),
    /**
     * PC
     */
    PC(1003, "pc"),
    /**
     * PC2
     */
    PC2(1004, "pc2"),
    /**
     * 分销
     */
    DISTRIBUTION(1005, "分销"),
    /**
     * Android
     */
    ANDROID(1006, "Android"),
    /**
     * 差旅IOS
     */
    TRIP_IOS(1007, "差旅IOS"),
    /**
     * 差旅Android
     */
    TRIP_ANDROID(1008, "差旅Android"),
    /**
     * 差旅PC
     */
    TRIP_PC(1009, "差旅PC"),
    /**
     * TMCIOS
     */
    TMC(1010, "TMCIOS"),
    /**
     * TMCAndroid
     */
    TMC_ANDROID(1011, "TMCAndroid"),
    /**
     * TMCPC
     */
    TMC_PC(1012, "TMCPC"),
    /**
     * 管家IOS
     */
    SKGJ_IOS(1013, "管家IOS"),
    /**
     * 管家Android
     */
    SKGJ_ANDROID(1014, "管家Android"),
    /**
     * 管家PC
     */
    SKGJ_PC(1015, "管家PC"),
    /**
     * 东方网商旅IOS
     */
    DFW_TRIP_IOS(1016, "东方网商旅IOS"),
    /**
     * 东方网商旅Android
     */
    DFW_TRIP_ANDROID(1017, "东方网商旅Android"),
    /**
     * 东方网管家IOS
     */
    DFW_GJ_IOS(1018, "东方网管家IOS"),
    /**
     * 东方网管家Android
     */
    DFW_GJ_ANDROID(1019, "东方网管家Android"),
    /**
     * 差旅管家管家IOS
     */
    CLGJ_IOS(1020, "差旅管家管家IOS"),
    /**
     * 差旅管家Android
     */
    CLGJ_ANDROID(1021, "差旅管家Android"),
    /**
     * 差旅管家PC
     */
    CLGJ_PC(1022, "差旅管家PC"),
    /**
     * 东方网管家PC
     */
    DFW_GJ_PC(1023, "东方网管家PC"),
    /**
     * 思客同业IOS
     */
    CEEKEE_SAME_INDUSTRY_IOS(1024, "思客同业IOS"),
    /**
     * 玉泰H5
     */
    YU_TAI_SAME_INDUSTRY_APP(1025, "玉泰H5"),
    /**
     * 玉泰PC
     */
    YU_TAI_SAME_INDUSTRY_PC(1026, "玉泰PC"),
    /**
     * 思客同业PC
     */
    CEEKEE_SAME_INDUSTRY_PC(1027, "思客同业PC"),
    /**
     * 钉钉
     */
    DING_TALK(1028, "钉钉"),
    /**
     * 企业微信
     */
    QYWX(1029, "企业微信"),
    /**
     * 微信小程序
     */
    WXXCX(1032, "微信小程序"),
    /**
     * 企业微信服务商
     */
    QYWXFWS(1033, "企业微信服务商"),
    /**
     * 华住商旅
     */
    HUAZHU(1034, "华住商旅"),
    /**
     * 渠道
     */
    CHANNEL(1035, "渠道"),
    /**
     * 泛微
     */
    WEAVER(1036, "泛微"),
    /**
     * 万洋API
     */
    VANYANG(1037, "万洋API"),
    /**
     * 2号人事
     */
    ER_HAO_HR(1038, "2号人事"),
    /**
     * 第二官网
     */
    DEGW(1039, "第二官网"),
    /**
     * 飞书服务商
     */
    FEI_SHU(1040, "飞书服务商"),
    /**
     * 通达OA
     */
    TONG_DA(1041, "通达OA"),
    /**
     * 极客商旅
     */
    JIKE(1050, "极客商旅"),
    /**
     * 差旅管家OA接口
     */
    CEEKEE_OA(1060, "差旅管家OA接口"),
    /**
     * 差旅管家第三官网
     */
    CEEKEE_THIRD_OFFICIAL_WEBSITE(1070, "差旅管家第三官网"),
    /**
     * 广东旅控
     */
    GUANGDONG_LV(1080, "广东旅控"),
    /**
     * 湖北中航服
     */
    HUBEI_ZHF(1081, "湖北中航服"),
    /**
     * 深圳特航
     */
    SHENZHEN_TH(1082, "深圳特航"),
    /**
     * 广州呈企通
     */
    DOSSEN(1083, "广州呈企通"),
    /**
     * 云智平台（数智生活）（数商云）
     */
    SMART_CLOUD(1084, "数商云"),
    /**
     * 出行助手公众号
     */
    CEEKEE_CXZS(1090, "出行助手公众号");

    private final int value;
    private final String description;

    PlatEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static PlatEnum valueOf(int value) {
        for (PlatEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown PlatEnum value: " + value);
    }
}