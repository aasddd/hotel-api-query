package com.ceekee.hotel.query.utils;

import com.ceekee.hotel.query.enums.BreakfastEnum;
import com.ceekee.hotel.query.enums.CancelRuleEnum;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 政策ID生成器第2版本
 */
@Component
public class PolicyIdGeneratorV2 {

    private static final String SEPARATOR = ":";
    private static final int VERSION = 2;

    /**
     * 生成政策ID
     */
    public static void generatePolicyId(PolicyIdGenerator concreteGenerator) {
        // 构建布尔标志枚举
        int boolValue = 0;

        if (concreteGenerator.getIsMemberPriceApi() != null && concreteGenerator.getIsMemberPriceApi()) {
            boolValue |= PolicyIdGenerator.BoolItemEnum.MEMBER_PRICE_API.getValue();
        }
        if (concreteGenerator.getIsSigned() != null && concreteGenerator.getIsSigned()) {
            boolValue |= PolicyIdGenerator.BoolItemEnum.SIGNED.getValue();
        }
        if (concreteGenerator.getIsRealMemberPrice() != null && concreteGenerator.getIsRealMemberPrice()) {
            boolValue |= PolicyIdGenerator.BoolItemEnum.REAL_MEMBER_PRICE.getValue();
        }
        if (concreteGenerator.getIsTrustPriceSet() != null && concreteGenerator.getIsTrustPriceSet()) {
            boolValue |= PolicyIdGenerator.BoolItemEnum.TRUST_PRICE_SET.getValue();
        }

        // 长短政策通用的构成部分
        List<String> commonItems = Arrays.asList(
                String.valueOf(boolValue),
                String.valueOf(concreteGenerator.getBreakfastType() != null ? concreteGenerator.getBreakfastType().hashCode() : 0),
                String.valueOf(concreteGenerator.getCancelRuleType() != null ? concreteGenerator.getCancelRuleType().hashCode() : 0)
        );

        // 生成长政策id（V2版本在V1基础上增加了SupplierHotelCode）
        List<String> longPolicyItems = new ArrayList<>();
        longPolicyItems.add(concreteGenerator.getSupplierHotelCode() != null ? concreteGenerator.getSupplierHotelCode() : "");
        longPolicyItems.add(concreteGenerator.getRoomId() != null ? concreteGenerator.getRoomId() : "");
        longPolicyItems.add(concreteGenerator.getRateCode() != null ? concreteGenerator.getRateCode() : "");
        longPolicyItems.addAll(commonItems);

        StringBuilder longPolicyIdBuilder = new StringBuilder();
        longPolicyIdBuilder.append(VERSION)
                .append(SEPARATOR)
                .append(concreteGenerator.getSupplierType().hashCode())
                .append("$$")
                .append(String.join(SEPARATOR, longPolicyItems));

        if (concreteGenerator.getInvoiceModel() != null) {
            longPolicyIdBuilder.append(SEPARATOR).append(concreteGenerator.getInvoiceModel());
        }

        concreteGenerator.setLongPolicyId(longPolicyIdBuilder.toString());

        // 生成短政策id
        String encryptedLongPolicyId = MD5EncryptUtil.md5Encrypt(concreteGenerator.getLongPolicyId());

        List<String> shortPolicyItems = new ArrayList<>();
        shortPolicyItems.add(encryptedLongPolicyId);
        shortPolicyItems.addAll(commonItems);

        String shortPolicyIdBuilder = VERSION +
                SEPARATOR +
                concreteGenerator.getSupplierType().hashCode() +
                "$$" +
                String.join(SEPARATOR, shortPolicyItems);

        concreteGenerator.setShortPolicyId(shortPolicyIdBuilder);
    }

