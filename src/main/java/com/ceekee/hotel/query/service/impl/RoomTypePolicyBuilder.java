package com.ceekee.hotel.query.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.StrUtil;
import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.common.PolicyHelper;
import com.ceekee.hotel.query.common.PublicConfigHelper;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.policyquery.QueryContext;
import com.ceekee.hotel.query.dto.room.GetSupplierRoomListReqDto;
import com.ceekee.hotel.query.dto.room.PriceDaily;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.dto.room.RoomTypePolicyInfo;
import com.ceekee.hotel.query.enums.*;
import com.ceekee.hotel.query.exceptions.BusinessException;
import com.ceekee.hotel.query.service.ISupplierPriceService;
import com.ceekee.hotel.query.utils.ConstantDatas;
import com.ceekee.hotel.query.utils.DistributorsConstants;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 房型政策信息构建器 - 简化版
 */
@Slf4j
@Component
public class RoomTypePolicyBuilder {

    @Autowired
    private ISupplierPriceService supplierPriceService;
    @Autowired
    private PublicConfigHelper publicConfigHelper;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private ICacheService cacheService;


    /**
     * 构建房型政策信息 - 简化版本
     *
     * @param getSupplierRoomListReq 供应商房型查询请求
     * @param supplierHotel          供应商酒店映射
     * @param customerInfo           客户信息
     * @param hotelInfo              酒店信息
     * @param context                查询上下文
     * @param isHuazhuSetCard        是否华住套卡
     * @return 房型信息列表
     */
    public List<RoomTypeInfoDto> buildRoomTypeAndPolicyInfos(GetSupplierRoomListReqDto getSupplierRoomListReq,
                                                             SupplierHotelMappingModel supplierHotel,
                                                             GetCustomerResDto customerInfo,
                                                             HotelInfoDto hotelInfo,
                                                             QueryContext context,
                                                             boolean isHuazhuSetCard) {

        long startTime = System.currentTimeMillis();
        StringBuilder timeMonitor = new StringBuilder();
        StringBuilder timeMsg = new StringBuilder();

        try {
            // 1. 设置请求参数
            setupSupplierRequest(getSupplierRoomListReq, hotelInfo, customerInfo);

            // 2. 调用供应商接口查询房型政策（简化为HTTP调用）
            List<RoomTypeInfoDto> roomTypeInfoList = callSupplierHttpApi(
                    getSupplierRoomListReq, supplierHotel, customerInfo, timeMonitor, timeMsg);

            if (CollUtil.isEmpty(roomTypeInfoList)) {
                return new ArrayList<>();
            }

            // 3. 记录供应商接口调用耗时
            recordTime(startTime, timeMonitor, timeMsg, "供应商接口耗时");

            // 4. 数据预处理和过滤
            List<RoomTypeInfoDto> filteredRoomTypes = preprocessRoomTypes(roomTypeInfoList);
            if (CollUtil.isEmpty(filteredRoomTypes)) {
                return new ArrayList<>();
            }

            // 5. 获取价格变更缓存（简化处理）
            Map<String, Pair<Integer, BigDecimal>> priceChangedCache = getPriceChangedCache(
                    filteredRoomTypes, getSupplierRoomListReq, hotelInfo.getHotelSource().getHotelId());

            // 6. 获取屏蔽政策信息（简化处理）
            Set<String> blockLongPolicyIds = getBlockedPolicyIds(hotelInfo.getHotelSource().getHotelId());

            // 7. 并行处理房型政策信息
            List<RoomTypeInfoDto> processedRoomTypes = processRoomTypesInParallel(
                    filteredRoomTypes, supplierHotel, customerInfo, hotelInfo, getSupplierRoomListReq,
                    priceChangedCache, blockLongPolicyIds, isHuazhuSetCard);

            // 8. 记录处理耗时
            recordTime(startTime, timeMonitor, timeMsg, "转化房型政策耗时");

            return processedRoomTypes;

        } catch (BusinessException ex) {
            log.error("构建房型政策信息业务异常，supplierType: {}, message: {}",
                    supplierHotel.getSupplierType(), ex.getMessage(), ex);
            throw ex;
        } catch (Exception ex) {
            log.error("构建房型政策信息系统异常，supplierType: {}", supplierHotel.getSupplierType(), ex);
            return new ArrayList<>();
        }
    }

