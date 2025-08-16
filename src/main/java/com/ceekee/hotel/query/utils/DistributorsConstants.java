package com.ceekee.hotel.query.utils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 分销商常量定义
 * 对应C#的Telemetry.Distributors
 */
public class DistributorsConstants {

    /**
     * 分销商映射表
     * 对应C#的Telemetry.Distributors字典
     */
    public static final Map<Long, String> DISTRIBUTORS;

    static {
        Map<Long, String> distributors = new HashMap<>();

        distributors.put(55206L, "渠道-河南省久游旅行社有限公司");
        distributors.put(289726L, "渠道-深圳市港捷旅国际旅行社有限公司");
        distributors.put(948001L, "渠道-北京萤旅科技有限公司（专票）");
        distributors.put(1052413L, "渠道-武汉市胜意之旅旅行社有限公司");
        distributors.put(1111499L, "渠道-恒顺商旅");
        distributors.put(1113459L, "渠道-票亿（广州票亿信息技术有限公司）");
        distributors.put(1098382L, "渠道-南京合思国际旅游有限公司（酒店）");
        distributors.put(1140185L, "渠道-江苏臻旅网络科技有限公司");
        distributors.put(1187838L, "渠道-广州蜗牛网国际旅行社有限公司");
        distributors.put(1188460L, "渠道-南京途牛国际旅行社有限公司");
        distributors.put(1111704L, "渠道-三和商旅");
        distributors.put(1179611L, "渠道-优旅安达（海南）国际旅行社有限公司");
        distributors.put(2180009L, "渠道-差旅壹号（四川海岛印象旅行社有限公司）");
        distributors.put(2653012L, "渠道-上海付迅旅行社有限公司（作废）");
        distributors.put(2962350L, "渠道-梓如商务旅行服务集团股份有限公司");
        distributors.put(3168870L, "渠道-苏州萤旅国际旅行社有限公司（普票）");
        distributors.put(4048293L, "渠道-上海游由国际旅行社有限公司");
        distributors.put(112091L, "渠道-深圳市捷旅国际旅行社有限公司");
        distributors.put(4636478L, "渠道-武汉市天下房仓科技有限公司");
        distributors.put(6512792L, "渠道-新国脉文旅科技有限公司");
        distributors.put(6368608L, "渠道-北京保盛国际旅行社有限公司");
        distributors.put(6364607L, "渠道-深圳市飞鹤航空服务有限公司");
        distributors.put(6375105L, "渠道-上海千巡国际旅行社有限公司");
        distributors.put(6386945L, "渠道-（天翼出行）新国脉数字文化股份有限公司");
        distributors.put(6441530L, "渠道-路路云购（北京）科技有限公司");
        distributors.put(6440610L, "渠道-上海盛途智行旅行社有限公司");
        distributors.put(6513745L, "渠道-深圳市幸游国际旅行社有限公司");
        distributors.put(6514231L, "渠道-北京分贝通科技有限公司");
        distributors.put(6530385L, "渠道-云南瑞泽国际航空客货服务有限公司");
        distributors.put(6531790L, "渠道-深圳市优行商旅科技有限公司");
        distributors.put(6551496L, "渠道-广东省中国旅行社股份有限公司");
        distributors.put(4794098L, "渠道-浙江飞扬商务管理有限公司");
        distributors.put(6633873L, "渠道-（C端）南京途牛国际旅行社有限公司");
        distributors.put(6660202L, "渠道-广东美亚商旅科技有限公司");
        distributors.put(6674287L, "渠道-深圳市特航航空服务有限公司");
        distributors.put(6683871L, "渠道-上海壹悠旅游咨询有限公司");
        distributors.put(6589421L, "渠道-甄昊（上海）旅游咨询有限公司");
        distributors.put(6677422L, "渠道-四川航旅飞客航空科技有限公司");
        distributors.put(6863687L, "渠道-重庆地心科技有限公司");
        distributors.put(6863818L, "渠道-广州差旅无忧商旅服务有限公司");
        distributors.put(6878906L, "渠道-上海宇耀商旅服务有限公司");
        distributors.put(6925222L, "渠道-接入测试");
        distributors.put(6920782L, "渠道-上海航阳国际旅行社有限公司");
        distributors.put(6928650L, "渠道-杭州飞巴旅行社有限公司");
        distributors.put(6928661L, "渠道-北京同程华鼎国际旅行社有限公司苏州分公司");
        distributors.put(6373061L, "渠道-C端河南省久游旅行社有限公司");
        distributors.put(7048038L, "渠道-Azgo");
        distributors.put(7049729L, "渠道-北京康老板悦程旅行社有限公司");
        distributors.put(7054473L, "渠道-畅帆（北京）商务管理服务有限公司");
        distributors.put(7056660L, "渠道-天津天源嘉诚旅行社有限公司");
        distributors.put(7060966L, "渠道-上海铁航知行易数字科技有限公司");
        distributors.put(7061242L, "渠道-上海付迅旅行社有限公司");
        distributors.put(7079629L, "渠道-上海京燕旅航商务航空服务有限公司");
        distributors.put(7079635L, "渠道-广州喜玩商旅信息技术有限公司");
        distributors.put(7084093L, "渠道-上海义简信息科技有限公司");
        distributors.put(7090385L, "渠道-上海迪尼国际旅行社有限公司");
        distributors.put(7088023L, "渠道-江苏协鑫建设管理有限公司");
        distributors.put(7106079L, "渠道-飞扬旅游有限公司");
        distributors.put(6879557L, "渠道-万泰致衡科技（胜意测试）");
        distributors.put(7129673L, "渠道-南京绵羊互动电子商务有限公司");
        distributors.put(7135852L, "渠道-广州四月国际旅行社有限公司");
        distributors.put(7144383L, "渠道-益企（山东）国际旅行社有限公司");

        // 设置为不可变Map，防止运行时修改
        DISTRIBUTORS = Collections.unmodifiableMap(distributors);
    }

    /**
     * 根据CKCC ID获取分销商名称
     *
     * @param ckccId 客户ID
     * @return 分销商名称，如果不存在则返回ID的字符串形式
     */
    public static String getDistributorName(Long ckccId) {
        return DISTRIBUTORS.getOrDefault(ckccId, ckccId.toString());
    }

    /**
     * 检查是否为已知的分销商
     *
     * @param ckccId 客户ID
     * @return 是否为已知分销商
     */
    public static boolean isKnownDistributor(Long ckccId) {
        return DISTRIBUTORS.containsKey(ckccId);
    }
}