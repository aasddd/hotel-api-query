// SupplierTypeEnum.java
package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 供应商类型枚举
 */
@Getter
public enum SupplierTypeEnum {
    /**
     * 其他
     */
    OTHER(0, "其他"),
    /**
     * 艺龙
     */
    ELONG(1, "艺龙"),
    /**
     * 携程
     */
    CTRIP(2, "携程"),
    /**
     * 自营（协议）
     */
    CEEKEE(3, "自营"),
    /**
     * 住哪
     */
    ZHU_NAR(4, "住哪"),
    /**
     * 去哪儿
     */
    QU_NAR(5, "去哪儿"),
    /**
     * 锦江之星
     */
    JIN_JIANG(6, "锦江"),
    /**
     * 如家酒店
     */
    RU_JIA(7, "如家"),
    /**
     * 亚朵酒店
     */
    YA_DUO(8, "亚朵"),
    /**
     * 华住酒店
     */
    HUA_ZHU(10, "华住"),
    /**
     * 同程艺龙
     */
    TC_ELONG(11, "同程艺龙"),
    /**
     * 托管
     */
    CEEKEE_TRUST(12, "托管"),
    /**
     * 美团
     */
    MEI_TUAN(13, "美团"),
    /**
     * 丽呈
     */
    RE_ZEN(14, "丽呈"),
    /**
     * 红色加力
     */
    TI_TAN(15, "红色加力"),
    /**
     * 深捷旅
     */
    SHEN_JIE_LV(16, "深捷旅"),
    /**
     * 携程代理通
     */
    CTRIP_AGENT(17, "携程特价"),
    /**
     * 东呈
     */
    DONG_CHENG(18, "东呈"),
    /**
     * 千淘
     */
    QIAN_TAO(19, "千淘"),
    /**
     * 萤旅
     */
    YING_LV(20, "萤旅"),
    /**
     * 港捷旅
     */
    GANG_JIE_LV(21, "港捷旅"),
    /**
     * 同程
     */
    TONG_CHENG(22, "同程"),
    /**
     * 智行
     */
    ZHI_XING(23, "智行"),
    /**
     * 科达
     */
    KE_DA(24, "科达"),
    /**
     * Expedia国内酒店
     */
    EXPEDIA_CN(25, "EPS国内"),
    /**
     * 票亿
     */
    PIAO_YI(26, "票亿"),
    /**
     * 乐途
     */
    LE_TU(27, "乐途"),
    /**
     * 住哲
     */
    ZHU_ZHE(28, "住哲"),
    /**
     * 艺科
     */
    YI_KE(29, "艺科"),
    /**
     * 鲸哲
     */
    JING_ZHE(30, "鲸哲"),
    /**
     * 绿云
     */
    LV_YUN(32, "绿云"),
    /**
     * 喀客
     */
    KA_KE(33, "喀客"),
    /**
     * 艺科托管
     */
    YI_KE_TRUST(34, "艺科托管"),
    /**
     * 君亭
     */
    JUN_TING(35, "君亭"),
    /**
     * 喜玩
     */
    XI_WAN(36, "喜玩"),
    /**
     * 逸柏
     */
    YI_BON(37, "逸柏"),
    /**
     * 飞扬
     */
    FEI_YANG(38, "飞扬"),
    /**
     * 嗨行
     */
    HAI_XING(39, "嗨行"),
    /**
     * 阿信飞猪
     */
    AX_FEI_ZHU(40, "阿信飞猪"),
    /**
     * 奈斯
     */
    NAI_SI(41, "奈斯"),
    /**
     * 丽呈2
     */
    RE_ZEN2(42, "丽呈2"),
    /**
     * 锦江商旅(战略渠道)
     */
    JIN_JIANG_TRAVEL(43, "锦江商旅"),
    /**
     * 轻松出发
     */
    QING_SONG(44, "轻松"),
    /**
     * 美团toC
     */
    MEI_TUAN_TO_C(50, "美团toC"),
    /**
     * 飞猪
     */
    FEI_ZHU(100, "飞猪"),
    /**
     * Expedia
     */
    EXPEDIA(101, "Expedia"),
    /**
     * 道旅国际
     */
    DAO_LV_INTERNATIONAL(102, "道旅国际"),
    /**
     * 秋果
     */
    QIU_GUO(201, "秋果"),
    /**
     * 碧桂园
     */
    BI_GUI_YUAN(202, "碧桂园"),
    /**
     * 雅阁
     */
    YA_GE(203, "雅阁"),
    /**
     * 远洲
     */
    YUAN_ZHOU(204, "远洲"),
    /**
     * 凯莱
     */
    KAI_LAI(205, "凯莱"),
    /**
     * 佰翔
     */
    BAI_XIANG(206, "佰翔"),
    /**
     * 金陵
     */
    JIN_LING(207, "金陵"),
    /**
     * 速8
     */
    SUPER8(301, "速8"),
    /**
     * 德胧
     */
    DE_LONG(302, "德胧"),
    /**
     * 尚美
     */
    SHANG_MEI(303, "尚美"),
    /**
     * 东方佰嘉
     */
    DONG_FANG_BAI_JIA(304, "东方佰嘉"),
    /**
     * 付讯
     */
    FU_XUN(305, "付讯"),
    /**
     * 雅斯特
     */
    YA_SI_TE(306, "雅斯特"),
    /**
     * 轻住
     */
    QING_ZHU(307, "轻住"),
    /**
     * 新飞猪
     */
    NEW_FEI_ZHU(308, "飞猪"),
    /**
     * 旅悦
     */
    LV_YUE(309, "旅悦"),
    /**
     * 大都市
     */
    DA_DU_SHI(312, "大都市"),
    /**
     * 格林
     */
    GE_LIN(313, "格林"),
    /**
     * 臻旅
     */
    ZHEN_LV(314, "臻旅"),
    /**
     * 艺游
     */
    YI_YOU(316, "艺游"),
    /**
     * 道旅
     */
    DAO_LV(317, "道旅"),
    /**
     * 同程直联
     */
    TONG_CHENG_DIRECT(319, "同程直联"),
    /**
     * Azgo
     */
    AZGO(320, "Azgo"),
    /**
     * 思客-权益互通
     */
    QUAN_YI(999, "思客-权益互通"),
    /**
     * 战略自采
     */
    AGENT_PLAT(1000, "战略自采");

    private final int value;
    private final String description;

    SupplierTypeEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static SupplierTypeEnum valueOf(int value) {
        for (SupplierTypeEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown SupplierTypeEnum value: " + value);
    }
}