    /**
     * 政策解析第2版本
     */
    public static void resolvePolicyId(PolicyIdGenerator concreteGenerator) {
        if (concreteGenerator.getSummaryPartsOfPolicyId().size() < 2) {
            return;
        }

        String[] middlePartItems = concreteGenerator.getSummaryPartsOfPolicyId().get(1).split(SEPARATOR, -1);

        if (StringUtils.hasText(concreteGenerator.getShortPolicyId())) {
            // 解析短政策id

            if (middlePartItems.length > 1) {
                // 解析标志枚举
                concreteGenerator.resolveFlagEnum(middlePartItems[1]);
            }

            if (middlePartItems.length > 2) {
                // 解析早餐
                try {
                    int breakfastValue = Integer.parseInt(middlePartItems[2]);
                    BreakfastEnum breakfastType = BreakfastEnum.valueOf(breakfastValue);
                    concreteGenerator.setBreakfastType(breakfastType);
                } catch (NumberFormatException e) {
                    // 处理解析异常
                }
            }

            if (middlePartItems.length > 3) {
                // 解析取消规则
                try {
                    int cancelValue = Integer.parseInt(middlePartItems[3]);
                    CancelRuleEnum cancelType = CancelRuleEnum.valueOf(cancelValue);
                    concreteGenerator.setCancelRuleType(cancelType);
                } catch (NumberFormatException e) {
                    // 处理解析异常
                }
            }

            // 解析复制政策信息
            if (concreteGenerator.getSummaryPartsOfPolicyId().size() >= 3) {
                // 取最后一个，因为有的政策被复制了两次
                String lastPart = concreteGenerator.getSummaryPartsOfPolicyId()
                        .get(concreteGenerator.getSummaryPartsOfPolicyId().size() - 1);
                String[] copiedPolicyPartItems = lastPart.split(SEPARATOR, -1);

                if (copiedPolicyPartItems.length > 1) {
                    // 解析早餐
                    try {
                        int breakfastValue = Integer.parseInt(copiedPolicyPartItems[1]);
                        BreakfastEnum breakfastType = BreakfastEnum.valueOf(breakfastValue);
                        concreteGenerator.setBreakfastType(breakfastType);
                    } catch (NumberFormatException e) {
                        // 处理解析异常
                    }
                }

                if (middlePartItems.length > 2) {
                    // 解析取消规则
                    try {
                        int cancelValue = Integer.parseInt(middlePartItems[2]);
                        CancelRuleEnum cancelType = CancelRuleEnum.valueOf(cancelValue);
                        concreteGenerator.setCancelRuleType(cancelType);
                    } catch (NumberFormatException e) {
                        // 处理解析异常
                    }
                }
            }
        } else {
            // 解析长政策id（V2版本比V1版本多了SupplierHotelCode字段）

            if (middlePartItems.length > 0) {
                concreteGenerator.setSupplierHotelCode(middlePartItems[0]);
            }

            if (middlePartItems.length > 1) {
                concreteGenerator.setRoomId(middlePartItems[1]);
            }

            if (middlePartItems.length > 2) {
                concreteGenerator.setRateCode(middlePartItems[2]);
            }

            if (middlePartItems.length > 3) {
                // 解析标志枚举
                concreteGenerator.resolveFlagEnum(middlePartItems[3]);
            }

            if (middlePartItems.length > 4) {
                // 解析早餐
                try {
                    int breakfastValue = Integer.parseInt(middlePartItems[4]);
                    BreakfastEnum breakfastType = BreakfastEnum.valueOf(breakfastValue);
                    concreteGenerator.setBreakfastType(breakfastType);
                } catch (NumberFormatException e) {
                    // 处理解析异常
                }
            }

            if (middlePartItems.length > 5) {
                // 解析取消规则
                try {
                    int cancelValue = Integer.parseInt(middlePartItems[5]);
                    CancelRuleEnum cancelType = CancelRuleEnum.valueOf(cancelValue);
                    concreteGenerator.setCancelRuleType(cancelType);
                } catch (NumberFormatException e) {
                    // 处理解析异常
                }
            }
        }
    }
}