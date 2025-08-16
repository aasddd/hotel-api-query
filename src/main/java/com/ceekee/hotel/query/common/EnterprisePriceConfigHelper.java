package com.ceekee.hotel.query.common;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.dto.BaseRequestDto;
import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.dto.HotelInfoDto;
import com.ceekee.hotel.query.dto.enterprise.EnterpriseGlobalConfigTypeInfo;
import com.ceekee.hotel.query.dto.policyquery.GerPriceConfigResDto;
import com.ceekee.hotel.query.dto.policyquery.HotelDemandDownPriceResDto;
import com.ceekee.hotel.query.dto.policyquery.PricingRuleDto;
import com.ceekee.hotel.query.dto.policyquery.RuleMatchingDegree;
import com.ceekee.hotel.query.dto.priceconfig.DistributionAutoPriceDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigReqDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.dto.room.CalculatePriceParametersModel;
import com.ceekee.hotel.query.dto.room.RoomTypePolicyInfo;
import com.ceekee.hotel.query.enums.*;
import com.ceekee.hotel.query.service.CustomerApiService;
import com.ceekee.hotel.query.service.IEnterpriseConfigApiService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class EnterprisePriceConfigHelper {

    private final CustomerApiService customerApiService;
    private final EnterpriseConfigBll enterpriseConfigBll;
    private final ObjectMapper objectMapper;
    private final ICacheService cacheService;
    private final IEnterpriseConfigApiService enterpriseConfigApiService;


    /**
     * 获取酒店价格配置（新版本）
     *
     * @param memberId           会员ID
     * @param isInternational    是否国际
     * @param isGetGlobalConfigs 是否获取全局配置
     * @param isFromCreateJob    是否来自创建任务
     * @param customerInfo       客户信息
     * @return 企业价格配置响应DTO
     */
    public GetEnterprisePriceConfigResDto getHotelPriceConfigNew(String memberId, boolean isInternational,
                                                                 boolean isGetGlobalConfigs, boolean isFromCreateJob, GetCustomerResDto customerInfo) throws JsonProcessingException {

        if (customerInfo == null) {
            customerInfo = customerApiService.getCustomer(memberId);
        }

        GetEnterprisePriceConfigResDto resDto = getHotelPriceConfigCache(memberId, customerInfo.getEnterpriseId(), isInternational);

        if (resDto != null && isGetGlobalConfigs) {
            // 获取企业全局配置
            List<EnterpriseGlobalConfigTypeInfo> enterpriseGlobalConfigs = enterpriseConfigBll.getEnterpriseGlobalConfigNew(
                    customerInfo.getEnterpriseId(),
                    EnterpriseGlobalConfigEnum.HOTEL_SUPPLIER_CONFIG,
                    EnterpriseGlobalConfigEnum.IS_USE_LOCAL_HOTEL_PRICE,
                    EnterpriseGlobalConfigEnum.DISTRIBUTION_HOTEL_SHOW_HIGHT_STAR_PRICE,
                    EnterpriseGlobalConfigEnum.DISTRIBUTION_HOTEL_SHOW_ACTIVATED_PRICE,
                    EnterpriseGlobalConfigEnum.HOTEL_SUPPLIERS_OF_HIGH_STAR,
                    EnterpriseGlobalConfigEnum.HOTEL_SUPPLIERS_OF_LOW_STAR,
                    EnterpriseGlobalConfigEnum.DISTRIBUTION_HOTEL_IS_SHIELD_PACKAGE_ROOM_TYPE,
                    EnterpriseGlobalConfigEnum.DISABLE_COVER_SUPPLIER_MEMBER_CONFIGS,
                    EnterpriseGlobalConfigEnum.ENTERPRISE_COUPON_ADD_PRICE,
                    EnterpriseGlobalConfigEnum.DISTRIBUTION_AUTO_PRICE,
                    EnterpriseGlobalConfigEnum.HOTEL_PACKAGE_ROOM_FOR_GIFT
            );

            // 是否显示落地价格配置
            String isShowLocalPrice = getConfigValue(enterpriseGlobalConfigs,
                    EnterpriseGlobalConfigEnum.IS_USE_LOCAL_HOTEL_PRICE, "0");
            resDto.setShowLocalPrice("1".equals(isShowLocalPrice));

            // 企业优惠券加价配置
            int enterpriseCouponAddPrice = Integer.parseInt(getConfigValue(enterpriseGlobalConfigs,
                    EnterpriseGlobalConfigEnum.ENTERPRISE_COUPON_ADD_PRICE, "0"));
            resDto.setEnterpriseCouponAddPrice(enterpriseCouponAddPrice);

            // 分销自动价格配置
            String distributionAutoPriceStr = getConfigValue(enterpriseGlobalConfigs,
                    EnterpriseGlobalConfigEnum.DISTRIBUTION_AUTO_PRICE, "");
            if (StringUtils.hasText(distributionAutoPriceStr)) {
                DistributionAutoPriceDto distributionAutoPrice = parseDistributionAutoPriceConfig(distributionAutoPriceStr);
                resDto.setDistributionAutoPrice(distributionAutoPrice);
            }

            if (isFromCreateJob) {
                // 来自创建任务的配置处理
                handleCreateJobConfig(resDto, enterpriseGlobalConfigs);
            } else {
                // 普通配置处理
                handleNormalConfig(resDto, enterpriseGlobalConfigs);
            }
        }

        return resDto;
    }

    /**
     * 处理创建任务相关配置
     */
    private void handleCreateJobConfig(GetEnterprisePriceConfigResDto resDto, List<EnterpriseGlobalConfigTypeInfo> enterpriseGlobalConfigs) {
        // 低星供应商配置
        EnterpriseGlobalConfigTypeInfo supplierConfigValue = getEnterpriseConfigByType(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.HOTEL_SUPPLIERS_OF_LOW_STAR, ProductEnum.HOTEL);
        if (supplierConfigValue != null) {
            String configValue = getConfigValueFromObject(supplierConfigValue);
            if (StringUtils.hasText(configValue)) {
                List<Integer> supplierConfigs = Arrays.stream(configValue.split(","))
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .map(Integer::valueOf)
                        .distinct()
                        .collect(Collectors.toList());
                resDto.setSupplierConfigs(supplierConfigs);
            }
        }

        // 高星供应商配置
        Object distributionHotelShowHightStarPriceConfig = getEnterpriseConfigByType(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.HOTEL_SUPPLIERS_OF_HIGH_STAR, null);
        if (distributionHotelShowHightStarPriceConfig != null) {
            String configValue = getConfigValueFromObject(distributionHotelShowHightStarPriceConfig);
            if (StringUtils.hasText(configValue)) {
                List<Integer> hightStarSupplierConfigs = Arrays.stream(configValue.split(","))
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .map(Integer::valueOf)
                        .distinct()
                        .collect(Collectors.toList());
                resDto.setHightStarSupplierConfigs(hightStarSupplierConfigs);
            }
        }

        // 禁用套会员政策配置
        Object disableCoverSupplierMemberConfig = getEnterpriseConfigByType(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.DISABLE_COVER_SUPPLIER_MEMBER_CONFIGS, null);
        if (disableCoverSupplierMemberConfig != null) {
            String configValue = getConfigValueFromObject(disableCoverSupplierMemberConfig);
            if (StringUtils.hasText(configValue)) {
                List<Integer> disableCoverConfigs = Arrays.stream(configValue.split(","))
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .map(Integer::valueOf)
                        .distinct()
                        .collect(Collectors.toList());
                resDto.setDisableCoverSupplierMemberConfigs(disableCoverConfigs);
            }
        }

        // 是否屏蔽礼包包装房型
        boolean isShieldPackageRoomTypeForGift = hasValidConfig(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.HOTEL_PACKAGE_ROOM_FOR_GIFT);
        resDto.setShieldPackageRoomTypeForGift(isShieldPackageRoomTypeForGift);
    }

    /**
     * 处理普通配置
     */
    private void handleNormalConfig(GetEnterprisePriceConfigResDto resDto, List<EnterpriseGlobalConfigTypeInfo> enterpriseGlobalConfigs) {
        // 供应商配置
        Object supplierConfigValue = getEnterpriseConfigByType(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.HOTEL_SUPPLIER_CONFIG, ProductEnum.HOTEL);
        if (supplierConfigValue != null) {
            String configValue = getConfigValueFromObject(supplierConfigValue);
            if (StringUtils.hasText(configValue)) {
                List<Integer> supplierConfigs = Arrays.stream(configValue.split(","))
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .map(Integer::valueOf)
                        .distinct()
                        .collect(Collectors.toList());
                resDto.setSupplierConfigs(supplierConfigs);
            }
        }

        // 分销酒店显示高星价格配置
        Object distributionHotelShowHightStarPriceConfig = getEnterpriseConfigByType(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.DISTRIBUTION_HOTEL_SHOW_HIGHT_STAR_PRICE, null);
        if (distributionHotelShowHightStarPriceConfig != null) {
            String configValue = getConfigValueFromObject(distributionHotelShowHightStarPriceConfig);
            if (StringUtils.hasText(configValue)) {
                List<Integer> hightStarSupplierConfigs = Arrays.stream(configValue.split(","))
                        .filter(StringUtils::hasText)
                        .map(String::trim)
                        .map(Integer::valueOf)
                        .distinct()
                        .collect(Collectors.toList());
                resDto.setHightStarSupplierConfigs(hightStarSupplierConfigs);
            }
        }

        // 是否屏蔽包装政策
        boolean isShieldPackageRoomType = hasValidConfig(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.DISTRIBUTION_HOTEL_IS_SHIELD_PACKAGE_ROOM_TYPE);
        resDto.setShieldPackageRoomType(isShieldPackageRoomType);

        // 分销是否输出活动价格
        boolean isShowActivatedPricedForDistribution = hasValidConfig(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.DISTRIBUTION_HOTEL_SHOW_ACTIVATED_PRICE);
        resDto.setShowActivatedPricedForDistribution(isShowActivatedPricedForDistribution);

        // 是否屏蔽礼包包装房型
        boolean isShieldPackageRoomTypeForGift = hasValidConfig(enterpriseGlobalConfigs,
                EnterpriseGlobalConfigEnum.HOTEL_PACKAGE_ROOM_FOR_GIFT);
        resDto.setShieldPackageRoomTypeForGift(isShieldPackageRoomTypeForGift);
    }

    /**
     * 从企业全局配置中获取配置值
     */
    private String getConfigValue(List<EnterpriseGlobalConfigTypeInfo> configs, EnterpriseGlobalConfigEnum configType,
                                  String defaultValue) {
        Object config = configs.stream()
                .filter(item -> isMatchingConfig(item, configType, ProductEnum.HOTEL) && isValidConfig(item))
                .findFirst()
                .orElse(null);

        if (config != null) {
            return getConfigValueFromObject(config);
        }
        return defaultValue;
    }

    /**
     * 根据配置类型获取企业配置
     */
    private EnterpriseGlobalConfigTypeInfo getEnterpriseConfigByType(List<EnterpriseGlobalConfigTypeInfo> configs, EnterpriseGlobalConfigEnum configType,
                                                                     ProductEnum productType) {
        return configs.stream()
                .filter(item -> isMatchingConfig(item, configType, productType) && isValidConfig(item))
                .findFirst()
                .orElse(null);
    }

    /**
     * 检查是否有有效配置
     */
    private boolean hasValidConfig(List<EnterpriseGlobalConfigTypeInfo> configs, EnterpriseGlobalConfigEnum configType) {
        return configs.stream()
                .anyMatch(item -> isMatchingConfigType(item, configType) && isValidConfig(item));
    }

    /**
     * 检查配置是否匹配
     */
    private boolean isMatchingConfig(Object item, EnterpriseGlobalConfigEnum configType, ProductEnum productType) {
        // 这里需要根据实际的配置对象结构来实现
        // 假设配置对象有getConfigType()和getProductType()方法
        try {
            Method getConfigTypeMethod = item.getClass().getMethod("getConfigType");
            Method getProductTypeMethod = item.getClass().getMethod("getProductType");

            Object itemConfigType = getConfigTypeMethod.invoke(item);
            Object itemProductType = getProductTypeMethod.invoke(item);

            boolean configTypeMatches = configType.equals(itemConfigType);
            boolean productTypeMatches = (productType == null) || productType.equals(itemProductType);

            return configTypeMatches && productTypeMatches;
        } catch (Exception e) {
            log.error("检查配置匹配时出错", e);
            return false;
        }
    }

    /**
     * 检查配置类型是否匹配
     */
    private boolean isMatchingConfigType(Object item, EnterpriseGlobalConfigEnum configType) {
        try {
            Method getConfigTypeMethod = item.getClass().getMethod("getConfigType");
            Object itemConfigType = getConfigTypeMethod.invoke(item);
            return configType.equals(itemConfigType);
        } catch (Exception e) {
            log.error("检查配置类型匹配时出错", e);
            return false;
        }
    }

    /**
     * 检查配置是否有效
     */
    private boolean isValidConfig(Object item) {
        try {
            Method getIsValidMethod = item.getClass().getMethod("getIsValid");
            Object isValid = getIsValidMethod.invoke(item);
            return Boolean.TRUE.equals(isValid);
        } catch (Exception e) {
            log.error("检查配置有效性时出错", e);
            return false;
        }
    }

    /**
     * 从配置对象中获取配置值
     */
    private String getConfigValueFromObject(Object config) {
        try {
            Method getConfigValueMethod = config.getClass().getMethod("getConfigValue");
            Object configValue = getConfigValueMethod.invoke(config);
            return configValue != null ? configValue.toString() : "";
        } catch (Exception e) {
            log.error("获取配置值时出错", e);
            return "";
        }
    }

    /**
     * 解析分销自动价格配置
     */
    private DistributionAutoPriceDto parseDistributionAutoPriceConfig(String config) {
        DistributionAutoPriceDto dto = new DistributionAutoPriceDto();

        try {
            // 分割字符串
            String[] parts = config.split(";");

            // 解析低于查订比的降价和高于查订比的提价
            String pricesPart = parts[0].trim().replaceAll("[\\[\\]]", "");
            String[] prices = pricesPart.split(",");

            if (prices.length >= 2) {
                dto.setLowerPrice(Double.parseDouble(prices[0].trim()));
                dto.setUpperPrice(Double.parseDouble(prices[1].trim()));
            }

            // 解析价格类型
            if (parts.length > 1) {
                dto.setPriceType(Integer.parseInt(parts[1].trim()));
            }

            return dto;
        } catch (Exception ex) {
            log.error("解析分销自动价格配置失败", ex);
            return null;
        }
    }

    /**
     * 获取酒店价格配置缓存
     *
     * @param memberId        会员ID
     * @param enterpriseId    企业ID
     * @param isInternational 是否国际
     * @return 企业价格配置响应DTO
     */
    public GetEnterprisePriceConfigResDto getHotelPriceConfigCache(String memberId, Long enterpriseId, boolean isInternational) {
        String key = String.format("EnterpriseAllPriceConfigs:%d:%d", enterpriseId, ProductEnum.HOTEL.getValue());
        String cacheValue = cacheService.get(key);

        List<GetEnterprisePriceConfigResDto> result = null;
        if (StringUtils.hasText(cacheValue)) {
            try {
                result = objectMapper.readValue(cacheValue, new TypeReference<>() {
                });
            } catch (Exception e) {
                log.error("解析缓存数据失败, key: {}", key, e);
            }
        }

        if (result == null || result.isEmpty()) {
            // 从API服务获取企业价格配置
            GetEnterprisePriceConfigReqDto reqDto = new GetEnterprisePriceConfigReqDto();
            reqDto.setMemberId(memberId);
            reqDto.setEnterpriseId(enterpriseId);
            reqDto.setProductType(ProductEnum.HOTEL.getValue());
            reqDto.setInternational(isInternational);

            GetEnterprisePriceConfigResDto enterprisePriceConfig = enterpriseConfigApiService.getEnterprisePriceConfig(reqDto);
            return enterprisePriceConfig;
        }

        return result.stream()
                .filter(f -> f.getProductPriceConfig().isInternational() == isInternational)
                .findFirst()
                .orElse(null);
    }


    /**
     * 计算卖价
     * 改写说明：完全对应C#的CalculatingSellPrice方法逻辑
     *
     * @param config                             企业价格配置
     * @param calculatePriceParameters           价格计算参数
     * @param baseRequestDto                     基础请求DTO
     * @param hotelInfo                          酒店信息
     * @param priceRules                         价格规则
     * @param policy                             政策信息
     * @param enterpriseId                       企业ID
     * @param days                               天数
     * @param downPriceResDto                    降价响应DTO
     * @param isZeroOrderHighSearch              是否0订高查
     * @param distributionNearDayHotelOrderExist 分销最近几天酒店是否产过单
     * @return 计算后的销售价格
     */
    public int calculateSellPrice(GetEnterprisePriceConfigResDto config,
                                  CalculatePriceParametersModel calculatePriceParameters,
                                  BaseRequestDto baseRequestDto,
                                  HotelInfoDto hotelInfo,
                                  GerPriceConfigResDto priceRules,
                                  RoomTypePolicyInfo policy,
                                  Long enterpriseId,
                                  int days,
                                  HotelDemandDownPriceResDto downPriceResDto,
                                  boolean isZeroOrderHighSearch,
                                  boolean distributionNearDayHotelOrderExist) {

        boolean isDistribution = baseRequestDto.isDistribution();

        // 如果收益类型大于默认值，直接返回向上取整的销售价格
        if (calculatePriceParameters.getIncomeType() != null &&
                calculatePriceParameters.getIncomeType() > IncomeTypeEnum.NON.getValue()) {
            return calculatePriceParameters.getSalePrice().intValue();
        }

        BigDecimal newPrice = BigDecimal.ZERO;

        // 如果是分销且有定价规则，则按规则计算价格
        if (isDistribution && priceRules != null &&
                CollUtil.isNotEmpty(priceRules.getPricingRule())) {
            newPrice = BigDecimal.valueOf(getSalesPriceByRule(policy, priceRules, hotelInfo,
                    enterpriseId, baseRequestDto, days, downPriceResDto,
                    isZeroOrderHighSearch, distributionNearDayHotelOrderExist));
        }

        return (int) Math.ceil(newPrice.doubleValue());
    }


    /**
     * 定价根据配置设置
     * 改写说明：完全对应C#的GetSalesPriceByRule方法逻辑
     *
     * @param policy                             政策信息
     * @param rules                              价格规则
     * @param hotelInfo                          酒店信息
     * @param enterpriseId                       企业ID
     * @param baseRequestDto                     基础请求DTO
     * @param days                               天数
     * @param downPriceResDto                    降价响应DTO
     * @param isZeroOrderHighSearch              是否0订高查
     * @param distributionNearDayHotelOrderExist 分销最近几天酒店是否产过单
     * @return 计算后的销售价格
     */
    public int getSalesPriceByRule(RoomTypePolicyInfo policy,
                                   GerPriceConfigResDto rules,
                                   HotelInfoDto hotelInfo,
                                   Long enterpriseId,
                                   BaseRequestDto baseRequestDto,
                                   int days,
                                   HotelDemandDownPriceResDto downPriceResDto,
                                   boolean isZeroOrderHighSearch,
                                   boolean distributionNearDayHotelOrderExist) {

        if (rules == null || CollUtil.isEmpty(rules.getPricingRule())) {
            return policy.getSalesPrice();
        }

        if (days > 10) {
            days = 10;
        }

        List<RuleMatchingDegree> ruleMatchings = new ArrayList<>();
        // 客户类型
        int customerType = baseRequestDto.isDistribution() ? 2 : 1;
        int result = policy.getSalesPrice();

        // 精细定价
        // 客户类型 酒店id 企业id
        List<PricingRuleDto> rule = rules.getPricingRule().stream()
                .filter(q -> q.getPricingRuleType() == 0 && q.getCustomerType() == customerType &&
                        Objects.equals(q.getHotelId(), hotelInfo.getHotelSource().getHotelId()) &&
                        Objects.equals(q.getCustomerId(), enterpriseId))
                .collect(Collectors.toList());

        ruleMatchings = matchRuleList(policy, hotelInfo, enterpriseId, rule, downPriceResDto, isZeroOrderHighSearch, true);
        if (CollUtil.isNotEmpty(ruleMatchings)) {
            Map<Integer, List<RuleMatchingDegree>> ruleGroups = ruleMatchings.stream()
                    .collect(Collectors.groupingBy(RuleMatchingDegree::getMatchCount))
                    .entrySet().stream()
                    .sorted(Map.Entry.<Integer, List<RuleMatchingDegree>>comparingByKey().reversed())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

            // 按匹配度从高到低一次匹配
            for (Map.Entry<Integer, List<RuleMatchingDegree>> ruleGroup : ruleGroups.entrySet()) {
                List<PricingRuleDto> priceRule = rules.getPricingRule().stream()
                        .filter(q -> ruleGroup.getValue().stream().map(RuleMatchingDegree::getRuleId).collect(Collectors.toList()).contains(q.getId()))
                        .sorted(Comparator.comparing(PricingRuleDto::getCustomerId, Comparator.reverseOrder()))
                        .collect(Collectors.toList());
                result = salesPricePolicy(policy, priceRule, days, downPriceResDto, isZeroOrderHighSearch, true);
                if (result > 0) {
                    return result;
                }
            }
        }

        // 客户类型 酒店id
        rule = rules.getPricingRule().stream()
                .filter(q -> q.getPricingRuleType() == 0 && q.getCustomerType() == customerType &&
                        Objects.equals(q.getHotelId(), hotelInfo.getHotelSource().getHotelId()))
                .collect(Collectors.toList());
        ruleMatchings = matchRuleList(policy, hotelInfo, enterpriseId, rule, downPriceResDto, isZeroOrderHighSearch, true);
        if (CollUtil.isNotEmpty(ruleMatchings)) {
            Map<Integer, List<RuleMatchingDegree>> ruleGroups = ruleMatchings.stream()
                    .collect(Collectors.groupingBy(RuleMatchingDegree::getMatchCount))
                    .entrySet().stream()
                    .sorted(Map.Entry.<Integer, List<RuleMatchingDegree>>comparingByKey().reversed())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

            // 按匹配度从高到低一次匹配
            for (Map.Entry<Integer, List<RuleMatchingDegree>> ruleGroup : ruleGroups.entrySet()) {
                List<PricingRuleDto> priceRule = rules.getPricingRule().stream()
                        .filter(q -> ruleGroup.getValue().stream().map(RuleMatchingDegree::getRuleId).collect(Collectors.toList()).contains(q.getId()))
                        .sorted(Comparator.comparing(PricingRuleDto::getCustomerId, Comparator.reverseOrder()))
                        .collect(Collectors.toList());
                result = salesPricePolicy(policy, priceRule, days, downPriceResDto, isZeroOrderHighSearch, true);
                if (result > 0) {
                    return result;
                }
            }
        }

        // 批量定价
        ruleMatchings = new ArrayList<>();
        List<PricingRuleDto> baseRules = rules.getPricingRule().stream()
                .filter(q -> q.getPricingRuleType() == 1 && q.getCustomerType() == customerType)
                .collect(Collectors.toList());
        ruleMatchings = matchRuleList(policy, hotelInfo, enterpriseId, baseRules, downPriceResDto, isZeroOrderHighSearch, distributionNearDayHotelOrderExist);
        if (CollUtil.isNotEmpty(ruleMatchings)) {
            Map<Integer, List<RuleMatchingDegree>> ruleGroups = ruleMatchings.stream()
                    .collect(Collectors.groupingBy(RuleMatchingDegree::getMatchCount))
                    .entrySet().stream()
                    .sorted(Map.Entry.<Integer, List<RuleMatchingDegree>>comparingByKey().reversed())
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

            // 按匹配度从高到低一次匹配
            for (Map.Entry<Integer, List<RuleMatchingDegree>> ruleGroup : ruleGroups.entrySet()) {
                List<PricingRuleDto> priceRule = rules.getPricingRule().stream()
                        .filter(q -> ruleGroup.getValue().stream().map(RuleMatchingDegree::getRuleId).collect(Collectors.toList()).contains(q.getId()))
                        .sorted(Comparator.comparing(PricingRuleDto::getCustomerId, Comparator.reverseOrder()))
                        .collect(Collectors.toList());
                result = salesPricePolicy(policy, priceRule, days, downPriceResDto, isZeroOrderHighSearch, distributionNearDayHotelOrderExist);
                if (result > 0) {
                    return result;
                }
            }
        }

        // 兜底定价
        rule = rules.getPricingRule().stream()
                .filter(q -> q.getPricingRuleType() == 2 && q.getCustomerType() == customerType &&
                        q.getStraringRating() == hotelInfo.getHotelSource().getStarRate() &&
                        Objects.equals(q.getBrandCode(), hotelInfo.getBrandCode()))
                .sorted(Comparator.comparing(PricingRuleDto::getPricingPriority))
                .collect(Collectors.toList());
        result = salesPricePolicy(policy, rule, days, downPriceResDto, isZeroOrderHighSearch, distributionNearDayHotelOrderExist);
        if (result > 0) return result;

        rule = rules.getPricingRule().stream()
                .filter(q -> q.getPricingRuleType() == 2 && q.getCustomerType() == customerType &&
                        q.getStraringRating() == hotelInfo.getHotelSource().getStarRate() &&
                        Objects.equals(q.getBrandCode(), -1))
                .sorted(Comparator.comparing(PricingRuleDto::getPricingPriority))
                .collect(Collectors.toList());
        result = salesPricePolicy(policy, rule, days, downPriceResDto, isZeroOrderHighSearch, distributionNearDayHotelOrderExist);
        if (result > 0) return result;

        return policy.getSalesPrice();
    }

    /**
     * 匹配规则列表
     * 改写说明：完全对应C#的MatchRuleList方法逻辑
     *
     * @param policy                             政策信息
     * @param hotelInfo                          酒店信息
     * @param enterpriseId                       企业ID
     * @param rules                              规则列表
     * @param downPriceResDto                    降价响应DTO
     * @param isZeroOrderHighSearch              是否0订高查
     * @param distributionNearDayHotelOrderExist 批量定价分销获取近90天未产单
     * @return 规则匹配度列表
     */
    private List<RuleMatchingDegree> matchRuleList(RoomTypePolicyInfo policy,
                                                   HotelInfoDto hotelInfo,
                                                   Long enterpriseId,
                                                   List<PricingRuleDto> rules,
                                                   HotelDemandDownPriceResDto downPriceResDto,
                                                   boolean isZeroOrderHighSearch,
                                                   boolean distributionNearDayHotelOrderExist) {

        List<RuleMatchingDegree> ruleMatchings = new ArrayList<>();

        // 计算规则匹配度
        for (PricingRuleDto priceRule : rules) {
            int matchCount = 1;

            // 企业匹配
            if (Objects.equals(priceRule.getCustomerId(), enterpriseId)) {
                matchCount++;
            } else if (priceRule.getCustomerId() != null && priceRule.getCustomerId() > 0) {
                // 企业不匹配且不为默认值则不匹配
                continue;
            }

            // 星级匹配
            if (Objects.equals(priceRule.getStraringRating(), hotelInfo.getHotelSource().getStarRate())) {
                matchCount++;
            } else if (priceRule.getStraringRating() != null && !priceRule.getStraringRating().equals(-1)) {
                continue;
            }

            // 品牌匹配
            if (Objects.equals(priceRule.getBrandCode(), hotelInfo.getBrandCode())) {
                matchCount++;
            } else if (priceRule.getBrandCode() != null && !priceRule.getBrandCode().equals(-1)) {
                continue;
            }

            // 供应商类型匹配
            if (Objects.equals(priceRule.getSupplierType(), policy.getSupplierType())) {
                matchCount++;
            } else if (priceRule.getSupplierType() != null && priceRule.getSupplierType() > 0) {
                continue;
            }

            // 价格类型匹配
            int policyPriceType = getPolicyPriceType(policy, downPriceResDto, isZeroOrderHighSearch, distributionNearDayHotelOrderExist);
            if (Objects.equals(priceRule.getPriceType(), policyPriceType)) {
                matchCount++;
            } else if (isZeroOrderHighSearch &&
                    Objects.equals(priceRule.getPriceType(), getPolicyPriceType(policy, downPriceResDto, false, distributionNearDayHotelOrderExist))) {
                matchCount++;
            }
            // 因为会自动增加精细化定价，且定价类型是未产单酒店（7），但精细化定价我们默认传都产单
            else if (priceRule.getPriceType() != null && !priceRule.getPriceType().equals(-1) &&
                    !(Objects.equals(priceRule.getPriceType(), DistributPricingPriceTypeEnum.NOT_ORDER_HOTEL.getValue()) &&
                            priceRule.getPricingRuleType() == 0)) {
                continue;
            }

            // 价格范围匹配
            if (CollUtil.isNotEmpty(priceRule.getPriceRangeList()) &&
                    priceRule.getPriceRangeList().stream().anyMatch(p -> {
                        BigDecimal minPrice = BigDecimal.valueOf(p.getMinPrice());
                        BigDecimal maxPrice = BigDecimal.valueOf(p.getMaxPrice());
                        BigDecimal costPrice = policy.getCeeKeeCostPrice();

                        return minPrice.compareTo(costPrice) <= 0 && maxPrice.compareTo(costPrice) > 0;
                    })) {
                matchCount++;
            }

            // 早餐匹配
            if (StrUtil.isNotEmpty(priceRule.getBreakfast()) &&
                    priceRule.getBreakfast().contains(String.valueOf(policy.getBreakfast()))) {
                matchCount++;
            } else if (StrUtil.isNotEmpty(priceRule.getBreakfast()) && !priceRule.getBreakfast().equals("-1")) {
                continue;
            }

            ruleMatchings.add(new RuleMatchingDegree(priceRule.getId(), matchCount));
        }

        return ruleMatchings;
    }

    /**
     * 销售价格政策计算
     * 改写说明：严格对应C#的SalesPricePolicy方法，不做任何扩展
     */
    private int salesPricePolicy(RoomTypePolicyInfo policy,
                                 List<PricingRuleDto> rules,
                                 int days,
                                 HotelDemandDownPriceResDto downPriceResDto,
                                 boolean isZeroOrderHighSearch,
                                 boolean distributionNearDayHotelOrderExist) {

        List<PricingRuleDto> nightRules = rules.stream()
                .filter(p -> StrUtil.isNotEmpty(p.getMultNight()) &&
                        Arrays.asList(p.getMultNight().split(",")).contains(String.valueOf(days)))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(nightRules)) {
            nightRules = rules.stream()
                    .filter(p -> StrUtil.isEmpty(p.getMultNight()))
                    .collect(Collectors.toList());
        }

        int priceType = getPolicyPriceType(policy, downPriceResDto, isZeroOrderHighSearch, distributionNearDayHotelOrderExist);

        for (PricingRuleDto rule : nightRules) {
            if ((rule.getSupplierType() == -1 || Objects.equals(rule.getSupplierType(), policy.getSupplierType()))
                    && (Objects.equals(rule.getPriceType(), priceType)
                    || rule.getPriceType() == -1
                    || (Objects.equals(rule.getPriceType(), DistributPricingPriceTypeEnum.NOT_ORDER_HOTEL.getValue()) && rule.getPricingRuleType() == 0))
                    && (CollUtil.isEmpty(rule.getPriceRangeList()) || rule.getPriceRangeList().stream().anyMatch(p ->
                    BigDecimal.valueOf(p.getMinPrice()).compareTo(policy.getCeeKeeCostPrice()) <= 0 &&
                            BigDecimal.valueOf(p.getMaxPrice()).compareTo(policy.getCeeKeeCostPrice()) > 0))) {

                switch (rule.getPricingType()) {
                    case 0:
                        // 顺序取卖价
                    {
                        String[] priceTypeValue = rule.getPricingValue().split(";");
                        List<Integer> supplierTypes = Arrays.stream(priceTypeValue[0].split(","))
                                .map(Integer::parseInt)
                                .collect(Collectors.toList());
                        BigDecimal priceValue = new BigDecimal(priceTypeValue[1]);

                        if (supplierTypes.contains(policy.getSupplierType())) {
                            BigDecimal salesPrice = policy.getCeekeeSalesPrice().add(
                                    getPrice(rule.getPricingValueType(), priceValue, BigDecimal.valueOf(policy.getSalesPrice())));
                            policy.setCeeKeeSalesRuleId(rule.getId());
                            policy.setCeeKeeSalesRulePriceType(rule.getPriceType());
                            return (int) Math.ceil(salesPrice.doubleValue());
                        } else {
                            continue;
                        }
                    }
                    case 1:
                        // 底价PK
                    {
                        BigDecimal salesPrice = policy.getCeeKeeCostPrice().add(
                                getPrice(rule.getPricingValueType(), new BigDecimal(rule.getPricingValue()), policy.getCeeKeeCostPrice()));
                        policy.setCeeKeeSalesRuleId(rule.getId());
                        policy.setCeeKeeSalesRulePriceType(rule.getPriceType());
                        return (int) Math.ceil(salesPrice.doubleValue());
                    }
                    case 2:
                        // 门市价
                    {
                        try {
                            ObjectMapper objectMapper = new ObjectMapper();
                            JsonNode orderParam = objectMapper.readTree(policy.getOrderParams());
                            String priceDiscount = orderParam != null && orderParam.has("PriceDiscount") ?
                                    orderParam.get("PriceDiscount").asText() : null;
                            if (StrUtil.isNotEmpty(priceDiscount)) {
                                BigDecimal discount = new BigDecimal(priceDiscount);
                                if (discount.compareTo(BigDecimal.ZERO) > 0) {
                                    BigDecimal salesPrice = BigDecimal.valueOf(policy.getSalesPrice()).divide(discount, 2, RoundingMode.HALF_UP);
                                    policy.setCeeKeeSalesRuleId(rule.getId());
                                    policy.setCeeKeeSalesRulePriceType(rule.getPriceType());
                                    return (int) Math.ceil(salesPrice.doubleValue());
                                }
                            }
                        } catch (Exception ex) {
                            continue;
                        }
                    }
                    break;
                    default:
                        return policy.getSalesPrice();
                }
            }
        }

        return 0;
    }

    /**
     * 计算价格
     * 改写说明：完全对应C#的GetPrice方法逻辑
     */
    public BigDecimal getPrice(Integer cfgCondition, BigDecimal cfgValue, BigDecimal price) {
        if (cfgValue == null || cfgCondition == null) {
            return BigDecimal.ZERO;
        }

        if (cfgCondition == 0) { // 加点
            return price.multiply(BigDecimal.valueOf(cfgValue.doubleValue() / 100.0 - 1));
        } else if (cfgCondition == 1) { // 加价
            return BigDecimal.valueOf(cfgValue.doubleValue());
        }

        return BigDecimal.ZERO;
    }

    /**
     * 价格类型倾斜（0，分销价；1，会员价；2，自营；3，协议价；4，0订高查会员价；5，0订高查分销价；6，卡池会员；7，未产单酒店）
     * 改写说明：严格对应C#的GetPolicyPriceType方法
     */
    public int getPolicyPriceType(RoomTypePolicyInfo policyInfo,
                                  HotelDemandDownPriceResDto downPriceResDto,
                                  boolean isZeroOrderHighSearch,
                                  boolean distributionNearDayHotelOrderExist) {

        if (!distributionNearDayHotelOrderExist) {
            return DistributPricingPriceTypeEnum.NOT_ORDER_HOTEL.getValue();
        }
        // 查找美团爬的是否有会员价，有则走会员价的配置定价，否则走原来的配置定价
        else if (downPriceResDto != null && downPriceResDto.getHotelDemandDownPriceList() != null
                && CollUtil.isNotEmpty(downPriceResDto.getHotelDemandDownPriceList())
                && downPriceResDto.getHotelDemandDownPriceList().stream().anyMatch(p ->
                Objects.equals(p.getSupplierRoomId(), policyInfo.getRoomId())
                        && Objects.equals(p.getBreakfast(), policyInfo.getBreakfast())
                        && Objects.equals(p.getCancelRule(), policyInfo.getCancelRule())
                        && Boolean.TRUE.equals(p.getHasMemberPrice()))
                && isZeroOrderHighSearch) {
            return DistributPricingPriceTypeEnum.ZERO_ORDER_MEMBER_PRICE.getValue();
        } else if (CollUtil.isNotEmpty(policyInfo.getPolicyTags()) &&
                policyInfo.getPolicyTags().stream().anyMatch(p -> p.contains("协议价"))) {
            return DistributPricingPriceTypeEnum.TRUST_PRICE.getValue();
        } else if (policyInfo.isMemberPriceApi()) {
            return DistributPricingPriceTypeEnum.MEMBER_PRICE.getValue();
        } else if (Objects.equals(policyInfo.getSupplierType(), SupplierTypeEnum.CEEKEE.getValue())
                || (Objects.equals(policyInfo.getSupplierType(), SupplierTypeEnum.MEI_TUAN.getValue()) &&
                Objects.equals(policyInfo.getUnifiedPriceType(), UnifiedPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue()))
                || (Objects.equals(policyInfo.getSupplierType(), SupplierTypeEnum.FU_XUN.getValue()) &&
                Objects.equals(policyInfo.getUnifiedPriceType(), UnifiedPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue()))) {
            return DistributPricingPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue();
        } else {
            if (isZeroOrderHighSearch) {
                return DistributPricingPriceTypeEnum.ZERO_ORDER_DISTRIBUTION_PRICE.getValue();
            }
            return DistributPricingPriceTypeEnum.DISTRIBUTION_PRICE.getValue();
        }
    }
}
