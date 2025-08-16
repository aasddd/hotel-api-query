package com.ceekee.hotel.query.common;

import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.dto.availbooking.GetAvailHotelBookingReqDto;
import com.ceekee.hotel.query.dto.room.GetRoomTypePolicyInfoResDto;
import com.ceekee.hotel.query.dto.room.MappingRoomTypeInfo;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.utils.ConstantDatas;
import com.ceekee.hotel.query.utils.PolicyIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class RoomHelper {

    private final ICacheService cacheService;
    private final PolicyIdGenerator policyIdGenerator;

    /** 供应商域名映射 */
    private static final Map<String, SupplierTypeEnum> SUPPLIER_DOMAIN = new HashMap<>();
    static {
        SUPPLIER_DOMAIN.put("meituan", SupplierTypeEnum.MEI_TUAN);
        SUPPLIER_DOMAIN.put("iladmin", SupplierTypeEnum.SHEN_JIE_LV);
        SUPPLIER_DOMAIN.put("elong.com", SupplierTypeEnum.TONG_CHENG);
        SUPPLIER_DOMAIN.put("elongstatic", SupplierTypeEnum.TONG_CHENG);
        SUPPLIER_DOMAIN.put("yingdtrip", SupplierTypeEnum.YING_LV);
        SUPPLIER_DOMAIN.put("dingfangyi", SupplierTypeEnum.GANG_JIE_LV);
        SUPPLIER_DOMAIN.put("taobao", SupplierTypeEnum.NEW_FEI_ZHU);
        SUPPLIER_DOMAIN.put("alicdn.com", SupplierTypeEnum.NEW_FEI_ZHU);
    }

    /** 生成供应商房型政策缓存key公共部分 */
    public String generateCacheKeyOfSupplierRoomPolicy(Long hotelId, SupplierTypeEnum supplierType,
                                                       String supplierHotelCode, LocalDateTime checkinDate,
                                                       LocalDateTime checkoutDate, boolean isRemoveHotelAllCache) {
        String key = String.format("hotelapi:suplierRoomPolicyList:V%s:%d:%s:%s",
                PolicyIdGenerator.getLatestVersion(),
                hotelId,
                checkinDate.format(RoomStringUtil.DATE_FORMATTER),
                checkoutDate.format(RoomStringUtil.DATE_FORMATTER));

        if (!isRemoveHotelAllCache) {
            key += ":" + supplierType + ":" + supplierHotelCode;
        }
        return key;
    }

    public String generateCacheKeyOfSupplierRoomPolicy(Long hotelId, SupplierTypeEnum supplierType,
                                                       String supplierHotelCode, LocalDateTime checkinDate,
                                                       LocalDateTime checkoutDate) {
        return generateCacheKeyOfSupplierRoomPolicy(hotelId, supplierType, supplierHotelCode, checkinDate, checkoutDate, false);
    }

    /** 清除构建好的供应商房型政策缓存 */
    public void clearSupplierRoomsPolicyListCache(Long hotelId, SupplierTypeEnum supplierType,
                                                  String supplierHotelCode, LocalDateTime checkinDate,
                                                  LocalDateTime checkoutDate, boolean isRemoveHotelAllCache) {
        String hashKey = "SPHash:" + generateCacheKeyOfSupplierRoomPolicy(
                hotelId, supplierType, supplierHotelCode, checkinDate, checkoutDate, isRemoveHotelAllCache);

        Set<String> keys = cacheService.hkeys(hashKey);
        if (keys != null && !keys.isEmpty()) {
            cacheService.delete(hashKey);
            keys.forEach(cacheService::hdel);
        }
    }

    public void clearSupplierRoomsPolicyListCache(Long hotelId, SupplierTypeEnum supplierType,
                                                  String supplierHotelCode, LocalDateTime checkinDate,
                                                  LocalDateTime checkoutDate) {
        clearSupplierRoomsPolicyListCache(hotelId, supplierType, supplierHotelCode, checkinDate, checkoutDate, false);
    }

    /** 政策屏蔽并删除缓存 */
    public void setFilterCacheForSpecifiedPolicy(GetRoomTypePolicyInfoResDto policyInfo,
                                                 GetAvailHotelBookingReqDto availReq,
                                                 boolean isFilter, boolean isRemoveHotelAllCache) {
        if (isFilter) {
            int cacheTime = policyInfo.getShiedlingCacheTime() != null ? policyInfo.getShiedlingCacheTime() : 10;
            cacheService.set(policyInfo.getLongPolicyId(), "1", 60 * 30, TimeUnit.SECONDS);
        }
        clearSupplierRoomsPolicyListCache(availReq.getHotelId(), SupplierTypeEnum.valueOf(policyInfo.getSupplierType()),
                policyInfo.getSupplierHotelCode(), availReq.getCheckInDate(), availReq.getCheckOutDate(), isRemoveHotelAllCache);
    }

    public void setFilterCacheForSpecifiedPolicy(GetRoomTypePolicyInfoResDto policyInfo,
                                                 GetAvailHotelBookingReqDto availReq) {
        setFilterCacheForSpecifiedPolicy(policyInfo, availReq, true, false);
    }

    /** 房型屏蔽 */
    public void setFilterCacheForSpecifiedRoom(GetRoomTypePolicyInfoResDto policyInfo, int time) {
        String roomFilterKey = ConstantDatas.BOOK_CHECK_FILTER_ROOM +
                policyInfo.getSupplierType() + ":" +
                policyInfo.getSupplierHotelCode() + ":" +
                policyInfo.getRoomId();
        cacheService.set(roomFilterKey, "1", 60L * time, TimeUnit.SECONDS);
    }

    /** 判断政策是否被屏蔽 */
    public boolean isFilteredPolicy(String longPolicyId) {
        return "1".equals(cacheService.get(longPolicyId));
    }

    /** 批量判断政策是否被屏蔽 */
    public Map<String, Boolean> isFilteredPolicy(String[] longPolicyIds) {
        if (longPolicyIds == null || longPolicyIds.length == 0) {
            return new HashMap<>();
        }
        Map<String, Boolean> cachePolicyIds = new HashMap<>();
        int pageSize = 15;
        int pageCount = (longPolicyIds.length + pageSize - 1) / pageSize;

        for (int i = 0; i < pageCount; i++) {
            String[] currentPagePolicyIds = Arrays.copyOfRange(longPolicyIds, i * pageSize,
                    Math.min((i + 1) * pageSize, longPolicyIds.length));
            Map<String, String> batchResult = cacheService.mgetAsMap(currentPagePolicyIds);
            if (batchResult != null && !batchResult.isEmpty()) {
                batchResult.forEach((k, v) -> {
                    if (!cachePolicyIds.containsKey(k) && StringUtils.hasText(v) && "1".equals(v)) {
                        cachePolicyIds.put(k, true);
                    }
                });
            }
        }
        return cachePolicyIds;
    }

    /** 判断该供应商酒店房型是否被屏蔽 */
    public Map<String, Boolean> isFilteredRoom(List<String> supplierHotelCodeRoomIds) {
        if (supplierHotelCodeRoomIds == null || supplierHotelCodeRoomIds.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Boolean> cacheRoomIds = new HashMap<>();
        int pageSize = 15;
        int pageCount = (supplierHotelCodeRoomIds.size() + pageSize - 1) / pageSize;

        for (int i = 0; i < pageCount; i++) {
            List<String> currentPageRoomIds = supplierHotelCodeRoomIds.subList(
                    i * pageSize, Math.min((i + 1) * pageSize, supplierHotelCodeRoomIds.size()));
            Map<String, String> batchResult = cacheService.mgetAsMap(currentPageRoomIds.toArray(new String[0]));
            if (batchResult != null && !batchResult.isEmpty()) {
                batchResult.forEach((k, v) -> {
                    if (!cacheRoomIds.containsKey(k) && StringUtils.hasText(v) && "1".equals(v)) {
                        cacheRoomIds.put(k, true);
                    }
                });
            }
        }
        return cacheRoomIds;
    }

    /** 构建映射房型信息 */
    public List<MappingRoomTypeInfo> buildMappingRoomTypes(List<RoomTypeInfoDto> roomTypes) {
        return roomTypes.stream().map(x -> MappingRoomTypeInfo.builder()
                .supplierHotelCode(x.getSupplierHotelCode())
                .supplierRoomCode(x.getId())
                .supplierType(x.getFromSupplier())
                .roomId(x.getId())
                .name(x.getOrgName())
                .imageSrc(x.getImageSrc())
                .liveNum(x.getLiveNum())
                .roomArea(x.getRoomArea())
                .floor(x.getFloor())
                .hasWindowEnum(x.getHasWindowEnum())
                .bedType(x.getBedType())
                .bedWidth(x.getBedWidth())
                .build()).collect(Collectors.toList());
    }

    /** 生成CK房型ID */
    public Long generateCKRoomId(Long ckRoomId, boolean isGiftRoom, int index) {
        long newCKRoomId = ckRoomId * 100;
        if (isGiftRoom) {
            newCKRoomId += (index + 1);
        }
        return newCKRoomId;
    }

    public Long generateCKRoomId(Long ckRoomId) {
        return generateCKRoomId(ckRoomId, false, 0);
    }

    /** 生成价格变价的政策id */
    public String generateCacheKeyForPriceChangeModel(int supplierType, String ceekeePolicyId,
                                                      LocalDateTime start, LocalDateTime end) {
        return String.format("HotelPriceChange.%d.%s.%s.%s",
                supplierType,
                start.format(RoomStringUtil.FULL_DATE_FORMATTER),
                end.format(RoomStringUtil.FULL_DATE_FORMATTER),
                ceekeePolicyId);
    }

    /** 转换房型图片地址 */
    public String convertRoomImg(String srcImgUrl, SupplierTypeEnum supplierType, boolean isDistribution) {
        if (!StringUtils.hasText(srcImgUrl)) {
            return "";
        }
        if (isDistribution) {
            String domainStr = RoomStringUtil.getRoomImgDomain(srcImgUrl);
            if (StringUtils.hasText(domainStr) && !domainStr.contains("ceekee.com")) {
                for (String item : SUPPLIER_DOMAIN.keySet()) {
                    if (domainStr.contains(item)) {
                        SupplierTypeEnum supplierTypeEnum = SUPPLIER_DOMAIN.get(item);
                        return srcImgUrl.replace(domainStr,
                                String.format("https://hotelimg.ceekee.com/%d/", supplierTypeEnum.getValue()));
                    }
                }
            }
        }
        return srcImgUrl;
    }
}
