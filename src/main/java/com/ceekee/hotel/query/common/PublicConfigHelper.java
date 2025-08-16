package com.ceekee.hotel.query.common;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.policyquery.DistributionFreeCancelModel;
import com.ceekee.hotel.query.dto.policyquery.MemberLevelRecords;
import com.ceekee.hotel.query.dto.policyquery.SearchCompanyMemberResDto;
import com.ceekee.hotel.query.dto.policyquery.SupplierRecordCount;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.service.IPublicConfigureApiService;
import com.ceekee.hotel.query.service.IRequestDataCacheApiService;
import com.ceekee.hotel.query.utils.LogUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class PublicConfigHelper {

    @Autowired
    private IPublicConfigureApiService publicConfigureApiService;

    @Autowired
    private IRequestDataCacheApiService requestDataApiService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${appEnv:}")
    private String appEnv;

    private static final String FLIGGY_DINGTALK_ACCESS_TOKEN = "797c796eda736cae1266fb31b18394168eeeef59ac1732e17f0598077e44185b";

    /**
     * 初始化请求数据
     */
    public void initializeRequestData() {
        List<PublicConfigureModel> models = getConfigureValueByParentKey("HotelIncome");
        List<PublicConfigureModel> models2 = getConfigureValueByParentKey("HasWindowConfig");

        Map<String, PublicConfigureModel> configMap = models.stream()
                .collect(Collectors.toMap(PublicConfigureModel::getKey, model -> model));
        Map<String, PublicConfigureModel> configMap2 = models2.stream()
                .collect(Collectors.toMap(PublicConfigureModel::getKey, model -> model));

        requestDataApiService.initPublicConfigureData(configMap);
        requestDataApiService.initPublicConfigureData(configMap2);
    }

    /**
     * 获取配置值
     */
    private String getConfigureValue(String key) {
        // 1 取全局变量里的key
        PublicConfigureModel model = requestDataApiService.getPublicConfigureData(key);
        if (model != null) {
            return model.getValue();
        }
        // 键不存在或 CacheData 为 null
        try {
            return publicConfigureApiService.getConfigValueByKey(key);
        } catch (Exception e) {
            log.error("获取配置值失败, key: {}", key, e);
            return null;
        }
    }

    /**
     * 根据父键获取配置值列表
     */
    public List<PublicConfigureModel> getConfigureValueByParentKey(String key) {
        try {
            List<PublicConfigureModel> configs = publicConfigureApiService.getConfigByParentKey(key);
            if (configs == null || configs.isEmpty()) {
                return new ArrayList<>();
            }
            return configs;
        } catch (Exception e) {
            log.error("根据父键获取配置值失败, key: {}", key, e);
            return new ArrayList<>();
        }
    }

    /**
     * 获取测试账号配置
     */
    public List<String> getHotelTestMemberIds() {
        String value = getConfigureValue("MergerRoomTypesTestMemerIds");
        if (StringUtils.hasText(value)) {
            return Arrays.asList(value.split(","));
        }
        return new ArrayList<>();
    }

    /**
     * 获取下单失败酒店屏蔽分销企业配置
     */
    public List<Long> getOrderFailedHotelShieldDistributionEnterprise() {
        String value = getConfigureValue("OrderFailedHotelShieldDistributionEnterprise");
        return stringConverLongList(value);
    }

    /**
     * 查询分销按酒店等级投放的配置
     */
    public DistributionByHotelGradeModel getDistributionByHotelGradeConfig() {
        try {
            String cfgValue = getConfigureValue("DistributionByHotelGrade");
            if (!StringUtils.hasText(cfgValue)) {
                return null;
            }
            return objectMapper.readValue(cfgValue, DistributionByHotelGradeModel.class);
        } catch (Exception e) {
            log.error("获取分销按酒店等级配置失败", e);
            return null;
        }
    }

    /**
     * 获取全时只查本地企业配置
     */
    public String getAllTimeOnlyLocalEnterpriseConfig() {
        return getConfigureValue("AllTimeOnlyLocalEnterpriseConfig");
    }

    /**
     * 获取酒店和房型过滤关键字
     */
    public List<FilterHotelOrRoomModel> getFilterHotelOrRoomByKeyword() {
        List<FilterHotelOrRoomModel> res = new ArrayList<>();
        String configValue = getConfigureValue("FilterHotelOrRoomByKeyword");
        if (StringUtils.hasText(configValue)) {
            try {
                res = objectMapper.readValue(configValue, new TypeReference<List<FilterHotelOrRoomModel>>() {});
            } catch (Exception e) {
                log.error("解析酒店房型过滤配置失败", e);
                return res;
            }
        }
        return res;
    }

    /**
     * 获取配置内企业屏蔽劣势酒店价格
     */
    public List<String> getShieldPriseInferiorHotelEnterprise() {
        String value = getConfigureValue("ShieldPriseInferiorHotelEnterprise");
        if (!StringUtils.hasText(value)) {
            return new ArrayList<>();
        }
        return Arrays.asList(value.split(","));
    }

    /**
     * 字符串转List<Long>
     */
    private List<Long> stringConverLongList(String value) {
        try {
            if (!StringUtils.hasText(value)) {
                return new ArrayList<>();
            }
            return Arrays.stream(value.split(","))
                    .filter(StringUtils::hasText)
                    .map(String::trim)
                    .map(Long::valueOf)
                    .collect(Collectors.toList());
        } catch (Exception ex) {
            log.error("字符串转换Long列表失败, value: {}", value, ex);
            return new ArrayList<>();
        }
    }
/**
     * 字符串转List<Integer>
     */
    private List<Integer> stringConverIntegerList(String value) {
        try {
            if (!StringUtils.hasText(value)) {
                return new ArrayList<>();
            }
            return Arrays.stream(value.split(","))
                    .filter(StringUtils::hasText)
                    .map(String::trim)
                    .map(Integer::valueOf)
                    .collect(Collectors.toList());
        } catch (Exception ex) {
            log.error("字符串转换Integer列表失败, value: {}", value, ex);
            return new ArrayList<>();
        }
    }

    /**
     * 获取不套卡的企业ID配置
     */
    public List<Long> getNoCoverEnterpriseIds() {
        String configValue = getConfigureValue("NoCoverEnterpriseIds");
        return stringConverLongList(configValue);
    }

    /**
     * 推送供应商价格政策数据开关
     */
    public boolean isPushSupplierPrice() {
        String configValue = getConfigureValue("IsPushHotelSupplierPrice");
        return "1".equals(configValue);
    }

    /**
     * 获取查询供应商政策后设置的缓存时间
     */
    public int supplierPolicyCacheTime() {
        String configValue = getConfigureValue("SupplierPolicyCacheTime");
        try {
            return StringUtils.hasText(configValue) ? Integer.parseInt(configValue) : 5;
        } catch (Exception e) {
            return 5;
        }
    }
    /**
     * 供应商套卡比例
     */
    public List<UsingOtherCardRatioDto> usingOtherCardRatio() {
        String configValue = getConfigureValue("UsingOtherCardRatio");
        if (StringUtils.hasText(configValue)) {
            try {
                return objectMapper.readValue(configValue, new TypeReference<>() {
                });
            } catch (Exception e) {
                log.error("解析供应商套卡比例配置失败", e);
                return null;
            }
        }
        return null;
    }

    /**
     * 【酒店】配置人员可选分销商
     */
    public List<KeyValueModel> getMemberSelectSuppliers() {
        List<KeyValueModel> res = new ArrayList<>();
        String configValue = getConfigureValue("MemberSelectSuppliers");
        if (StringUtils.hasText(configValue)) {
            try {
                res = objectMapper.readValue(configValue, new TypeReference<>() {
                });
            } catch (Exception e) {
                log.error("解析配置人员可选分销商配置失败", e);
                return res;
            }
        }
        return res;
    }

    /**
     * 获取不造免费退的企业ID配置
     */
    public List<Long> getNoMakeCancelRuleEnterpriseIds() {
        String configValue = getConfigureValue("NoMakeCancelRuleEnterpriseIds");
        return stringConverLongList(configValue);
    }

    /**
     * 获取不造免费退的企业ID配置
     */
    public List<Long> getNoMakeCancelPolicyEnterpriseIds() {
        String configValue = getConfigureValue("NoMakeCancelPolicyEnterpriseIds");
        return stringConverLongList(configValue);
    }

    /**
     * 是否写房价日志
     */
    public boolean isWriteRoomPriceLog() {
        String configValue = getConfigureValue("IsWriteRoomPriceLog");
        return "1".equals(configValue);
    }

    /**
     * 获取可在线售卖的酒店供应商枚举
     *
     * @return 可在线售卖的供应商类型列表
     */
    public List<SupplierTypeEnum> getHotelSuppliersOfOnline() {
        // 获取所有供应商枚举值
        List<SupplierTypeEnum> allSuppliers = new ArrayList<>(Arrays.asList(SupplierTypeEnum.values()));

        // 获取下线供应商配置
        String configValue = getConfigureValue("HotelSuppliersOffOnline");
        if (StringUtils.hasText(configValue)) {
            // 解析下线供应商配置，支持逗号和中文逗号分隔
            List<String> suppliersValues = Arrays.stream(configValue.split("[,，]"))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());

            // 移除配置中指定的下线供应商
            suppliersValues.forEach(item -> {
                try {
                    int supplierValue = Integer.parseInt(item);
                    // 查找并移除匹配的供应商
                    allSuppliers.removeIf(supplier -> supplier.getValue() == supplierValue);
                } catch (NumberFormatException e) {
                    log.warn("解析供应商值失败: {}", item);
                }
            });
        }

        // UAT环境特殊处理
        if ("uat".equals(appEnv)) {
            // 预发环境测试验收供应商资源，下单流程。解决预发和生产共用HotelSuppliersOffOnline这个配置导致测试未结束，被误上线的问题
            String testSuppliersConfig = getConfigureValue("UATHotelTestSuppliers");
            if (StringUtils.hasText(testSuppliersConfig)) {
                List<String> suppliersValues = Arrays.stream(testSuppliersConfig.split("[,，]"))
                        .map(String::trim)
                        .filter(StringUtils::hasText)
                        .collect(Collectors.toList());

                // 添加测试环境特定的供应商
                suppliersValues.forEach(item -> {
                    try {
                        int supplierValue = Integer.parseInt(item);
                        // 检查是否已存在，不存在则添加
                        boolean exists = allSuppliers.stream()
                                .anyMatch(supplier -> supplier.getValue() == supplierValue);
                        if (!exists) {
                            // 根据值查找对应的枚举并添加
                            SupplierTypeEnum supplier = SupplierTypeEnum.valueOf(supplierValue);
                            allSuppliers.add(supplier);
                        }
                    } catch (NumberFormatException e) {
                        log.warn("解析测试供应商值失败: {}", item);
                    }
                });
            }
        }

        // 去重并返回
        return allSuppliers.stream().distinct().collect(Collectors.toList());
    }


    /**
     * 统一标准化接口调用一次，输出多个供应商的房型价格信息
     *
     * @return 统一查询的供应商类型列表
     */
    public List<SupplierTypeEnum> unifiredSuppliersForOneQueryPrices() {
        List<SupplierTypeEnum> allSuppliers = new ArrayList<>();
        String configValue = getConfigureValue("UnifiredSuppliersForOneQueryPrices");

        if (StringUtils.hasText(configValue)) {
            // 解析配置值，支持逗号和中文逗号分隔
            List<String> suppliersValues = Arrays.stream(configValue.split("[,，]"))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());

            // 遍历配置的供应商值
            suppliersValues.forEach(item -> {
                try {
                    int supplierValue = Integer.parseInt(item);
                    // 检查枚举值是否存在
                    boolean enumExists = Arrays.stream(SupplierTypeEnum.values())
                            .anyMatch(s -> s.getValue() == supplierValue);

                    if (enumExists) {
                        // 根据值获取对应的枚举
                        SupplierTypeEnum supplier = SupplierTypeEnum.valueOf(supplierValue);
                        allSuppliers.add(supplier);
                    }
                } catch (NumberFormatException e) {
                    log.warn("解析统一供应商值失败: {}", item);
                }
            });
        }

        return allSuppliers;
    }

    /**
     * 是否使用azgo价格
     *
     * @return true表示使用azgo价格，false表示不使用
     */
    public boolean isRefAzgoPrice() {
        String value = getConfigureValue("isRefAzgoPrice");

        // 如果配置为空，默认返回true
        if (!StringUtils.hasText(value)) {
            return true;
        }

        try {
            // 解析时间段配置，格式如：9-18 表示9点到18点
            String[] values = value.split("-");
            if (values.length != 2) {
                log.warn("azgo价格时间配置格式错误: {}", value);
                return true;
            }

            // 获取当前小时
            int nowHour = java.time.LocalDateTime.now().getHour();
            int startHour = Integer.parseInt(values[0].trim());
            int endHour = Integer.parseInt(values[1].trim());

            // 判断当前时间是否在配置的时间段内
            return nowHour >= startHour && nowHour <= endHour;

        } catch (Exception e) {
            log.warn("解析azgo价格时间配置失败: {}, 默认返回true", value, e);
            return true;
        }
    }

    /**
     * 1.5查价过滤供应商
     *
     * @return 需要过滤的供应商ID列表，如果配置为空则返回null
     */
    public List<Integer> prePayRoomFilteSupplier() {
        String configValue = getConfigureValue("PrePayRoomFilteSupplier");

        if (StringUtils.hasText(configValue)) {
            try {
                return Arrays.stream(configValue.split(","))
                        .map(String::trim)
                        .filter(StringUtils::hasText)
                        .map(Integer::parseInt)
                        .collect(Collectors.toList());
            } catch (NumberFormatException e) {
                log.error("解析1.5查价过滤供应商配置失败: {}", configValue, e);
                return null;
            }
        } else {
            return null;
        }
    }
    
    /**
     * 获取酒店劣势配置时间
     * 需要实现这个方法来获取时间配置
     *
     * @return 时间配置字符串，格式如：09:30-18:00
     */
    public String getHotelInferiorityConfigTime() {
        String configValue = getConfigureValue("HotelInferiorityConfig_Time");
        // 如果配置为空，返回默认值
        return StringUtils.hasText(configValue) ? configValue : "09:30-18:00";
    }

    /**
     * 是否开启azgo拦截单机器人下单
     *
     * @return true表示开启，false表示关闭
     */
    public boolean isOpenAzgoInterceptOrderRobotBooking() {
        String value = getConfigureValue("IsOpenAzgoInterceptOrderRobotBooking");
        return "1".equals(value);
    }

    /**
     * 酒店过滤供应商类型
     *
     * @return 需要过滤的供应商类型ID列表，如果配置为空或解析失败则返回null
     */
    public List<Integer> hotelFilterSupplierType() {
        String configValue = getConfigureValue("HotelFilterSupplierType");

        try {
            if (StringUtils.hasText(configValue)) {
                return Arrays.stream(configValue.split(","))
                        .map(String::trim)
                        .filter(StringUtils::hasText)
                        .map(Integer::parseInt)
                        .collect(Collectors.toList());
            } else {
                return null;
            }
        } catch (Exception ex) {
            log.error("解析酒店过滤供应商类型配置失败: {}", configValue, ex);
            return null;
        }
    }


    /**
     * 获取构建房型政策超时时间
     *
     * @return 超时时间(毫秒)
     */
    public BigDecimal getBuildPolicyTimeout() {
        String value = getConfigureValue("BuildHotelPolicyTimeout");
        if(StrUtil.isBlank(value)){
            return BigDecimal.valueOf(10 * 1000);
        }
        return new BigDecimal(value);
    }

    /**
     * 查价不查询落地价查直连价格的企业
     */
    public List<Long> notSearchLocalDBPriceEnterprise() {
        String value = getConfigureValue("NotSearchLocalDBPriceEnterpriseIds");
        if(StrUtil.isBlank(value)){
            return new ArrayList<>();
        }
        return stringConverLongList(value);
    }

    /**
     * 华住走落地的渠道
     * 逗号隔开； 0：都不走，1都走
     */
    public List<Long> huazhuSearchLocalEnterpriseIds() {
        String value = getConfigureValue("HuazhuSearchLocalEnterpriseIds");
        if(StrUtil.isBlank(value)){
            return new ArrayList<>();
        }
        return stringConverLongList(value);
    }

    /**
     * 指定渠道+供应商不走套卡
     * 改写说明：
     * 1. 异常处理改为Java风格
     * 2. JSON反序列化使用Jackson
     * 3. 处理枚举值的反序列化
     */
    public List<SupplierHotelWithoutTrustNoConfig> getSupplierHotelWithoutTrustNoConfig() {

        List<SupplierHotelWithoutTrustNoConfig> res = new ArrayList<>();
        String configValue = getConfigureValue("SupplierHotelWithoutTrustNo");
        if (StrUtil.isNotBlank(configValue)) {
            try {
                res = objectMapper.readValue(configValue, new TypeReference<>() {
                });
            } catch (Exception e) {
                log.error("SupplierHotelWithoutTrustNo转换异常", e);
                return res;
            }
        }
        return res;
    }

    public List<String> getDistributionMergePolicySwitch() {
        String configValue = getConfigureValue("SupplierHotelWithoutTrustNo");
        if (StrUtil.isNotBlank(configValue)) {
            return Arrays.asList(configValue.split(","));
        }
        return new ArrayList<>();
    }

    /**
     * 验证供应商政策价格落地
     */
    public List<Integer> validateHotelSupplierPrice() {
        String configValue = getConfigureValue("ValidateHotelSupplierPrice");
        if (StrUtil.isNotBlank(configValue)) {
            return stringConverIntegerList(configValue);
        }
        return new ArrayList<>();
    }

    /**
     * 企业是否只查询指定供应商，用于查价性能优化
     */
    public Boolean isSearchPriceOptimize(Long enterpriseId) {
        String configValue = getConfigureValue("IsSearchPriceOptimize");
        if (StrUtil.isBlank(configValue)) {
            return false;
        }
        List<Long> enterpriseIds = stringConverLongList(configValue);
        return enterpriseIds.contains(enterpriseId) || enterpriseIds.contains(-1L);
    }

    /**
     * 获取进行定价的集团套卡信息
     */
    public List<SearchCompanyMemberResDto> getGroupHotelCards() {
        String configValue = getConfigureValue("groupHotelCards");
        if (StrUtil.isNotBlank(configValue)) {
            try {
                return objectMapper.readValue(configValue, new TypeReference<>() {
                });
            } catch (Exception e) {
                log.error("groupHotelCards转换异常", e);
                return null;
            }
        }
        return null;
    }

    /**
     * 获取供应商套会员的数量信息
     *
     * @param isDistribution 是否为分销
     * @return 供应商记录数列表
     */
    public List<SupplierRecordCount> getSupplierMemberCountInfo(boolean isDistribution) {
        try {
            List<SupplierRecordCount> result = null;
            String cfgValue = null;

            if (isDistribution) {
                cfgValue = getConfigureValue("SupplierMemberCountInfoOfDistribution");
            } else {
                cfgValue = getConfigureValue("SupplierMemberCountInfo");
            }

            if (StringUtils.hasText(cfgValue)) {
                try {
                    result = objectMapper.readValue(cfgValue, new TypeReference<List<SupplierRecordCount>>() {});
                } catch (Exception e) {
                    log.error("解析供应商会员数量信息配置失败", e);
                }
            }

            if (result == null) {
                List<MemberLevelRecords> meituanMemberLevelRecords = new ArrayList<>();
                List<MemberLevelRecords> ctripMemberLevelRecords = new ArrayList<>();
                List<MemberLevelRecords> azgoMemberLevelRecords = new ArrayList<>();

                meituanMemberLevelRecords.add(new MemberLevelRecords(1, 2));
                meituanMemberLevelRecords.add(new MemberLevelRecords(3, 2));
                ctripMemberLevelRecords.add(new MemberLevelRecords(1, 2));
                ctripMemberLevelRecords.add(new MemberLevelRecords(3, 2));
                azgoMemberLevelRecords.add(new MemberLevelRecords(1, 1));
                azgoMemberLevelRecords.add(new MemberLevelRecords(3, 3));

                result = new ArrayList<>();
                result.add(new SupplierRecordCount(SupplierTypeEnum.MEI_TUAN.getValue(), meituanMemberLevelRecords));
                result.add(new SupplierRecordCount(SupplierTypeEnum.CTRIP.getValue(), ctripMemberLevelRecords));
                result.add(new SupplierRecordCount(SupplierTypeEnum.AZGO.getValue(), azgoMemberLevelRecords));
            }

            return result;
        } catch (Exception ex) {
            LogUtils.error(log,"PublicConfigHelper.getSupplierMemberCountInfo", ex);
            return null;
        }
    }

    /**
     * 贵就配置
     */
    public boolean isUseInvoicePolicyIdEnterprise(Long enterpriseId) {
        String configValue = getConfigureValue("isUseInvoicePolicyIdEnterprise");
        if (StrUtil.isBlank(configValue)) {
            return false;
        }
        List<Long> enterpriseIds = stringConverLongList(configValue);
        return enterpriseIds.contains(enterpriseId) || enterpriseIds.contains(-1L);
    }

    /**
     * 分销商实时查价推送直连供应商房型落地、房型合并数据
     * 改写说明：将C#的distributionPushRoomAndMerge方法转换为Java实现
     *
     * @param memberId 会员ID
     * @param enterpriseId 企业ID
     * @return 是否推送房型合并数据
     */
    public boolean distributionPushRoomAndMerge(Long memberId, Long enterpriseId) {
        // 只查落地价的分销商
        String allTimeOnlyLocal = getAllTimeOnlyLocalEnterpriseConfig();
        String[] allTimeOnlyLocalArr = allTimeOnlyLocal.split("\\|");
        boolean allTimeOnlyLocalDistribution = false;

        if (allTimeOnlyLocalArr.length > 0) {
            String firstConfig = allTimeOnlyLocalArr[0];
            if ("1".equals(firstConfig) || firstConfig.contains(enterpriseId.toString())) {
                allTimeOnlyLocalDistribution = true;
            }
        }

        // 按酒店等级的不投放逻辑
        DistributionByHotelGradeModel distributionByHotelGradeConfig = getDistributionByHotelGradeConfig();
        boolean distributeByHotelGrade = distributionByHotelGradeConfig != null &&
                (distributionByHotelGradeConfig.getAllEnterprise() == 1 ||
                        (CollUtil.isNotEmpty(distributionByHotelGradeConfig.getEnterpriseIds()) &&
                                distributionByHotelGradeConfig.getEnterpriseIds().contains(enterpriseId)));

        // 分销商实时查价推送直连供应商房型落地
        String cfgValue = getConfigureValue("distributionPushRoomAndMergeMemberId");
        List<Long> memberIds = stringConverLongList(cfgValue);
        boolean pushRoomAndMerge = CollUtil.isNotEmpty(memberIds) && memberIds.contains(memberId);

        return (!allTimeOnlyLocalDistribution && !distributeByHotelGrade && pushRoomAndMerge);
    }

    /**
     * 获取分销配置的不走特殊发票逻辑的企业列表
     * 对应C#: getDistributionInvoiceNoSpecialEnterpriseIds()
     */
    public List<String> getDistributionInvoiceNoSpecialEnterpriseIds() {
        String cfgValue = getConfigureValue("DistributionInvoiceNoSpecialEnterpriseIds");
        if (StrUtil.isEmpty(cfgValue)) {
            return new ArrayList<>();
        }
        return Arrays.asList(cfgValue.split(","));
    }

    /**
     * 获取分销政策合并开关配置
     * 对应C#: GetDistributionMeragePolicySwitch()
     */
    public List<String> getDistributionMeragePolicySwitch() {
        String value = getConfigureValue("DistributionMeragePolicySwitch");
        if (StrUtil.isEmpty(value)) {
            return new ArrayList<>();
        }
        return Arrays.asList(value.split(","));
    }

    /**
     * 分销合并，集团供应商库存参考配置
     * 对应C#: GetDistributionMeragePolicyGroupStockSwitch()
     */
    public List<String> getDistributionMeragePolicyGroupStockSwitch() {
        String value = getConfigureValue("DistributionMeragePolicyGroupStockSwitch");
        if (StrUtil.isEmpty(value)) {
            return new ArrayList<>();
        }
        return Arrays.asList(value.split(","));
    }


    /**
     * 分销企业配置企业，返回企业id，及配置的天数和查询总数
     * 对应C#: getDistributionEnterpriseIdOrderNearDays()
     *
     * 配置格式: "enterpriseId1:starRate1,days1;enterpriseId2:starRate2,days2"
     * 例如: "1000:3,7;2000:4,5" 表示企业1000的3星酒店查7天，企业2000的4星酒店查5天
     */
    public Map<Long, Map<Integer, Integer>> getDistributionEnterpriseIdOrderNearDays() {
        Map<Long, Map<Integer, Integer>> keyValuePairs = new HashMap<>();
        try {
            String cfgValue = getConfigureValue("DistributionEnterpriseIdOrderNearDays");
            if (StrUtil.isEmpty(cfgValue)) {
                return null;
            }

            String[] enterprises = cfgValue.split(";");
            if (enterprises.length == 0) {
                return null;
            }

            for (String enterprise : enterprises) {
                if (StrUtil.isEmpty(enterprise)) {
                    continue;
                }

                String[] enterpriseValue = enterprise.split(":");
                if (enterpriseValue.length != 2) {
                    continue;
                }

                String[] configValue = enterpriseValue[1].split(",");
                if (configValue.length != 2) {
                    continue;
                }

                try {
                    Long enterpriseId = Long.valueOf(enterpriseValue[0]);
                    Integer starRate = Integer.valueOf(configValue[0]);
                    Integer days = Integer.valueOf(configValue[1]);

                    Map<Integer, Integer> dictionary = new HashMap<>();
                    dictionary.put(starRate, days);
                    keyValuePairs.put(enterpriseId, dictionary);

                } catch (NumberFormatException e) {
                    log.warn("解析分销企业近期订单配置失败, enterprise: {}", enterprise, e);
                    continue;
                }
            }

        } catch (Exception e) {
            log.error("获取分销企业近期订单配置异常", e);
            return null;
        }

        return keyValuePairs.isEmpty() ? null : keyValuePairs;
    }

    /**
     * 分销免费退配置
     * 对应C#: GetDistributionFreeCancelConfig()
     * 配置格式: "enterpriseId1,value1;enterpriseId2,value2"
     * 例如: "1000,10.5;2000,15.0"
     */
    public List<DistributionFreeCancelModel> getDistributionFreeCancelConfig() {
        List<DistributionFreeCancelModel> distributionFreeCancelConfigs = new ArrayList<>();

        String value = getConfigureValue("DistributionFreeCancelConfig");
        if (StrUtil.isEmpty(value)) {
            return distributionFreeCancelConfigs;
        }

        try {
            String[] configs = value.split(";");
            for (String config : configs) {
                if (StrUtil.isEmpty(config)) {
                    continue;
                }

                String[] model = config.split(",");
                if (model.length != 2) {
                    log.warn("分销免费退配置格式错误: {}", config);
                    continue;
                }

                try {
                    DistributionFreeCancelModel distributionFreeCancelModel = new DistributionFreeCancelModel();
                    distributionFreeCancelModel.setEnterpriseId(Long.valueOf(model[0]));
                    distributionFreeCancelModel.setValue(new BigDecimal(model[1]));
                    distributionFreeCancelConfigs.add(distributionFreeCancelModel);

                } catch (NumberFormatException e) {
                    log.warn("解析分销免费退配置失败, config: {}", config, e);
                    continue;
                }
            }

        } catch (Exception e) {
            log.error("获取分销免费退配置异常", e);
        }

        return distributionFreeCancelConfigs;
    }
}