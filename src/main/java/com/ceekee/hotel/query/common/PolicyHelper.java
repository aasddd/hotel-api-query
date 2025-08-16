package com.ceekee.hotel.query.common;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ceekee.hotel.query.dto.room.*;
import com.ceekee.hotel.query.enums.GiftTemplateEnum;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.utils.ConstantDatas;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
public class PolicyHelper {

    /**
     * 构建政策规则信息
     * 改写说明：完全对应C#的BuildPolicyRuleInfos方法逻辑
     */
    public static List<RuleInfo> buildPolicyRuleInfos(RoomTypePolicyInfo policyInfo,
                                                      LocalDateTime arrivalDate, LocalDateTime departureDate) {
        List<RuleInfo> ruleInfos = new ArrayList<>();

        if (policyInfo == null) {
            return ruleInfos;
        }

        // 1. 取消规则信息
        if (StrUtil.isNotEmpty(policyInfo.getCancelRuleDec()) &&
                StrUtil.isNotEmpty(policyInfo.getCancelRulePolicyDec())) {

            RuleInfoDetail cancelRuleDetail = new RuleInfoDetail();
            cancelRuleDetail.setTitle(policyInfo.getCancelRuleDec());
            cancelRuleDetail.setContent(Collections.singletonList(policyInfo.getCancelRulePolicyDec()));

            RuleInfo cancelRuleInfo = new RuleInfo();
            cancelRuleInfo.setHead(policyInfo.getCancelRuleDec());
            cancelRuleInfo.setRuleInfoDetails(List.of(cancelRuleDetail));

            ruleInfos.add(cancelRuleInfo);
        }

        // 2. 即时确认信息
        if (StrUtil.isNotEmpty(policyInfo.getInstantConfirmationDec()) &&
                StrUtil.isNotEmpty(policyInfo.getInstantConfirmationPolicyDec())) {

            RuleInfoDetail instantConfirmDetail = new RuleInfoDetail();
            instantConfirmDetail.setTitle(policyInfo.getInstantConfirmationDec());
            instantConfirmDetail.setContent(Collections.singletonList(policyInfo.getInstantConfirmationPolicyDec()));

            RuleInfo instantConfirmInfo = new RuleInfo();
            instantConfirmInfo.setHead(policyInfo.getInstantConfirmationDec());
            instantConfirmInfo.setRuleInfoDetails(List.of(instantConfirmDetail));

            ruleInfos.add(instantConfirmInfo);
        }

        // 3. 酒店特殊服务信息处理
        if (CollUtil.isNotEmpty(policyInfo.getHotelSpecialServiceList()) &&
                (isQualifiedForSpecialService(policyInfo))) {

            for (HotelSpecialServiceInfo item : policyInfo.getHotelSpecialServiceList()) {
                if (isServiceTimeOverlap(item, arrivalDate, departureDate)) {
                    // 添加到特殊标签
                    policyInfo.getHotelSpecialTags().add(item.getServiceName());

                    // 创建规则信息
                    RuleInfoDetail serviceDetail = new RuleInfoDetail();
                    serviceDetail.setTitle(item.getServiceName());
                    serviceDetail.setContent(new ArrayList<>(Collections.singletonList(item.getUseRules())));

                    // 添加有效期信息
                    String validPeriod = String.format("有效期：%s至%s",
                            item.getStartTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                            item.getEndTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                    serviceDetail.getContent().add(validPeriod);

                    // 处理限制信息
                    String limitStr = buildServiceLimitInfo(item);
                    if (StrUtil.isNotEmpty(limitStr)) {
                        serviceDetail.getContent().add(limitStr);
                    }

                    RuleInfo serviceRuleInfo = new RuleInfo();
                    serviceRuleInfo.setHead(item.getServiceName());
                    serviceRuleInfo.setRuleInfoDetails(List.of(serviceDetail));
                    serviceRuleInfo.setSpecialRule(true);

                    ruleInfos.add(serviceRuleInfo);
                }
            }
        }

        return ruleInfos;
    }

    /**
     * 判断是否符合特殊服务条件
     */
    private static boolean isQualifiedForSpecialService(RoomTypePolicyInfo policyInfo) {
        // 检查是否有协议价或会员价标签
        boolean hasPriceTag = CollUtil.isNotEmpty(policyInfo.getPolicyTags()) &&
                policyInfo.getPolicyTags().stream().anyMatch(tag ->
                        tag.contains("协议价") || tag.contains("会员价"));

        // 检查价格比例
        boolean hasPriceRatio = false;
        if (policyInfo.getSettlePrice() != null && policyInfo.getSettlePrice().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal priceRatio = BigDecimal.valueOf(policyInfo.getSalesPrice())
                    .divide(policyInfo.getSettlePrice(), 4, RoundingMode.HALF_UP);
            hasPriceRatio = priceRatio.compareTo(new BigDecimal("1.03")) > 0;
        }

        return hasPriceTag || hasPriceRatio;
    }

    /**
     * 判断服务时间是否重叠
     */
    private static boolean isServiceTimeOverlap(HotelSpecialServiceInfo item,
                                                LocalDateTime arrivalDate, LocalDateTime departureDate) {
        LocalDateTime serviceStart = item.getStartTime();
        LocalDateTime serviceEnd = item.getEndTime();

        return (serviceStart.isAfter(arrivalDate) && serviceStart.isBefore(departureDate)) ||
                (serviceEnd.isAfter(arrivalDate) && serviceEnd.isBefore(departureDate)) ||
                (serviceStart.isAfter(arrivalDate) && serviceEnd.isBefore(departureDate)) ||
                (serviceStart.isBefore(arrivalDate) && serviceEnd.isAfter(departureDate));
    }

    /**
     * 构建服务限制信息
     */
    private static String buildServiceLimitInfo(HotelSpecialServiceInfo item) {
        StringBuilder limitStr = new StringBuilder();

        // 处理周限制
        if (StrUtil.isNotEmpty(item.getWeekDisableDays())) {
            StringBuilder weekStr = new StringBuilder("每周");
            char[] weekDisable = item.getWeekDisableDays().toCharArray();
            for (int i = 0; i < weekDisable.length; i++) {
                if (weekDisable[i] == '1') {
                    switch (i) {
                        case 0:
                            weekStr.append("一");
                            break;
                        case 1:
                            weekStr.append("二");
                            break;
                        case 2:
                            weekStr.append("三");
                            break;
                        case 3:
                            weekStr.append("四");
                            break;
                        case 4:
                            weekStr.append("五");
                            break;
                        case 5:
                            weekStr.append("六");
                            break;
                        case 6:
                            weekStr.append("日");
                            break;
                    }
                    weekStr.append("、");
                }
            }
            if (!weekStr.toString().equals("每周")) {
                limitStr.append("限制使用：").append(weekStr.toString()).append(";");
            }
        }

        // 处理日期限制
        if (CollUtil.isNotEmpty(item.getDisableDateList()) && item.getDisableDateList().size() > 1) {
            // 获取第一个和最后一个禁用日期的开始时间
            String startDate = item.getDisableDateList().get(0).getStartTime()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            String endDate = item.getDisableDateList().get(item.getDisableDateList().size() - 1).getStartTime()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            String limitDate = String.format("%s至%s", startDate, endDate);

            if (limitStr.length() == 0) {
                limitStr.append("限制使用：").append(limitDate);
            } else {
                limitStr.append("以及").append(limitDate);
            }
        }
        return limitStr.toString();
    }

    /**
     * 根据平均卖价和平均结算价的加价比例，计算每天的价格
     *
     * @param policyInfo         政策信息
     * @param newPrice           平均卖价
     * @param ignoreSupplierType 是否忽略供应商：默认false，走指定供应商逻辑
     * @return 每日价格列表
     */
    private static List<PriceDaily> setDailyPrice(RoomTypePolicyInfo policyInfo, int newPrice, boolean ignoreSupplierType) {
        if (policyInfo == null || CollUtil.isEmpty(policyInfo.getPriceDailys())) {
            return null;
        }

        int totalPrice = newPrice * policyInfo.getPriceDailys().size();
        List<PriceDaily> priceDailys = policyInfo.getPriceDailys();
        int priceDailyCount = policyInfo.getPriceDailys().size();

        if (priceDailyCount == 0) {
            return null;
        }

        // 检查供应商类型
        if (ConstantDatas.SUPPLIER_TYPES_FOR_DAILY_PRICE.contains(SupplierTypeEnum.valueOf(policyInfo.getSupplierType()))
                || ignoreSupplierType) {
            try {
                // 处理BigDecimal类型的settlePrice
                BigDecimal settlePriceBd = policyInfo.getSettlePrice();
                if (settlePriceBd == null || settlePriceBd.compareTo(BigDecimal.ZERO) <= 0) {
                    // 如果结算价格无效，直接设置为新价格
                    priceDailys.forEach(price -> price.setSalesPrice(newPrice));
                    return priceDailys;
                }

                BigDecimal newPriceBd = BigDecimal.valueOf(newPrice);
                BigDecimal addPriceRatio = newPriceBd.subtract(settlePriceBd)
                        .divide(settlePriceBd, 10, RoundingMode.HALF_UP);

                // 计算每天的基础价格（基于原始SettlePrice和价格差异比例）
                List<Integer> basePrices = new ArrayList<>();
                int totalBasePrice = 0;

                for (int i = 0; i < priceDailyCount; i++) {
                    PriceDaily priceDaily = priceDailys.get(i);
                    if (priceDaily != null) {
                        int basePrice = newPrice;
                        BigDecimal dailySettlePrice = priceDaily.getSettlePrice();
                        if (dailySettlePrice != null && dailySettlePrice.compareTo(BigDecimal.ZERO) > 0) {
                            BigDecimal settlePriceByRate = dailySettlePrice
                                    .multiply(BigDecimal.ONE.add(addPriceRatio))
                                    .setScale(2, RoundingMode.HALF_UP);
                            basePrice = settlePriceByRate.setScale(0, RoundingMode.CEILING).intValue();
                        }
                        basePrices.add(basePrice);
                        totalBasePrice += basePrice;
                    }
                }

                // 如果总基础价格已经等于总预算，则直接分配基础价格
                if (totalBasePrice == totalPrice) {
                    for (int i = 0; i < priceDailyCount; i++) {
                        PriceDaily priceDaily = priceDailys.get(i);
                        BigDecimal dailySettlePrice = priceDaily.getSettlePrice();
                        if (dailySettlePrice != null && dailySettlePrice.compareTo(BigDecimal.ZERO) > 0) {
                            priceDaily.setSalesPrice(basePrices.get(i));
                        }
                    }
                    return priceDailys; // 分配完成，无需进一步处理
                }

                // totalBasePrice > totalPrice 分配每日价格
                if (totalBasePrice > totalPrice) {
                    BigDecimal adjustmentRatio = BigDecimal.valueOf(totalPrice)
                            .divide(BigDecimal.valueOf(totalBasePrice), 10, RoundingMode.HALF_UP);

                    for (int i = 0; i < priceDailyCount; i++) {
                        PriceDaily priceDaily = priceDailys.get(i);
                        BigDecimal dailySettlePrice = priceDaily.getSettlePrice();
                        if (dailySettlePrice != null && dailySettlePrice.compareTo(BigDecimal.ZERO) > 0) {
                            int adjustedPrice = BigDecimal.valueOf(basePrices.get(i))
                                    .multiply(adjustmentRatio)
                                    .setScale(0, RoundingMode.DOWN)
                                    .intValue();
                            priceDaily.setSalesPrice(adjustedPrice);
                        }
                    }

                    // 调整最后一个 PriceDaily 的 SalesPrice 以确保总和等于 totalPrice
                    PriceDaily lastPriceDaily = priceDailys.get(priceDailyCount - 1);
                    BigDecimal lastDailySettlePrice = lastPriceDaily.getSettlePrice();
                    if (lastDailySettlePrice != null && lastDailySettlePrice.compareTo(BigDecimal.ZERO) > 0) {
                        // 计算剩余需要分配的金额
                        int currentTotal = priceDailys.stream()
                                .limit(priceDailyCount - 1)
                                .mapToInt(PriceDaily::getSalesPrice)
                                .sum();
                        int remainingAmount = totalPrice - currentTotal;
                        lastPriceDaily.setSalesPrice(remainingAmount);
                    }
                }

                // totalBasePrice < totalPrice 分配每日价格
                if (totalBasePrice < totalPrice) {
                    int remainingBudget = totalPrice - totalBasePrice;
                    int averageAddition = remainingBudget / priceDailyCount;
                    int remainder = remainingBudget % priceDailyCount; // 处理不能整除的情况

                    for (int i = 0; i < priceDailyCount; i++) {
                        PriceDaily priceDaily = priceDailys.get(i);
                        BigDecimal dailySettlePrice = priceDaily.getSettlePrice();
                        if (dailySettlePrice != null && dailySettlePrice.compareTo(BigDecimal.ZERO) > 0) {
                            int finalPrice = basePrices.get(i) + averageAddition;
                            if (i < remainder) { // 分配剩余的余数
                                finalPrice++;
                            }
                            priceDaily.setSalesPrice(finalPrice);
                        }
                    }
                }

            } catch (Exception e) {
                log.error("SetDailyPrice error", e);
                // 可以添加更详细的日志记录
                Map<String, Object> errorInfo = new HashMap<>();
                errorInfo.put("error", e.getMessage());
                errorInfo.put("policyInfo", policyInfo);
                errorInfo.put("newPrice", newPrice);
                log.error("SetDailyPrice error details: {}", errorInfo);
            }
        } else {
            // 如果不满足条件，将所有日期的销售价格设置为新价格
            priceDailys.forEach(price -> price.setSalesPrice(newPrice));
        }

        return priceDailys;
    }

    // 重载方法，提供默认参数
    public static List<PriceDaily> setDailyPrice(RoomTypePolicyInfo policyInfo, int newPrice) {
        return setDailyPrice(policyInfo, newPrice, false);
    }

    public static boolean isGiftPolicy(RoomTypePolicyInfo policyInfo) {

        if (StrUtil.isBlank(policyInfo.getGifts())) {
            return false;
        }
        if (policyInfo.getGifts().equals("[]")) {
            return false;
        }
        ObjectMapper objectMapper = new ObjectMapper();

        List < GiftModel > gifts = null;
        try {
            gifts = objectMapper.readValue(policyInfo.getGifts(), new TypeReference<>(){});
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        if (gifts == null || gifts.isEmpty()) {
            return false;
        }

        return gifts.stream()
                .anyMatch(p -> p.getGiftTemplate() != null &&
                        p.getGiftTemplate().equals(GiftTemplateEnum.WINE_SCENERY.getValue()) &&
                        StrUtil.isNotBlank(p.getAdultMax()) &&
                        StrUtil.isNotBlank(p.getSpoiName()));
    }

}
