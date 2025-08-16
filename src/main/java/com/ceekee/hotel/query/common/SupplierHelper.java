package com.ceekee.hotel.query.common;

import cn.hutool.core.util.StrUtil;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.room.RoomTypePolicyInfo;
import com.ceekee.hotel.query.enums.HotelOrderTypeEnum;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.enums.UnifiedPriceTypeEnum;
import com.ceekee.hotel.query.utils.ConstantDatas;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public class SupplierHelper {

    private static final Map<Integer, String> SPECIAL_SUPPLIER_ABBR_MAP = new HashMap<>();
    static {
        SPECIAL_SUPPLIER_ABBR_MAP.put(SupplierTypeEnum.CTRIP.getValue(), "X");
        SPECIAL_SUPPLIER_ABBR_MAP.put(SupplierTypeEnum.RE_ZEN.getValue(), "LC");
        SPECIAL_SUPPLIER_ABBR_MAP.put(SupplierTypeEnum.YING_LV.getValue(), "YL");
        SPECIAL_SUPPLIER_ABBR_MAP.put(SupplierTypeEnum.TI_TAN.getValue(), "HSJL");
    }

    /**
     * 获取供应商名称缩写
     * 对应C#的GetSupplierAbbr方法
     */
    public static String getSupplierAbbr(Integer supplierType) {
        if (supplierType == null) {
            return "";
        }

        // 先从特殊字典中查找
        String abbr = SPECIAL_SUPPLIER_ABBR_MAP.get(supplierType);

        if (StrUtil.isEmpty(abbr)) {
            // 如果没找到，使用正则匹配大写字母和数字
            SupplierTypeEnum supplierEnum = SupplierTypeEnum.valueOf(supplierType);
            if (supplierEnum != null) {
                String supplierName = supplierEnum.name();
                // 匹配大写字母和数字
                Pattern pattern = Pattern.compile("[A-Z0-9]");
                Matcher matcher = pattern.matcher(supplierName);
                StringBuilder matchResult = new StringBuilder();

                while (matcher.find()) {
                    matchResult.append(matcher.group());
                }

                if (matchResult.length() == 0) {
                    return supplierName;
                }
                abbr = matchResult.toString();
            }
        }

        return StrUtil.isEmpty(abbr) ? "" : abbr;
    }


    public static boolean checkIsNotSelfTrust(RoomTypePolicyInfo currentRoomTypePolicyInfoRes) {
        HotelOrderTypeEnum orderType = HotelOrderTypeEnum.OFF_LINE_ORDER;

        if (currentRoomTypePolicyInfoRes.isRealHostedPrice()) {
            orderType = HotelOrderTypeEnum.TRUST_ORDER;
        }

        switch (SupplierTypeEnum.valueOf(currentRoomTypePolicyInfoRes.getSupplierType())) {
            case HUA_ZHU:
            {
                try {
                    if (StrUtil.isNotEmpty(currentRoomTypePolicyInfoRes.getOrderParams())) {
                        ObjectMapper objectMapper = new ObjectMapper();
                        HzOrderParamsModel orderParams = objectMapper.readValue(currentRoomTypePolicyInfoRes.getOrderParams(), HzOrderParamsModel.class);
                        if (orderParams != null && StrUtil.isNotEmpty(orderParams.getCardNo())) {
                            // 不是分销卡号，也不是会员单，套卡不会有会员价
                            if (!ConstantDatas.HUAZHU_DISTRIBUTION_CARD.contains(orderParams.getCardNo()) &&
                                    !orderParams.getIsSupplierMemberPrice()) {
                                if (orderType != HotelOrderTypeEnum.TRUST_ORDER) {
                                    return true;
                                }
                            }
                        }
                    }
                } catch (Exception ex) {
                    log.warn("解析华住订单参数异常: {}", ex.getMessage());
                }
            }
            break;
            case RU_JIA:
            {
                try {
                    if (StrUtil.isNotEmpty(currentRoomTypePolicyInfoRes.getOrderParams())) {
                        ObjectMapper objectMapper = new ObjectMapper();
                        RuJiaOrderParamsModel orderParams = objectMapper.readValue(currentRoomTypePolicyInfoRes.getOrderParams(), RuJiaOrderParamsModel.class);
                        if (orderParams != null && StrUtil.isNotEmpty(orderParams.getContractNo())) {
                            if (orderType != HotelOrderTypeEnum.TRUST_ORDER) {
                                return true;
                            }
                        }
                    }
                } catch (Exception ex) {
                    log.warn("解析如家订单参数异常: {}", ex.getMessage());
                }
            }
            break;
            case JIN_JIANG:
            case JIN_JIANG_TRAVEL:
            {
                try {
                    if (StrUtil.isNotEmpty(currentRoomTypePolicyInfoRes.getOrderParams())) {
                        ObjectMapper objectMapper = new ObjectMapper();
                        JinJiangOrderParamsModel orderParams = objectMapper.readValue(currentRoomTypePolicyInfoRes.getOrderParams(), JinJiangOrderParamsModel.class);
                        if (orderParams != null && StrUtil.isNotEmpty(orderParams.getAppId())) {
                            if (orderType != HotelOrderTypeEnum.TRUST_ORDER) {
                                return true;
                            }
                        }
                    }
                } catch (Exception ex) {
                    log.warn("解析锦江订单参数异常: {}", ex.getMessage());
                }
            }
            break;
            case DONG_CHENG:
            {
                try {
                    if (StrUtil.isNotEmpty(currentRoomTypePolicyInfoRes.getOrderParams())) {
                        ObjectMapper objectMapper = new ObjectMapper();
                        DongChengOrderParamsModel orderParams = objectMapper.readValue(currentRoomTypePolicyInfoRes.getOrderParams(), DongChengOrderParamsModel.class);
                        if (orderParams != null && StrUtil.isNotEmpty(orderParams.getCardNo())) {
                            if (!orderParams.getIsSigned()) {
                                if (orderType != HotelOrderTypeEnum.TRUST_ORDER) {
                                    return true;
                                }
                            }
                        }
                    }
                } catch (Exception ex) {
                    log.warn("解析东呈订单参数异常: {}", ex.getMessage());
                }
            }
            break;
            case YA_DUO:
            {
                try {
                    if (StrUtil.isNotEmpty(currentRoomTypePolicyInfoRes.getOrderParams())) {
                        ObjectMapper objectMapper = new ObjectMapper();
                        YaDuoOrderParamsModel orderParams = objectMapper.readValue(currentRoomTypePolicyInfoRes.getOrderParams(), YaDuoOrderParamsModel.class);
                        if (orderParams != null && StrUtil.isNotEmpty(orderParams.getCardNo())) {
                            if (orderType != HotelOrderTypeEnum.TRUST_ORDER) {
                                return true;
                            }
                        }
                    }
                } catch (Exception ex) {
                    log.warn("解析亚朵订单参数异常: {}", ex.getMessage());
                }
            }
            break;
            default:
                if (!currentRoomTypePolicyInfoRes.isRealHostedPrice() &&
                        Objects.equals(currentRoomTypePolicyInfoRes.getUnifiedPriceType(), UnifiedPriceTypeEnum.TRUST_PRICE.getValue())) {
                    return true;
                }
                break;
        }

        return false;
    }
}
