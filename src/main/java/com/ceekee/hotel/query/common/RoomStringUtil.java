package com.ceekee.hotel.query.common;

import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.enums.HasWindowEnum;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RoomStringUtil {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyMMdd");
    public static final DateTimeFormatter FULL_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Pattern IMG_DOMAIN_PATTERN = Pattern.compile("(http|https)://([^/]+)/");

    /** 构建床型描述 */
    public static String buildBedDesc(String bedDesc) {
        if ("大床/双床".equals(bedDesc) || "双床/大床".equals(bedDesc)) {
            return "大/双床";
        }
        if ("双床|大床".equals(bedDesc)) {
            return "大+双床";
        }
        return bedDesc;
    }

    /** 获取图片地址的域名 */
    public static String getRoomImgDomain(String srcImgUrl) {
        if (!StringUtils.hasText(srcImgUrl)) {
            return "";
        }
        Matcher matcher = IMG_DOMAIN_PATTERN.matcher(srcImgUrl);
        return matcher.find() ? matcher.group() : "";
    }

    /** 构建房间面积描述 */
    public static String buildRoomAreaDesc(String roomAreaDesc) {
        if (roomAreaDesc == null) {
            return "";
        }
        if (roomAreaDesc.contains("m²") || roomAreaDesc.contains("㎡")) {
            return roomAreaDesc.replace("m²", "").replace("㎡", "") + "㎡";
        }
        return roomAreaDesc;
    }

    /** 构建床型和面积描述 */
    public static String buildBedAndAreaDesc(RoomTypeInfoDto roomType) {
        String bedAndAreaDesc = roomType.getBedType();
        if (StringUtils.hasText(roomType.getBedWidth())) {
            bedAndAreaDesc += " " + roomType.getBedWidth();
        }
        if (StringUtils.hasText(roomType.getRoomArea())) {
            bedAndAreaDesc += " " + roomType.getRoomArea();
        }
        return bedAndAreaDesc;
    }

    /** 构建窗型和楼层人数描述 */
    public static String buildWindowAndFloorPeoplesDesc(RoomTypeInfoDto roomType) {
        String windowAndFloorPeoplesDesc = HasWindowEnum.valueOf(roomType.getHasWindowEnum()).getDescription();
        if (StringUtils.hasText(roomType.getFloor())) {
            String floor = roomType.getFloor().replaceAll("层$", "");
            windowAndFloorPeoplesDesc += " " + floor + "层";
        }
        windowAndFloorPeoplesDesc += " 可住" + roomType.getLiveNum() + "人";
        return windowAndFloorPeoplesDesc;
    }

    /** 转换床型分类 */
    public static int convertBedCategory(String bedType) {
        if (!StringUtils.hasText(bedType)) {
            return 1;
        }
        if (bedType.contains("大床") || bedType.contains("圆床") ||
                bedType.contains("大/双") || bedType.contains("单床")) {
            return 1;
        }
        return 2;
    }

    /** 将供应商的床型信息做转化 */
    public static String convertBedTypeName(int bedCount, float bedWidth, String bedName) {
        if (StringUtils.hasText(bedName)) {
            if (bedName.equals("大床") || bedName.equals("双床") || bedName.equals("单床")) {
                return bedName;
            }
        }
        if (bedCount > 0) {
            switch (bedCount) {
                case 1:
                    return bedWidth < 1.5 ? "单床" : "大床";
                case 2:
                    return "双床";
                default:
                    return "多床";
            }
        }
        return "";
    }
}

