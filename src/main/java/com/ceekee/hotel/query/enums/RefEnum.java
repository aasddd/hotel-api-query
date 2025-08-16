package com.ceekee.hotel.query.enums;

import lombok.Getter;

/**
 * 引用枚举
 */
@Getter
public enum RefEnum {

    /**
     * 自身
     */
    ceekee(0, "自身"),

    /**
     * 百度
     */
    baidu(101, "百度"),

    /**
     * 新美大
     */
    meituan(102, "新美大"),

    /**
     * 360
     */
    san(103, "360"),

    /**
     * IOS企业包
     */
    iqy(104, "IOS企业包"),

    /**
     * APPStroe
     */
    APPStroe(105, "APPStroe"),

    /**
     * 安卓企业包
     */
    aqy(106, "安卓企业包"),

    /**
     * 应用宝
     */
    yyb(107, "应用宝"),

    /**
     * 360市场
     */
    sanmarket(108, "360市场"),

    /**
     * 小米市场
     */
    mi(109, "小米市场"),

    /**
     * 华为市场
     */
    huawei(110, "华为市场"),

    /**
     * 百度市场
     */
    baidumarket(111, "百度市场"),

    /**
     * 91助手
     */
    ninetyone(112, "91助手"),

    /**
     * 安卓市场
     */
    androidmarket(113, "安卓市场"),

    /**
     * 今日·天下通PC
     */
    jinri(115, "今日·天下通"),

    /**
     * 出国翻译官
     */
    chuguotranslator(116, "出国翻译官"),

    /**
     * 今日·天下通API
     */
    jinriapi(117, "今日·天下通"),

    /**
     * 联壁
     */
    lb(119, "联壁"),

    /**
     * 觅优
     */
    miu(120, "觅优"),

    /**
     * 找票网
     */
    zpw(121, "找票网"),

    /**
     * 微信小程序（微旅游）
     */
    wly(122, "微信小程序（微旅游）"),

    /**
     * 北京蓝点经纬网络科技有限公司
     */
    ld(123, "北京蓝点经纬网络科技有限公司"),

    /**
     * 上海会甲信息技术有限公司
     */
    hj(124, "上海会甲信息技术有限公司"),

    /**
     * 凤凰网
     */
    fhw(125, "凤凰网"),

    /**
     * 思客商旅
     */
    sksl(126, "思客商旅"),

    /**
     * 捷越定制版
     */
    jydz(127, "捷越定制版"),

    /**
     * 浩泽定制版
     */
    hzdz(128, "浩泽定制版"),

    /**
     * 弘济定制版
     */
    hjdz(129, "弘济定制版"),

    /**
     * 红星美凯龙定制版
     */
    hxmkl(130, "红星美凯龙定制版"),

    /**
     * 新美网络
     */
    xmwl(131, "新美网络"),

    /**
     * 北京银行
     */
    bjyh(143, "北京银行"),

    /**
     * 金扇子科技
     */
    jsz(144, "金扇子科技"),

    /**
     * 录单
     */
    offline(145, "录单"),

    /**
     * 飞猪国内
     */
    fliggy(146, "飞猪国内"),

    /**
     * 飞猪国际
     */
    fliggyinternational(147, "飞猪国际"),

    /**
     * 住哪儿
     */
    zhunaer(148, "住哪儿"),

    /**
     * 神州浩天
     */
    szht(149, "神州浩天"),

    /**
     * 高灯酒店分销
     */
    goldentec(150, "goldentec"),

    /**
     * 每刻渠道
     */
    maycur(151, "maycur"),

    /**
     * 神州浩天渠道
     */
    szhtChannel(152, "goldentec"),

    /**
     * 第三方应用
     */
    ThirdApp(153, "第三方应用"),

    /**
     * 汇联易
     */
    Huilianyi(154, "Huilianyi"),

    /**
     * 致远互联
     */
    ZhiYuan(155, "ZhiYuan"),

    /**
     * 第三方应用Belink客户
     */
    ThirdApp_Belink_Customer(156, "第三方应用Belink客户"),

    /**
     * 融信美云智数
     */
    RongxinIdm(157, "RongxinIdm"),

    /**
     * 钉钉指数权益
     */
    DingTalkInterests(158, "钉钉指数权益"),

    /**
     * 差旅管家第二官网
     */
    OfficialPC_Second(159, "差旅管家第二官网"),

    /**
     * 钉钉基建
     */
    DingTalkPerson(160, "钉钉基建"),

    /**
     * 钉钉一方应用
     */
    DingTalkTogatherApp(162, "钉钉一方应用"),

    /**
     * 钉钉企业码2.0
     */
    DingTalkEnterpriseCode(163, "钉钉企业码2.0"),

    /**
     * 微信公众号
     */
    WechatQQAccount(170, "微信公众号"),

    /**
     * 企业微信代开发应用
     */
    QiYeWXReplaceApplications(171, "企业微信代开发应用"),

    /**
     * 凤悦单点
     */
    FengYue(172, "凤悦单点"),

    /**
     * 易快报
     */
    EkuaibaoDistribution(190, "易快报"),

    /**
     * 美团
     */
    MeituanDistribution(191, "美团"),

    /**
     * 复旦天翼分销
     */
    FudanTianYiDistribution(192, "复旦天翼分销"),

    /**
     * 差旅壹号
     */
    ChailvyihaoDistribution(193, "差旅壹号"),

    /**
     * 付迅
     */
    FuXunDistribution(194, "付迅"),

    /**
     * 用友
     */
    SufafinDistribution(195, "用友"),

    /**
     * 梓如
     */
    ZiruDistribution(196, "梓如"),

    /**
     * 钉钉智能差旅2.0
     */
    IntelligentTravelFromDingtalk(197, "钉钉智能差旅2.0"),

    /**
     * 胜意分销
     */
    ShengYiDistribution(200, "胜意分销"),

    /**
     * 去浪分销
     */
    QuLangDistribution(201, "去浪分销"),

    /**
     * 连连
     */
    LianlianPay(203, "连连"),

    /**
     * 复旦天翼(1020)模式
     */
    FudanTianYi(204, "复旦天翼"),

    /**
     * 薪人薪事
     */
    XinRenXinShi(215, "薪人薪事"),

    /**
     * 汇联易（分销）
     */
    HuilianyiDistribution(216, "汇联易（分销）"),

    /**
     * 美亚
     */
    MeiyaDistribution(217, "美亚"),

    /**
     * mice单子
     */
    MiceOrder(218, "mice单子"),

    /**
     * azgo
     */
    Azgo(219, "Azgo"),

    /**
     * 胜意平台
     */
    ShengYiPlatform(220, "胜意平台"),

    /**
     * 淘宝系渠道
     */
    Taoxi(221, "淘宝系渠道"),

    /**
     * 差旅壹号渠道 类似胜意
     */
    ChailvyihaoDistributionChannel(223, "差旅壹号渠道"),

    /**
     * 津云首创 和高校一样
     */
    JinYunShouChuang(224, "津云首创");

    private final int value;
    private final String description;

    RefEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    /**
     * 根据值获取枚举
     */
    public static RefEnum valueOf(int value) {
        for (RefEnum type : values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown RefEnum value: " + value);
    }
}