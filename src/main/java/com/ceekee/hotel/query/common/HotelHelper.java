package com.ceekee.hotel.query.common;


import cn.hutool.core.util.StrUtil;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.enums.HasWindowEnum;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 酒店助手类
 */
public class HotelHelper {


    /**
     * 检查日期是否在本地搜索范围内
     */
    public static boolean isSearchLocalInDays(LocalDate checkInDate, LocalDate checkOutDate,int searchLocalInDays) {
        LocalDate minDate = LocalDate.now();
        LocalDate maxDate = minDate.plusDays(searchLocalInDays);
        return !checkInDate.isBefore(minDate) && !checkOutDate.isAfter(maxDate);
    }

    /**
     * 获取今日剩余秒数
     */
    public static int getTodayLeftSeconds() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endOfDay = now.toLocalDate().atTime(23, 59, 59);
        return (int) ChronoUnit.SECONDS.between(now, endOfDay);
    }

    /**
     * 替换房型图片地址
     * 改写说明：完全对应C#的ConvertRoomImg方法
     *
     * @param srcImgUrl 原图片URL
     * @param supplierType 供应商类型
     * @param isDistribution 是否分销
     * @return 转换后的图片URL
     */
    public static String convertRoomImg(String srcImgUrl, Integer supplierType, boolean isDistribution) {
        if (StrUtil.isNotBlank(srcImgUrl)) {
            if (isDistribution) {
                String domainStr = getRoomImgDomain(srcImgUrl);
                if (StrUtil.isNotEmpty(domainStr) && !domainStr.contains("ceekee.com")) {

                    // 判断供应商类型
                    if (isProcessableSupplierType(supplierType)) {
                        // 遍历供应商域名映射
                        for (Map.Entry<String, SupplierTypeEnum> entry : SUPPLIER_DOMAIN.entrySet()) {
                            if (domainStr.contains(entry.getKey())) {
                                return srcImgUrl.replace(domainStr,
                                        String.format("https://hotelimg.ceekee.com/%d/", entry.getValue().getValue()));
                            }
                        }
                        return srcImgUrl;
                    } else {
                        return srcImgUrl;
                    }
                }
            }
            return srcImgUrl;
        }
        return "";
    }

    /**
     * 构建床型和面积描述
     * 改写说明：对应C#的BuildBedAndAreaDesc方法，移除翻译逻辑
     *
     * @param roomType 房型信息
     * @return 床型和面积描述
     */
    public static String buildBedAndAreaDesc(RoomTypeInfoDto roomType) {
        StringBuilder bedAndAreaDesc = new StringBuilder();

        // 床型
        if (StrUtil.isNotEmpty(roomType.getBedType())) {
            bedAndAreaDesc.append(roomType.getBedType());
        }

        // 床宽
        if (StrUtil.isNotEmpty(roomType.getBedWidth())) {
            bedAndAreaDesc.append(" ").append(roomType.getBedWidth());
        }

        // 房间面积
        if (StrUtil.isNotEmpty(roomType.getRoomArea())) {
            bedAndAreaDesc.append(" ").append(roomType.getRoomArea());
        }

        return bedAndAreaDesc.toString();
    }


    /**
     * 构建窗户楼层人数描述
     * 改写说明：对应C#的BuildWindowAndFloorPeoplesDesc方法，移除翻译逻辑
     *
     * @param roomType 房型信息
     * @return 窗户楼层人数描述
     */
    public static String buildWindowAndFloorPeoplesDesc(RoomTypeInfoDto roomType) {
        StringBuilder windowAndFloorPeoplesDesc = new StringBuilder();

        // 窗户类型
        if (roomType.getHasWindowEnum() != null) {
            windowAndFloorPeoplesDesc.append(roomType.getHasWindowEnum());
        }

        // 楼层
        if (StrUtil.isNotEmpty(roomType.getFloor())) {
            String floor = roomType.getFloor();
            // 移除末尾的"层"字符（如果有）
            if (floor.endsWith("层")) {
                floor = floor.substring(0, floor.length() - 1);
            }
            windowAndFloorPeoplesDesc.append(" ").append(floor).append("层");
        }

        // 可住人数
        if (roomType.getLiveNum() != null) {
            windowAndFloorPeoplesDesc.append(" 可住").append(roomType.getLiveNum()).append("人");
        }

        return windowAndFloorPeoplesDesc.toString();
    }

    /**
     * 获取图片域名
     * 改写说明：完全对应C#的GetRoomImgDomain方法，使用正则表达式
     */
    private static String getRoomImgDomain(String srcImgUrl) {
        if (StrUtil.isNotBlank(srcImgUrl)) {
            Pattern pattern = Pattern.compile("(http|https)://([^/]+)/");
            Matcher matcher = pattern.matcher(srcImgUrl);
            if (matcher.find()) {
                return matcher.group();
            }
        }
        return "";
    }

    /**
     * 判断是否为可处理的供应商类型
     */
    private static boolean isProcessableSupplierType(Integer supplierType) {
        return Objects.equals(supplierType, SupplierTypeEnum.MEI_TUAN.getValue()) ||
                Objects.equals(supplierType, SupplierTypeEnum.SHEN_JIE_LV.getValue()) ||
                Objects.equals(supplierType, SupplierTypeEnum.TONG_CHENG.getValue()) ||
                Objects.equals(supplierType, SupplierTypeEnum.NEW_FEI_ZHU.getValue()) ||
                Objects.equals(supplierType, SupplierTypeEnum.GANG_JIE_LV.getValue()) ||
                Objects.equals(supplierType, SupplierTypeEnum.YING_LV.getValue());
    }

    /**
     * 供应商域名映射
     * 改写说明：完全对应C#的SupplierDomain字典
     */
    private static final Map<String, SupplierTypeEnum> SUPPLIER_DOMAIN = Collections.unmodifiableMap(
            new HashMap<String, SupplierTypeEnum>() {{
                // 注释掉的是C#中被注释的部分
                //put("openservice.ctrip", SupplierTypeEnum.CTRIP);
                //put("bestwehotel", SupplierTypeEnum.JIN_JIANG);
                //put("homeinns", SupplierTypeEnum.RU_JIA);
                //put("yaduo", SupplierTypeEnum.YA_DUO);
                //put("ethank", SupplierTypeEnum.SUN_MEI);
                //put("huazhu", SupplierTypeEnum.HUA_ZHU);
                put("meituan", SupplierTypeEnum.MEI_TUAN);
                //put("rezenhotels", SupplierTypeEnum.RE_ZEN);
                //put("fangcang", SupplierTypeEnum.TI_TAN);
                put("iladmin", SupplierTypeEnum.SHEN_JIE_LV);
                //put("dossen", SupplierTypeEnum.DONG_CHENG);
                //put("qiantaohotel", SupplierTypeEnum.QIAN_TAO);
                put("elong.com", SupplierTypeEnum.TONG_CHENG);
                put("elongstatic", SupplierTypeEnum.TONG_CHENG);
                put("yingdtrip", SupplierTypeEnum.YING_LV);
                put("dingfangyi", SupplierTypeEnum.GANG_JIE_LV);
                put("taobao", SupplierTypeEnum.NEW_FEI_ZHU);
                put("alicdn.com", SupplierTypeEnum.NEW_FEI_ZHU);
            }}
    );
}