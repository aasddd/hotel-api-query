package com.ceekee.hotel.query.utils;

import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import org.springframework.util.StringUtils;

/**
 * 政策ID生成器第0版本
 */
public class PolicyIdGeneratorV0 {

    private static final String SEPARATOR = ":";

    /**
     * 生成政策ID
     */
    public static void generatePolicyId(PolicyIdGenerator concreteGenerator) {
        // 生成长政策ID
        StringBuilder longPolicyIdBuilder = new StringBuilder();
        longPolicyIdBuilder.append(concreteGenerator.getSupplierType().hashCode())
                .append("$$")
                .append(concreteGenerator.getSupplierHotelCode())
                .append(SEPARATOR)
                .append(concreteGenerator.getRoomId())
                .append(SEPARATOR)
                .append(concreteGenerator.getRateCode())
                .append(SEPARATOR)
                .append(concreteGenerator.getIsMemberPriceApi() != null && concreteGenerator.getIsMemberPriceApi() ? 1 : 0)
                .append(SEPARATOR)
                .append(concreteGenerator.getIsSigned() != null && concreteGenerator.getIsSigned() ? 1 : 0)
                .append(SEPARATOR)
                .append(concreteGenerator.getIsRealMemberPrice() != null && concreteGenerator.getIsRealMemberPrice() ? 1 : 0)
                .append(SEPARATOR)
                .append(concreteGenerator.getIsTrustPriceSet() != null && concreteGenerator.getIsTrustPriceSet() ? 1 : 0)
                .append(SEPARATOR)
                .append(concreteGenerator.getBreakfastType() != null ? concreteGenerator.getBreakfastType().hashCode() : 0);

        if (concreteGenerator.getInvoiceModel() != null) {
            longPolicyIdBuilder.append(SEPARATOR).append(concreteGenerator.getInvoiceModel());
        }

        concreteGenerator.setLongPolicyId(longPolicyIdBuilder.toString());

        // 生成短政策ID
        concreteGenerator.setShortPolicyId(generateShortPolicyId(concreteGenerator));
    }

    /**
     * 生成短政策ID
     */
    private static String generateShortPolicyId(PolicyIdGenerator concreteGenerator) {
        String newStr = MD5EncryptUtil.md5Encrypt(concreteGenerator.getLongPolicyId());

        return concreteGenerator.getSupplierType().hashCode() +
                "$$" +
                "1" +
                SEPARATOR +
                concreteGenerator.getSupplierHotelCode() +
                SEPARATOR +
                newStr +
                SEPARATOR +
                (concreteGenerator.getIsMemberPriceApi() != null ? concreteGenerator.getIsMemberPriceApi().hashCode() : 0) +
                SEPARATOR +
                (concreteGenerator.getIsSigned() != null ? concreteGenerator.getIsSigned().hashCode() : 0) +
                SEPARATOR +
                (concreteGenerator.getIsRealMemberPrice() != null ? concreteGenerator.getIsRealMemberPrice().hashCode() : 0) +
                SEPARATOR +
                (concreteGenerator.getIsTrustPriceSet() != null ? concreteGenerator.getIsTrustPriceSet().hashCode() : 0);
    }

    /**
     * 政策解析第0版本
     */
    public static void resolvePolicyId(PolicyIdGenerator concreteGenerator) {
        String tempPolicyId = StringUtils.hasText(concreteGenerator.getShortPolicyId())
                ? concreteGenerator.getShortPolicyId()
                : concreteGenerator.getLongPolicyId();

        // 去除第一部分剩下的部分
        int dollarIndex = tempPolicyId.indexOf("$$");
        if (dollarIndex != -1) {
            tempPolicyId = tempPolicyId.substring(dollarIndex + 2);
        }

        // 处理复制政策标识
        String keyWord = "_PC_";
        int index = tempPolicyId.indexOf(keyWord);
        if (index != -1) {
            tempPolicyId = tempPolicyId.substring(0, index);
        }
        tempPolicyId = tempPolicyId.replace(keyWord, "");

        String[] policyIdList = tempPolicyId.split(SEPARATOR, -1);

        if (policyIdList.length > 0) {
            boolean isShortPolicyId = "1".equals(policyIdList[0]);

            if (isShortPolicyId) {
                // 短政策id解析
                if (policyIdList.length > 3) {
                    concreteGenerator.setIsMemberPriceApi("1".equals(policyIdList[3]));
                }
                if (policyIdList.length > 4) {
                    concreteGenerator.setIsSigned("1".equals(policyIdList[4]));
                }
                if (policyIdList.length > 5) {
                    concreteGenerator.setIsRealMemberPrice("1".equals(policyIdList[5]));
                }
                if (policyIdList.length > 6) {
                    concreteGenerator.setIsTrustPriceSet("1".equals(policyIdList[6]));
                }
            } else if (policyIdList.length >= 5) {
                // 长政策id解析
                concreteGenerator.setSupplierHotelCode(policyIdList[0]);
                concreteGenerator.setRoomId(policyIdList[1]);
                concreteGenerator.setRateCode(policyIdList[2]);
                concreteGenerator.setIsMemberPriceApi("1".equals(policyIdList[3]));
                concreteGenerator.setIsSigned("1".equals(policyIdList[4]));

                if (policyIdList.length == 5) {
                    // 如果只有5个字段，IsRealMemberPrice = IsMemberPriceApi
                    concreteGenerator.setIsRealMemberPrice(concreteGenerator.getIsMemberPriceApi());
                } else {
                    concreteGenerator.setIsRealMemberPrice("1".equals(policyIdList[5]));
                }

                if (policyIdList.length > 6) {
                    concreteGenerator.setIsTrustPriceSet("1".equals(policyIdList[6]));
                }
            }
        }
    }

    /**
     * 解析国际酒店政策ID
     */
    public static void resolveInternationalPolicyId(PolicyIdGenerator concreteGenerator) {
        String tempPolicyId = StringUtils.hasText(concreteGenerator.getShortPolicyId())
                ? concreteGenerator.getShortPolicyId()
                : concreteGenerator.getLongPolicyId();

        // 去除第一部分剩下的部分
        int dollarIndex = tempPolicyId.indexOf("$$");
        if (dollarIndex != -1) {
            tempPolicyId = tempPolicyId.substring(dollarIndex + 2);
        }

        String[] policyIdList = tempPolicyId.split("::");

        if (policyIdList.length > 1) {
            try {
                int supplierTypeValue = Integer.parseInt(policyIdList[1]);
                concreteGenerator.setSupplierType(SupplierTypeEnum.valueOf(supplierTypeValue));
            } catch (NumberFormatException e) {
                // 处理解析异常
            }
        }

        if (policyIdList.length > 2) {
            concreteGenerator.setSupplierHotelCode(policyIdList[2]);
        }

        if (policyIdList.length > 3) {
            concreteGenerator.setRoomId(policyIdList[3]);
        }

        if (policyIdList.length > 4) {
            concreteGenerator.setRateCode(policyIdList[4]);
        }

        if (policyIdList.length > 5) {
            concreteGenerator.setIsPackage("true".equals(policyIdList[5]));
        }
    }
}