    /**
     * 设置供应商请求参数
     */
    private void setupSupplierRequest(GetSupplierRoomListReqDto request, HotelInfoDto hotelInfo, GetCustomerResDto customerInfo) {
        request.setHotelGrade(hotelInfo.getHotelSource().getHotelGrade());
        request.setAllTimeOnlyLocal(hotelInfo.isAllTimeOnlyLocal());
        request.setExcludeCtripForAllTimeOnlyLocal(hotelInfo.isExcludeCtripForAllTimeOnlyLocal());
        request.setAgentPlatId(customerInfo.getAgentPlatId());
    }

    /**
     * 数据预处理和过滤
     */
    private List<RoomTypeInfoDto> preprocessRoomTypes(List<RoomTypeInfoDto> roomTypeInfoList) {
        return roomTypeInfoList.stream()
                .filter(item -> item != null &&
                        StringUtils.hasText(item.getName()) &&
                        CollUtil.isNotEmpty(item.getPolicyInfos()))
                .collect(Collectors.toList());
    }

    private void recordTime(long startTime, StringBuilder timeMonitor, StringBuilder timeMsg, String operation) {
        long elapsed = System.currentTimeMillis() - startTime;
        timeMonitor.append(operation).append("：").append(elapsed);
        timeMsg.append(operation).append(formatTimeMessage(elapsed));
    }


    private String formatTimeMessage(long elapsed) {
        if (elapsed < 500) return "正常";
        if (elapsed < 1000) return "稍慢";
        if (elapsed < 2000) return "较慢";
        return "很慢";
    }

    /**
     * 获取屏蔽政策ID集合
     */
    private Set<String> getBlockedPolicyIds(Long hotelId) {
        // 1. 构建Hash Key
        CreateSupplierFailRecordKey keyModel = new CreateSupplierFailRecordKey();
        keyModel.setHotelId(hotelId);
        keyModel.setFailedDate(LocalDateTime.now().toLocalDate());
        String hashKey = keyModel.toHashKey();

        // 2. 获取Redis Hash所有字段
        Map<String, String> redisHash = cacheService.hgetAll(hashKey);
        Set<String> blockedKeys = new HashSet<>();
        // 3. 解析过期时间，过滤有效的屏蔽记录
        redisHash.forEach((fieldKey, val) -> {
            FailRecordValue info = null;
            try {
                info = objectMapper.readValue(val, FailRecordValue.class);
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
            if (info.getExpireTime().isAfter(LocalDateTime.now())) {
                blockedKeys.add(fieldKey);
            }
        });
        return blockedKeys;
    }

    private String generateSupplierChangedPriceKey(Long hotelId, Integer supplierType, String longPolicyId,
                                                   LocalDateTime checkIn, LocalDateTime checkOut) {
        return String.format("supplier:price:change:%d:%d:%s:%s:%s",
                hotelId, supplierType, longPolicyId, checkIn.toLocalDate(), checkOut.toLocalDate());
    }

    /**
     * 获取价格变更缓存 - 修正实现
     */
    private Map<String, Pair<Integer, BigDecimal>> getPriceChangedCache(List<RoomTypeInfoDto> roomTypes,
                                                                        GetSupplierRoomListReqDto request,
                                                                        Long hotelId) {
        try {
            // 收集所有政策Key
            List<String> policyKeys = new ArrayList<>();
            for (RoomTypeInfoDto room : roomTypes) {
                for (RoomTypePolicyInfo policy : room.getPolicyInfos()) {
                    String key = generateSupplierChangedPriceKey(hotelId, policy.getSupplierType(),
                            policy.getLongPolicyId(), request.getCheckInDate(), request.getCheckOutDate());
                    policyKeys.add(key);
                }
            }

            if (CollUtil.isEmpty(policyKeys)) {
                return new HashMap<>();
            }

            policyKeys = policyKeys.stream().distinct().collect(Collectors.toList());
            return getSupplierChangedPrice(policyKeys);

        } catch (Exception e) {
            log.warn("获取价格变更缓存失败，使用空缓存", e);
            return new HashMap<>();
        }
    }

    /**
     * 获取供应商变价后的价格
     * 对应C#的GetSupplierChangedPrice方法
     *
     * @param keys 价格变更Key列表
     * @return Map<Key, Pair < 卖价, 结算价>>
     */
    private Map<String, Pair<Integer, BigDecimal>> getSupplierChangedPrice(List<String> keys) {
        if (CollUtil.isEmpty(keys)) {
            return new HashMap<>();
        }

        try {
            // 使用cacheService批量获取Redis数据
            Map<String, String> values = cacheService.mgetAsMap(keys.toArray(new String[0]));
            if (CollUtil.isEmpty(values)) {
                return new HashMap<>();
            }

            Map<String, Pair<Integer, BigDecimal>> result = new HashMap<>();
            for (Map.Entry<String, String> item : values.entrySet()) {
                if (StrUtil.isBlank(item.getValue())) {
                    continue;
                }

                String[] prices = item.getValue().split(",");
                if (prices.length != 2) {
                    continue;
                }

                try {
                    int salePrice = Integer.parseInt(prices[0].trim());
                    BigDecimal supplierSettlementPrice = new BigDecimal(prices[1].trim());
                    result.put(item.getKey(), new Pair<>(salePrice, supplierSettlementPrice));
                } catch (NumberFormatException e) {
                    log.warn("解析价格变更数据失败，key: {}, value: {}", item.getKey(), item.getValue());
                }
            }
            return result;

        } catch (Exception e) {
            log.error("获取供应商变价失败", e);
            return new HashMap<>();
        }
    }

    /**
     * 并行处理房型政策信息
     */
    private List<RoomTypeInfoDto> processRoomTypesInParallel(List<RoomTypeInfoDto> roomTypes,
                                                             SupplierHotelMappingModel supplierHotel,
                                                             GetCustomerResDto customerInfo,
                                                             HotelInfoDto hotelInfo,
                                                             GetSupplierRoomListReqDto request,
                                                             Map<String, Pair<Integer, BigDecimal>> priceChangedCache,
                                                             Set<String> blockLongPolicyIds,
                                                             boolean isHuazhuSetCard) {

        List<RoomTypeInfoDto> result = Collections.synchronizedList(new ArrayList<>());

        // 确定并行度
        int degreeOfParallelism = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);

        roomTypes.parallelStream().forEach(item -> {
            try {
                RoomTypeInfoDto processedRoom = processRoomType(item, supplierHotel, customerInfo, hotelInfo,
                        request, priceChangedCache, blockLongPolicyIds, isHuazhuSetCard);
                if (processedRoom != null && CollUtil.isNotEmpty(processedRoom.getPolicyInfos())) {
                    result.add(processedRoom);
                }
            } catch (Exception e) {
                log.error("处理房型信息失败，roomType: {}", item.getName(), e);
            }
        });

        return result;
    }

    /**
     * 调用供应商HTTP接口 - 简化版本
     */
    private List<RoomTypeInfoDto> callSupplierHttpApi(GetSupplierRoomListReqDto request,
                                                      SupplierHotelMappingModel supplierHotel,
                                                      GetCustomerResDto customerInfo,
                                                      StringBuilder timeMonitor,
                                                      StringBuilder timeMsg) {
        try {
            long startTime = System.currentTimeMillis();
            // 构建活动名称用于链路追踪
            String distributorName = "CeeKee";
            if (request.getPlatEnum() != null && request.getPlatEnum() == PlatEnum.DISTRIBUTION.getValue()) { // distribution
                distributorName = getDistributorName(customerInfo.getCKCCId());
            }

            String activityName = request.getIsFromCreateJob() ? "CreateJob" :
                    (request.getIsBookCheck() ? "BookCheck" : "GetSuplierRoomPirce");
            activityName = String.format("%s.%s.Direct.%s", activityName,
                    SupplierTypeEnum.valueOf(supplierHotel.getSupplierType()).name(), distributorName);

            log.info("开始调用供应商接口，activityName: {}, supplierType: {}",
                    activityName, supplierHotel.getSupplierType());

            // 通过HTTP调用供应商价格查询服务
            List<RoomTypeInfoDto> roomTypeInfoList = supplierPriceService.querySupplierRoomPrice(request, supplierHotel);

            long elapsed = System.currentTimeMillis() - startTime;
            timeMonitor.append("供应商接口耗时：").append(elapsed);
            timeMsg.append("供应商接口耗时").append(formatTimeMessage(elapsed));

            log.info("供应商接口调用完成，supplierType: {}, 耗时: {}ms, 返回房型数: {}",
                    supplierHotel.getSupplierType(), elapsed,
                    roomTypeInfoList != null ? roomTypeInfoList.size() : 0);

            // 记录响应日志（非分销或特定会员）
            if (request.getPlatEnum() == null || request.getPlatEnum() != PlatEnum.DISTRIBUTION.getValue() ||
                    request.getDecryptedMemberId().equals(6928661L)) {
                log.debug("供应商返回房型政策，supplierType: {}, 房型数量: {}",
                        supplierHotel.getSupplierType(),
                        roomTypeInfoList != null ? roomTypeInfoList.size() : 0);
            }

            return roomTypeInfoList != null ? roomTypeInfoList : new ArrayList<>();

        } catch (Exception e) {
            log.error("调用供应商HTTP接口失败，supplierType: {}", supplierHotel.getSupplierType(), e);
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_2003,
                    "供应商接口调用失败: " + e.getMessage());
        }
    }

    /**
     * 处理单个房型
     */
    private RoomTypeInfoDto processRoomType(RoomTypeInfoDto item,
                                            SupplierHotelMappingModel supplierHotel,
                                            GetCustomerResDto customerInfo,
                                            HotelInfoDto hotelInfo,
                                            GetSupplierRoomListReqDto request,
                                            Map<String, Pair<Integer, BigDecimal>> priceChangedCache,
                                            Set<String> blockLongPolicyIds,
                                            boolean isHuazhuSetCard) {

        // 1. 过滤政策
        List<RoomTypePolicyInfo> validPolicies = filterPolicies(item, supplierHotel, customerInfo, blockLongPolicyIds);
        if (CollUtil.isEmpty(validPolicies)) {
            return null;
        }

        // 2. 处理房型描述信息
        processRoomDescription(item);

        // 3. 处理政策信息
        processPolicies(validPolicies, item, request, priceChangedCache, hotelInfo, isHuazhuSetCard);

        // 4. 移除午夜房政策
        removeMidnightRoomPolicies(validPolicies);

        // 5. 处理分销特殊价格逻辑
        handleDistributionSpecialPricing(validPolicies, request);

        // 6. 构建返回结果
        return buildResultRoomType(item, supplierHotel, validPolicies);
    }

    private String getDistributorName(Long ckccId) {
        return DistributorsConstants.getDistributorName(ckccId);

    }

    /**
     * 过滤政策
     */
    private List<RoomTypePolicyInfo> filterPolicies(RoomTypeInfoDto item,
                                                    SupplierHotelMappingModel supplierHotel,
                                                    GetCustomerResDto customerInfo,
                                                    Set<String> blockLongPolicyIds) {

        // 1. 基础过滤：价格大于0且未被过滤
        List<RoomTypePolicyInfo> validPolicies = item.getPolicyInfos().stream()
                .filter(policy -> policy.getSalesPrice() > 0)
                .collect(Collectors.toList());

        if (validPolicies.isEmpty()) {
            return validPolicies;
        }
        Map<String, Boolean> policyFilteredResult = isFilteredPolicy(
                validPolicies.stream()
                        .map(RoomTypePolicyInfo::getLongPolicyId)
                        .collect(Collectors.toList())
        );

        if (policyFilteredResult != null && !policyFilteredResult.isEmpty()) {
            validPolicies.removeIf(
                    policy -> Boolean.TRUE.equals(policyFilteredResult.get(policy.getLongPolicyId()))
            );
        }
        // 2. 屏蔽政策过滤
        if (CollUtil.isNotEmpty(blockLongPolicyIds)) {
            validPolicies = validPolicies.stream()
                    .filter(policy -> !isBlockedPolicy(policy, supplierHotel, item, blockLongPolicyIds))
                    .collect(Collectors.toList());
        }

        // 3. 企业特殊过滤（震坤行示例）
        if (customerInfo.getEnterpriseId().equals(42027L)) {
            // 震坤行这个企业可以预订的酒店中，如果是震坤行的资源，则只取托管价格政策
            if (validPolicies.stream().anyMatch(x -> SupplierTypeEnum.valueOf(x.getSupplierType()) == SupplierTypeEnum.TI_TAN)) {
                validPolicies = validPolicies.stream()
                        .filter(x -> Boolean.TRUE.equals(x.isRealHostedPrice()))
                        .collect(Collectors.toList());
            }
        }

        return validPolicies;
    }

    private boolean isBlockedPolicy(RoomTypePolicyInfo policy, SupplierHotelMappingModel supplierHotel,
                                    RoomTypeInfoDto room, Set<String> blockLongPolicyIds) {
        Object supplierRoomPolicyInfo = policy.getSupplierRoomPolicyInfo();
        if (supplierRoomPolicyInfo == null) {
            return false;
        }
        String policyId;
        try {
            JsonNode jsonNode = objectMapper.valueToTree(supplierRoomPolicyInfo);
            policyId = jsonNode.path("policyId").asText(null); // null 表示没取到就返回 null
        } catch (Exception e) {
            // 如果转换失败，就直接不拦截
            return false;
        }

        if (policyId == null) {
            return false;
        }

        String blockKey = String.format("%d:%s:%s:%s",
                policy.getSupplierType(),
                supplierHotel.getSupplierHotelCode(),
                room.getId(),
                policyId);
        return blockLongPolicyIds.contains(blockKey);
    }

    /**
     * 处理房型描述信息
     */
    private void processRoomDescription(RoomTypeInfoDto item) {
        // 处理面积描述
        if (StringUtils.hasText(item.getBedAndAreaDesc())) {
            item.setBedAndAreaDesc(item.getBedAndAreaDesc()
                    .replace("m²", "").replace("㎡", "") + "㎡");
            if ("㎡".equals(item.getBedAndAreaDesc().trim())) {
                item.setBedAndAreaDesc("");
            }
        }

        // 处理图片URL
        if (StringUtils.hasText(item.getImageSrc()) && !item.getImageSrc().startsWith("http")) {
            item.setImageSrc("https:" + item.getImageSrc());
        }
    }

    /**
     * 处理政策信息
     */
    private void processPolicies(List<RoomTypePolicyInfo> policies,
                                 RoomTypeInfoDto item,
                                 GetSupplierRoomListReqDto request,
                                 Map<String, Pair<Integer, BigDecimal>> priceChangedCache,
                                 HotelInfoDto hotelInfo,
                                 boolean isHuazhuSetCard) {

        policies.forEach(policy -> {
            // 设置政策基础信息
            policy.setOrgLastCancelTime(policy.getLastCancelTime());
            policy.setOrgCancelRule(policy.getCancelRule());
            policy.setOrgCancelRulePolicyDec(policy.getCancelRulePolicyDec());
            policy.setWindowAndFloorPeoplesDesc(item.getWindowAndFloorPeoplesDesc());
            policy.setBedAndAreaDesc(item.getBedAndAreaDesc());

            // 华住套卡特殊处理
            if (isHuazhuSetCard) {
                policy.setPolicyUsage(PolicyUsageEnum.HazhuPriceReferToCtrip.getValue());
            }

            // 处理价格变更
            handlePriceChange(policy, request, priceChangedCache, hotelInfo);

            // 四舍五入结算价格
            if (policy.getSettlePrice() != null) {
                policy.setSettlePrice(policy.getSettlePrice().setScale(2, RoundingMode.HALF_UP));
            }
        });
    }

    /**
     * 处理价格变更
     */
    private void handlePriceChange(RoomTypePolicyInfo policy,
                                   GetSupplierRoomListReqDto request,
                                   Map<String, Pair<Integer, BigDecimal>> priceChangedCache,
                                   HotelInfoDto hotelInfo) {

        String key = generateSupplierChangedPriceKey(hotelInfo.getHotelSource().getHotelId(),
                policy.getSupplierType(), policy.getLongPolicyId(),
                request.getCheckInDate(), request.getCheckOutDate());

        Pair<Integer, BigDecimal> changedPrice = priceChangedCache.get(key);
        if (changedPrice != null && request.getDistributionPush()) {
            int dayCount = (int) ChronoUnit.DAYS.between(
                    request.getCheckInDate().toLocalDate(), request.getCheckOutDate().toLocalDate());

            int salePrice = changedPrice.getKey();
            BigDecimal supplierSettlementPrice = changedPrice.getValue();


            policy.setSalesPrice(salePrice);
            policy.setPriceDailys(PolicyHelper.setDailyPrice(policy, salePrice));
            policy.setSupplierSettlementNightsPrice(supplierSettlementPrice);
            policy.setSettlePrice(supplierSettlementPrice.divide(BigDecimal.valueOf(dayCount), 2, RoundingMode.HALF_UP));
        }
    }


    /**
     * 移除午夜房政策
     */
    private void removeMidnightRoomPolicies(List<RoomTypePolicyInfo> policies) {
        policies.removeIf(policy ->
                policy.getPolicyName().contains("午夜房") ||
                        (StringUtils.hasText(policy.getSpecialTags()) && policy.getSpecialTags().contains("午夜房")) ||
                        (CollUtil.isNotEmpty(policy.getPolicyTags()) &&
                                policy.getPolicyTags().stream().anyMatch(tag -> tag.contains("午夜房")))
        );
    }

    /**
     * 处理分销特殊价格逻辑
     */
    private void handleDistributionSpecialPricing(List<RoomTypePolicyInfo> policies, GetSupplierRoomListReqDto request) {
        if (request.getIsDistributionNotCeekeePrice()) {
            policies.removeIf(policy ->
                    (SupplierTypeEnum.valueOf(policy.getSupplierType()) == SupplierTypeEnum.MEI_TUAN &&
                            policy.getUnifiedPriceType() == UnifiedPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue()) ||
                            (SupplierTypeEnum.valueOf(policy.getSupplierType()) == SupplierTypeEnum.FU_XUN &&
                                    policy.getUnifiedPriceType() == UnifiedPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue())
            );
        }
    }

    /**
     * 构建返回结果房型
     */
    private RoomTypeInfoDto buildResultRoomType(RoomTypeInfoDto original,
                                                SupplierHotelMappingModel supplierHotel,
                                                List<RoomTypePolicyInfo> validPolicies) {

        RoomTypeInfoDto result = new RoomTypeInfoDto();
        result.setHotelId(supplierHotel.getHotelId());
        result.setSupplierHotelCode(supplierHotel.getSupplierHotelCode());
        result.setId(original.getId());
        result.setName(original.getName());
        result.setNameEn(original.getNameEn());
        result.setImageSrc(original.getImageSrc());
        result.setBedAndAreaDesc(original.getBedAndAreaDesc());
        result.setWindowAndFloorPeoplesDesc(original.getWindowAndFloorPeoplesDesc());
        result.setPolicyInfos(validPolicies);
        result.setHasWindowEnum(original.getHasWindowEnum());
        result.setBedType(original.getBedType());
        result.setBedWidth(original.getBedWidth());
        result.setLiveNum(original.getLiveNum());
        result.setRoomArea(original.getRoomArea());
        result.setFloor(original.getFloor());
        result.setFromSupplier(supplierHotel.getSupplierType());

        return result;
    }

    /**
     * 判断该政策是否是设置为被屏蔽的政策
     *
     * @param longPolicyIds 政策ID数组
     * @return 返回被屏蔽的政策ID映射表，key为政策ID，value为true表示被屏蔽
     */
    private Map<String, Boolean> isFilteredPolicy(List<String> longPolicyIds) {
        if (longPolicyIds == null || longPolicyIds.isEmpty()) {
            return null;
        }

        // 分页批量查询缓存里的数据, 防止一个房型下政策太多导致 Redis 查询有问题
        Map<String, Boolean> cachePolicyIds = new HashMap<>();
        int pageSize = 15;
        int pageCount = (longPolicyIds.size() + pageSize - 1) / pageSize; // 向上取整

        for (int i = 0; i < pageCount; i++) {
            // 当前页的子列表
            int startIndex = i * pageSize;
            int endIndex = Math.min(startIndex + pageSize, longPolicyIds.size());

            List<String> pageList = longPolicyIds.subList(startIndex, endIndex);
            String[] currentPagePolicyIds = pageList.toArray(new String[0]); // 转成 String[]

            // 批量获取 Redis 数据
            Map<String, String> batchResult = cacheService.mgetAsMap(currentPagePolicyIds);
            if (batchResult == null || batchResult.isEmpty()) {
                continue;
            }

            for (Map.Entry<String, String> item : batchResult.entrySet()) {
                String key = item.getKey();
                String value = item.getValue();

                // 检查条件：不存在key、value不为空且等于"1"
                if (!cachePolicyIds.containsKey(key)
                        && value != null
                        && !value.trim().isEmpty()
                        && "1".equals(value)) {
                    cachePolicyIds.put(key, true);
                }
            }
        }
        return cachePolicyIds;
    }




}