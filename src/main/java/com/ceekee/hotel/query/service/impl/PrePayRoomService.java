package com.ceekee.hotel.query.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.common.EnterpriseConfigBll;
import com.ceekee.hotel.query.common.EnterprisePriceConfigHelper;
import com.ceekee.hotel.query.common.OrderHelper;
import com.ceekee.hotel.query.common.PublicConfigHelper;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.enterprise.EnterpriseGlobalConfigTypeInfo;
import com.ceekee.hotel.query.dto.hotel.SupplierHotelInfoModel;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.dto.room.GetInternalRoomListResDto;
import com.ceekee.hotel.query.dto.room.HotelRoomDynamicConfigRes;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.dto.room.RoomTypePolicyInfo;
import com.ceekee.hotel.query.enums.*;
import com.ceekee.hotel.query.service.*;
import com.ceekee.hotel.query.utils.AreaTimeUtils;
import com.ceekee.hotel.query.utils.LogUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PrePayRoomService {

    @Autowired
    private PublicConfigHelper publicConfigHelper;
    @Autowired
    private IHotelService hotelService;
    @Autowired
    private CustomerApiService customerApiService;
    @Autowired
    private EnterprisePriceConfigHelper enterprisePriceConfigHelper;
    private List<Long> noCoverEnterpriseIds = new ArrayList<>();
    private boolean isPushSupplierPrice; //是否推送供应商数据
    private List<KeyValueModel> memberSelectSuppliers;
    private int PriceListCacheTime = 5 * 60;//价格列表缓存时间，单位秒
    //供应商套卡比例
    private List<UsingOtherCardRatioDto> usingOtherCardRatioConfig;
    //针对协议价不造免费退的企业ID
    private List<Long> noMakeCancelRuleEnterpriseIds = new ArrayList<>();
    //针对不造免费退的企业ID配置
    private List<Long> noMakeCancelPolicyEnterpriseIds = new ArrayList<>();
    //是否记录政策价格日志
    private boolean isWriteRoomPriceLog = false;
    @Autowired
    private ICacheService cacheServices;
    @Autowired
    private IHotelEbkService hotelEbkService;
    @Autowired
    private EnterpriseConfigBll enterpriseConfigBll;
    @Autowired
    private ILocalRoomTypeService localRoomTypeService;
    @Autowired
    private IExternalApiService externalApiService;
    @Autowired
    private HotelPolicyQueryService hotelPolicyQueryService;

    private void initConfigs(){
        noCoverEnterpriseIds = publicConfigHelper.getNoCoverEnterpriseIds();

        memberSelectSuppliers = publicConfigHelper.getMemberSelectSuppliers();
        isPushSupplierPrice = publicConfigHelper.isPushSupplierPrice();
        PriceListCacheTime = publicConfigHelper.supplierPolicyCacheTime() * 60;
        usingOtherCardRatioConfig = publicConfigHelper.usingOtherCardRatio();
        noMakeCancelRuleEnterpriseIds = publicConfigHelper.getNoMakeCancelRuleEnterpriseIds();
        noMakeCancelPolicyEnterpriseIds = publicConfigHelper.getNoMakeCancelPolicyEnterpriseIds();
        isWriteRoomPriceLog = publicConfigHelper.isWriteRoomPriceLog();
    }


    /**
     * 获取房型价格列表
     *
     * @param req 请求参数
     * @param isPrivilegeStaffs 是否特权员工
     * @param specifiedSupplierTypes 指定供应商类型列表
     * @param hotelInfo 酒店信息
     * @param customerInfo 客户信息
     * @return 房型信息列表
     */
    public List<RoomTypeInfoDto> getRoomPriceList(GetRoomListReqDto req, boolean isPrivilegeStaffs,
                                                  List<SupplierTypeEnum> specifiedSupplierTypes, HotelInfoDto hotelInfo,
                                                  GetCustomerResDto customerInfo) {


        String guid = UUID.randomUUID().toString().replace("-", "");
        long stopwatchTotalStart = System.currentTimeMillis();
        long stopwatchStart = System.currentTimeMillis();
        StringBuilder timeMonitor = new StringBuilder();
        long timeElapsed = 0;

        try {
            // 获取酒店信息
            if (hotelInfo == null) {
                hotelInfo = hotelService.getHotelInfo(
                        req.getHotelId(), false, true, PlatEnum.valueOf(req.getPlatId()),
                        req.getDecryptedMemberId(), true
                );
            }
            long elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("获取酒店信息耗时：%d。", elapsed));
            timeElapsed += elapsed;
            stopwatchStart = System.currentTimeMillis();

            if (hotelInfo == null) {
                return new ArrayList<>();
            }

            boolean isDistribution = req.isDistribution();

            // 初始化配置任务
            initConfigs();

            elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("查询配置耗时：%d。", elapsed));
            timeElapsed += elapsed;
            stopwatchStart = System.currentTimeMillis();

            // 获取客户信息
            if (customerInfo == null) {
                customerInfo = customerApiService.getCustomer(req.getMemberId());
            }
            elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("查询会员耗时：%d。", elapsed));
            timeElapsed += elapsed;
            stopwatchStart = System.currentTimeMillis();

            // 获取价格配置任务
            final GetCustomerResDto finalCustomerInfo = customerInfo;
            HotelInfoDto finalHotelInfo = hotelInfo;
            CompletableFuture<GetEnterprisePriceConfigResDto> priceConfigTask = CompletableFuture.supplyAsync(() -> {
                try {
                    return enterprisePriceConfigHelper.getHotelPriceConfigNew(
                            req.getMemberId(),
                            finalHotelInfo.isInternational(),
                            true,
                            req.getIsFromCreateJob(), finalCustomerInfo
                    );
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            });

            elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("查询企业价格配置耗时：%d。", elapsed));
            timeElapsed += elapsed;
            stopwatchStart = System.currentTimeMillis();

            elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("查询用户认证耗时：%d。", elapsed));
            timeElapsed += elapsed;
            stopwatchStart = System.currentTimeMillis();

            // 等待初始化任务完成
            GetEnterprisePriceConfigResDto priceConfig = priceConfigTask.join();

            int customerRoleType = 0;
            boolean showUniversityProtocol = false;

            // 过滤供应商酒店映射
            List<SupplierHotelMappingModel> hotelMappings = filteSupplierHotelMapping(req, priceConfig, isDistribution, customerInfo, hotelInfo, specifiedSupplierTypes);
            if (specifiedSupplierTypes != null && !specifiedSupplierTypes.isEmpty()) {
                hotelMappings = hotelMappings.stream()
                        .filter(x -> specifiedSupplierTypes.contains(SupplierTypeEnum.valueOf(x.getSupplierType())))
                        .collect(Collectors.toList());
            }

            // 分销推送价格或只查落地
            if (req.getDistributionPush() || req.getOnlyPolicy()) {
                // 同程写死只查新飞猪, 美团/携程用来参考库存
                if (customerInfo.getEnterpriseId() == 754213L) {
                    hotelMappings = hotelMappings.stream()
                            .filter(x -> x.getSupplierType() == SupplierTypeEnum.NEW_FEI_ZHU.getValue()
                                    || x.getSupplierType() == SupplierTypeEnum.CTRIP.getValue()
                                    || x.getSupplierType() == SupplierTypeEnum.AX_FEI_ZHU.getValue())
                            .collect(Collectors.toList());
                } else {
                    hotelMappings = hotelMappings.stream()
                            .filter(x -> x.getSupplierType() == SupplierTypeEnum.NEW_FEI_ZHU.getValue()
                                    || x.getSupplierType() == SupplierTypeEnum.AX_FEI_ZHU.getValue()
                                    || x.getSupplierType() == SupplierTypeEnum.AZGO.getValue()
                                    || x.getSupplierType() == SupplierTypeEnum.CTRIP.getValue()
                                    || x.getSupplierType() == SupplierTypeEnum.MEI_TUAN.getValue()
                                    || x.getSupplierType() == SupplierTypeEnum.MEI_TUAN_TO_C.getValue()
                                    || x.getSupplierType() == SupplierTypeEnum.RE_ZEN2.getValue())
                            .collect(Collectors.toList());
                }
            }

            // 东呈 呈企通 如果mapping中存在东呈资源 则只查东呈的
            boolean isDossentPlatAndDongChengHotel = false;
            if (AgentPlatIdEnum.DOSSEN.getValue() == customerInfo.AgentPlatId) {
                List<SupplierHotelMappingModel> dossenMappings = hotelMappings.stream()
                        .filter(x -> x.getSupplierType() == SupplierTypeEnum.DONG_CHENG.getValue())
                        .collect(Collectors.toList());
                if (!dossenMappings.isEmpty()) {
                    hotelMappings = dossenMappings;
                    // 东呈 呈企通 后续不需要造房型和政策
                    isDossentPlatAndDongChengHotel = true;
                }
            }

            SupplierHotelMappingModel selfHotelMapping = hotelMappings.stream()
                    .filter(n -> n.getSupplierType() == SupplierTypeEnum.CEEKEE.getValue())
                    .findFirst()
                    .orElse(null);

            CompletableFuture<HotelRoomDynamicConfigRes> taskSelfEbkRef = CompletableFuture.supplyAsync(() -> {
                return hotelEbkService.getEbkHotelRoomConfig(selfHotelMapping);
            });

            elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("查询酒店Mappings耗时：%d。", elapsed));
            timeElapsed += elapsed;
            stopwatchStart = System.currentTimeMillis();

            // 查询超时时间
            BigDecimal timeOutOfSeconds = queryHotelPriceTime(isDistribution, req.getIsFromCreateJob(), customerInfo.getCKCCId(), customerInfo.getEnterpriseId());
            if (req.getIsBookCheck() && !isDistribution) {
                timeOutOfSeconds = timeOutOfSeconds.add(BigDecimal.ONE);
            }

            // 并行查询房型和政策
            List<CompletableFuture<Void>> tasks = new ArrayList<>();
            GetCustomerResDto finalCustomerInfo1 = customerInfo;
            HotelInfoDto finalHotelInfo1 = hotelInfo;
            List<SupplierHotelMappingModel> finalHotelMappings = hotelMappings;
            BigDecimal finalTimeOutOfSeconds = timeOutOfSeconds;
            CompletableFuture<List<RoomTypeInfoDto>> taskQueryRoomsAndPolicies = CompletableFuture.supplyAsync(() -> {
                try {
                    return hotelPolicyQueryService.queryRoomsAndPolicies(req, finalCustomerInfo1,
                            finalHotelMappings, isDistribution,
                            finalHotelInfo1, finalTimeOutOfSeconds, priceConfig, guid);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            });

            CompletableFuture<List<GetInternalRoomListResDto>> taskUnifiedSupplierHotel = CompletableFuture.supplyAsync(() -> {
                return externalApiService.gerRoomListAsync(req.getHotelId());
            });

            CompletableFuture.allOf(taskQueryRoomsAndPolicies, taskUnifiedSupplierHotel).join();
            List<RoomTypeInfoDto> roomTypes = taskQueryRoomsAndPolicies.join();
            List<GetInternalRoomListResDto> internelRoomTypes = taskUnifiedSupplierHotel.join();

            elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("获取房型价格耗时：%d。", elapsed));
            timeElapsed += elapsed;

            if (isWriteRoomPriceLog) {
                Map<String, Object> extraData = Map.of(
                        "timeRange", AreaTimeUtils.areaTimeMsg(elapsed),
                        "totalTime", timeElapsed
                );

                LogUtils.logPerformance(log, "getRoomPriceList", "获取政策价格耗时",
                        guid, elapsed, req.getDecryptedMemberId().toString(), extraData);
                            }

            boolean isTrust = hasTrustServicePrice(priceConfig);
            stopwatchStart = System.currentTimeMillis();

            // 发送增量的静态房型数据
            localRoomTypeService.fillMissingRoomTypeData(roomTypes, internelRoomTypes, hotelMappings);

            HotelRoomDynamicConfigRes ceekeeSelfHotelRefInfo = null;
            ceekeeSelfHotelRefInfo = taskSelfEbkRef.join();

            // 合并房型
//            roomTypes = combinePolicies(req, roomTypes, internelRoomTypes, hotelInfo, customerInfo,
//                    priceConfig, guid, isTrust, isPrivilegeStaffs, false, ceekeeSelfHotelRefInfo, isDossentPlatAndDongChengHotel);

            if (roomTypes == null || roomTypes.isEmpty()) {
                return new ArrayList<>();
            }

            elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("合并政策价格耗时：%d。", elapsed));
            timeElapsed += elapsed;
            stopwatchStart = System.currentTimeMillis();

            if (isWriteRoomPriceLog) {
                Map<String, Object> performanceDetails = Map.of(
                        "guid", guid,
                        "timeRange", AreaTimeUtils.areaTimeMsg(elapsed),
                        "totalTime", timeElapsed
                );
                LogUtils.logPerformance(log, "getRoomPriceList", "获取合并政策价格耗时",
                        guid, elapsed, req.getDecryptedMemberId().toString(), performanceDetails);
            }

            if (timeElapsed > timeOutOfSeconds.multiply( BigDecimal.valueOf(1000)).longValue()) {
                LogUtils.logTimeout(log, "获取酒店房型列表超时", guid, timeElapsed,
                        timeMonitor.toString(), req, "getRoomPriceList", req.getDecryptedMemberId().toString());

            }

            rebuildPolicy(roomTypes, req.isDistribution(), PlatEnum.valueOf(req.getPlatId()), req.getArrivalDate(),
                    req.getDecryptedMemberId(), customerInfo.getEnterpriseId(), showUniversityProtocol, customerRoleType);

            elapsed = System.currentTimeMillis() - stopwatchStart;
            timeMonitor.append(String.format("RebuildPolicy耗时：%d。", elapsed));
            timeElapsed += elapsed;

            if (isWriteRoomPriceLog) {
                Map<String, Object> complexDetails = Map.of(
                        "guid", guid,
                        "timeRange", AreaTimeUtils.areaTimeMsg(System.currentTimeMillis() - stopwatchTotalStart),
                        "timeoutDuration", timeElapsed,
                        "timeDistribution", timeMonitor.toString(),
                        "hotelId", req.getHotelId()
                );
                LogUtils.logPerformance(log, "getRoomPriceList", "查询酒店政策列表耗时",
                        guid, System.currentTimeMillis() - stopwatchTotalStart,
                        req.getDecryptedMemberId().toString(), complexDetails);
            }

            return roomTypes;

        } catch (Exception e) {
            LogUtils.error(log, "获取房型价格列表异常:req{}", e, req);
            return new ArrayList<>();
        }
    }

    /**
     * 过滤供应商酒店映射
     *
     * @param req               获取房型列表请求DTO
     * @param priceConfig       企业价格配置响应DTO
     * @param isDistribution    是否为分销
     * @param customerInfo      客户信息DTO
     * @param hotelInfo         酒店信息DTO
     * @param specifiedSupplierTypes 指定的供应商类型列表
     * @return 过滤后的供应商酒店映射模型列表
     */
    public List<SupplierHotelMappingModel> filteSupplierHotelMapping(
            GetRoomListReqDto req,
            GetEnterprisePriceConfigResDto priceConfig,
            boolean isDistribution,
            GetCustomerResDto customerInfo,
            HotelInfoDto hotelInfo,
            List<SupplierTypeEnum> specifiedSupplierTypes) {

        List<SupplierHotelMappingModel> result = new ArrayList<>();

        // 特定账号指定供应商
        if (memberSelectSuppliers != null && !memberSelectSuppliers.isEmpty()) {
            // 查找匹配的会员ID对应的供应商类型
            String supplierTypes = memberSelectSuppliers.stream()
                    .filter(item -> item.getKey().equals(req.getDecryptedMemberId()))
                    .findFirst()
                    .map(KeyValueModel::getValue)
                    .map(value -> value.trim().replaceAll("^,+|,+$|^，+|，+$", "")) // 去掉前后的逗号
                    .orElse(null);

            if (supplierTypes != null && !supplierTypes.trim().isEmpty()) {
                // 解析供应商类型字符串，转换为整数列表
                List<Integer> supplierTypeIds = Arrays.stream(supplierTypes.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(Integer::parseInt)
                        .collect(Collectors.toList());

                // 根据供应商类型ID过滤
                result = hotelInfo.getHotelSource().getSupplierModelList().stream()
                        .filter(item -> supplierTypeIds.contains(item.getSupplierType()))
                        .collect(Collectors.toList());

                if (!result.isEmpty()) {
                    result.forEach(item -> {
                        if (item.getUnifiedSuppliers() == null || item.getUnifiedSuppliers().isEmpty()) {
                            List<SupplierHotelInfoModel> unifiedSuppliers = new ArrayList<>();
                            unifiedSuppliers.add(new SupplierHotelInfoModel(item.getSupplierType(), item.getSupplierHotelCode()));
                            item.setUnifiedSuppliers(unifiedSuppliers);
                        }
                    });
                }
                return result;
            }
        }

        // 如果酒店信息中包含美团供应商，则添加美团ToC供应商
        boolean hasMeiTuan = hotelInfo.getHotelSource().getSupplierModelList().stream()
                .anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.MEI_TUAN.getValue());
        if (hasMeiTuan) {
            SupplierHotelMappingModel baseMapping = hotelInfo.getHotelSource().getSupplierModelList().stream()
                    .filter(x -> x.getSupplierType() == SupplierTypeEnum.MEI_TUAN.getValue())
                    .findFirst()
                    .orElse(null);
            if (baseMapping != null) {
                // 深拷贝美团映射对象
                SupplierHotelMappingModel meiTuanToCMP = new SupplierHotelMappingModel(baseMapping);
                meiTuanToCMP.setSupplierType(SupplierTypeEnum.MEI_TUAN_TO_C.getValue());
                hotelInfo.getHotelSource().getSupplierModelList().add(meiTuanToCMP);
            }
        }

        // 全平台在线售卖供应商
        List<SupplierTypeEnum> filterSupplier = publicConfigHelper.getHotelSuppliersOfOnline();
        result = hotelInfo.getHotelSource().getSupplierModelList().stream()
                .filter(item -> filterSupplier.stream().anyMatch(i -> i.getValue()==item.getSupplierType()) &&
                        (item.getTrustEnterpriseId() == 0 || item.getTrustEnterpriseId() == customerInfo.getEnterpriseId()))
                .collect(Collectors.toList());

        // 兼容JAVA统一查价接口一次供应商查询，拿到多个供应商价格的情况
        List<SupplierTypeEnum> unifiredSuppliers = publicConfigHelper.unifiredSuppliersForOneQueryPrices();
        if (unifiredSuppliers != null && !unifiredSuppliers.isEmpty()) {
            List<SupplierHotelMappingModel> unifiredSuppliersMappings = result.stream()
                    .filter(item -> unifiredSuppliers.contains(SupplierTypeEnum.valueOf(item.getSupplierType())))
                    .collect(Collectors.toList());
            if (!unifiredSuppliersMappings.isEmpty()) {
                SupplierHotelMappingModel firstUnifiedSupplier = unifiredSuppliersMappings.get(0);
                List<SupplierHotelInfoModel> unifiedSuppliersList = unifiredSuppliersMappings.stream()
                        .map(item -> new SupplierHotelInfoModel(item.getSupplierType(), item.getSupplierHotelCode()))
                        .collect(Collectors.toList());
                firstUnifiedSupplier.setUnifiedSuppliers(unifiedSuppliersList);

                // 获取除了统一供应商之外的其他供应商
                result = result.stream()
                        .filter(item -> !unifiredSuppliers.contains(SupplierTypeEnum.valueOf(item.getSupplierType())))
                        .collect(Collectors.toList());
                result.add(firstUnifiedSupplier);
            }
        }

        // 底价PK中，华住、锦江、如家集团资源不查azgo价格
        List<SupplierTypeEnum> partialGroupSupplier = Arrays.asList(
                SupplierTypeEnum.JIN_JIANG,
                SupplierTypeEnum.HUA_ZHU,
                SupplierTypeEnum.RU_JIA
        );

        boolean hasAzgo = result.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.AZGO.getValue());
        if (hasAzgo) {
            // 自营查价需要azgo，分销查价不需要azgo价格
            if (req.getIsFromCreateJob()) {
                if (!hotelService.isRoomInferiorityHour()) {
                    result.removeIf(x -> x.getSupplierType() == SupplierTypeEnum.AZGO.getValue());
                }
            } else if (req.isDistribution() || (!req.getIsFromCreateJob() && !publicConfigHelper.isRefAzgoPrice())) {
                result.removeIf(x -> x.getSupplierType() == SupplierTypeEnum.AZGO.getValue());
            }
        } else {
            boolean condition1 = req.getIsFromCreateJob()
                    && hotelService.isRoomInferiorityHour()
                    && (result.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.TONG_CHENG_DIRECT.getValue())
                    || result.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.ZHEN_LV.getValue()))
                    && result.stream().noneMatch(x -> partialGroupSupplier.contains(SupplierTypeEnum.valueOf(x.getSupplierType())));

            boolean condition2 = (result.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.TONG_CHENG_DIRECT.getValue())
                    || result.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.ZHEN_LV.getValue()))
                    && !req.isDistribution() && !req.getIsFromCreateJob() && publicConfigHelper.isRefAzgoPrice();

            if (condition1) {
                addAzgoMapping(result, SupplierTypeEnum.TONG_CHENG_DIRECT);
                boolean hasAzgoAfterAdd = result.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.AZGO.getValue());
                if (!hasAzgoAfterAdd) {
                    addAzgoMapping(result, SupplierTypeEnum.ZHEN_LV);
                }
            } else if (condition2) {
                // 在拦截时间内，如果存在同程直连供应商,不是分销企业或者分销企业且是金特牌，则添加azgo
                addAzgoMapping(result, SupplierTypeEnum.TONG_CHENG_DIRECT);
                boolean hasAzgoAfterAdd = result.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.AZGO.getValue());
                if (!hasAzgoAfterAdd) {
                    addAzgoMapping(result, SupplierTypeEnum.ZHEN_LV);
                }
            }
        }

        // 过滤供应商
        if (isDistribution) {
            // 携程对查询超过10天有限制，过滤
            // 修正：使用正确的日期差值计算方法
            long daysBetween = ChronoUnit.DAYS.between(req.getArrivalDate().toLocalDate(), req.getDepartureDate().toLocalDate());
            if (daysBetween > 10) {
                result.removeIf(x -> x.getSupplierType() == SupplierTypeEnum.CTRIP.getValue());
            }

            if (req.getRefId() == RefEnum.fliggy.getValue()) {
                // 飞猪获取价格会看是否在小黑屋里面。
                // 如果在小黑屋，则不输出价格
                List<SupplierHotelMappingModel> distributinResult = new ArrayList<>();
                for (SupplierHotelMappingModel item : result) {
                    if (isInConfinementKey(req.getMemberId(), item.getHotelId(), item.getSupplierType())) {
                        continue;
                    }
                    distributinResult.add(item);
                }
                result = distributinResult;
            }
        } else {
            if (priceConfig.getSupplierConfigs() != null && !priceConfig.getSupplierConfigs().isEmpty()) {
                // 过滤不在企业配置的供应商
                // 修正：使用GetHashCode()等价方法
                result = result.stream()
                        .filter(x -> priceConfig.getSupplierConfigs().contains(x.getSupplierType()))
                        .collect(Collectors.toList());
            }

            List<String> testMemberIds = publicConfigHelper.getHotelTestMemberIds();
            boolean isTestMember = testMemberIds.contains(req.getDecryptedMemberId().toString());
            if (!req.getIsFromCreateJob() && !isTestMember) {
                // 1.5查价过滤供应商
                List<Integer> allFilterSupplierTypes = publicConfigHelper.prePayRoomFilteSupplier();
                if (allFilterSupplierTypes != null && !allFilterSupplierTypes.isEmpty()) {
                    result.removeIf(item -> allFilterSupplierTypes.contains(item.getSupplierType()));
                }

                // 4星级以下1.5查价过滤配置供应商
                if (hotelInfo.getHotelSource().getStarRate() < 4) {
                    List<Integer> filterSuppliers = publicConfigHelper.hotelFilterSupplierType();
                    if (filterSuppliers != null && !filterSuppliers.isEmpty()) {
                        result.removeIf(item -> filterSuppliers.contains(item.getSupplierType()));
                    }
                }
            }
        }

        // 入住日期是当前日期的前一天，且离店日期是当天，认为是凌晨住的
        boolean isLateNightRoom = OrderHelper.isLateNightRoom(req.getArrivalDate(), LocalDateTime.now(), req.getDepartureDate());
        if (isLateNightRoom) {
            List<SupplierTypeEnum> supplierTypeEnums = Arrays.asList(
                    SupplierTypeEnum.CTRIP,
                    SupplierTypeEnum.MEI_TUAN,
                    SupplierTypeEnum.HUA_ZHU,
                    SupplierTypeEnum.JIN_JIANG,
                    SupplierTypeEnum.SHANG_MEI,
                    SupplierTypeEnum.DONG_CHENG,
                    SupplierTypeEnum.GE_LIN
            );

            result = result.stream()
                    .filter(p -> supplierTypeEnums.contains(SupplierTypeEnum.valueOf(p.getSupplierType())))
                    .collect(Collectors.toList());

            // 修正：使用正确的日期比较方法
            LocalDate nowDate = LocalDate.now();
            if (!req.getDepartureDate().toLocalDate().equals(nowDate)) {
                result.removeIf(x -> x.getSupplierType() == SupplierTypeEnum.GE_LIN.getValue());
            }
        }

        // 最后的AZGO过滤逻辑
        if (req.getIsAzgoFailedRetry() || filterSupplier.stream().noneMatch(i -> i.equals(SupplierTypeEnum.AZGO))) {
            result.removeIf(x -> x.getSupplierType() == SupplierTypeEnum.AZGO.getValue());
        }

        return result;
    }

    /**
     * 添加Azgo映射到结果列表中
     *
     * @param result 供应商酒店映射列表
     * @param sourceType 源供应商类型
     */
    private void addAzgoMapping(List<SupplierHotelMappingModel> result, SupplierTypeEnum sourceType) {
        // 查找指定供应商类型的映射
        SupplierHotelMappingModel baseMapping = result.stream()
                .filter(x -> x.getSupplierType() == sourceType.getValue())
                .findFirst()
                .orElse(null);

        if (baseMapping != null) {
            // 深拷贝基础映射对象
            SupplierHotelMappingModel azgoMapping = new SupplierHotelMappingModel(baseMapping);
            azgoMapping.setSupplierType(SupplierTypeEnum.AZGO.getValue());

            if (sourceType == SupplierTypeEnum.ZHEN_LV) {
                // 如果是真旅供应商，需要特殊处理酒店代码
                String hotelCode = azgoMapping.getSupplierHotelCode();
                if (hotelCode != null && hotelCode.startsWith("1-")) {
                    // 移除"1-"前缀
                    azgoMapping.setSupplierHotelCode(hotelCode.substring(2));
                    result.add(azgoMapping);
                }
                // 如果不是以"1-"开头，则不添加
            } else {
                // 其他供应商类型直接添加
                result.add(azgoMapping);
            }
        }
    }

    /**
     * 判断是否在小黑屋
     *
     * @param memberId 会员ID
     * @param hotelId 酒店ID
     * @param supplierType 供应商类型
     * @return true表示在小黑屋，false表示不在
     */
    protected boolean isInConfinementKey(String memberId, long hotelId, int supplierType) {
        try {
            String key = confinementKey(memberId, hotelId, supplierType);
            return cacheServices.hasKey(key);
        } catch (Exception e) {
            LogUtils.error(log, "检查小黑屋状态失败, memberId: {}, hotelId: {}, supplierType: {}",
                    e,memberId, hotelId, supplierType);
            return false;
        }
    }

    /**
     * 生成小黑屋的Redis Key
     *
     * @param memberId 会员ID
     * @param hotelId 酒店ID
     * @param supplierType 供应商类型
     * @return Redis Key
     */
    private String confinementKey(String memberId, long hotelId, int supplierType) {
        return String.format("HotelConfinement:%s:%d:%d", memberId, hotelId, supplierType);
    }

    /**
     * 查询超时时间(单元：秒)
     *
     * @param isDistribution 是否分销
     * @param isFromCreateJob 是否来自创建任务
     * @param memberId 会员ID
     * @param enterpriseId 企业ID
     * @return 超时时间(秒)
     */
    private BigDecimal queryHotelPriceTime(boolean isDistribution, boolean isFromCreateJob,
                                           Long memberId, Long enterpriseId) {
        if (isFromCreateJob) {
            return BigDecimal.valueOf(120);
        } else {
            BigDecimal timeout = publicConfigHelper.getBuildPolicyTimeout();

            try {
                if (isDistribution) {
                    // 获取企业全局配置
                    List<EnterpriseGlobalConfigTypeInfo> enterpriseGlobalConfigs =
                            enterpriseConfigBll.getEnterpriseGlobalConfigNew(enterpriseId,
                                    EnterpriseGlobalConfigEnum.QUERY_HOTEL_PRICE_TIME_OUT);

                    // 查找有效的配置值
                    Optional<EnterpriseGlobalConfigTypeInfo> validConfig = enterpriseGlobalConfigs.stream()
                            .filter(item -> item.getConfigType() == EnterpriseGlobalConfigEnum.QUERY_HOTEL_PRICE_TIME_OUT.getValue()
                                    && item.getIsValid())
                            .findFirst();

                    // 获取配置值，默认为5
                    String configValueStr = validConfig
                            .map(EnterpriseGlobalConfigTypeInfo::getConfigValue)
                            .orElse("5");

                    BigDecimal configValue = new BigDecimal(configValueStr);

                    if (configValue.compareTo(BigDecimal.ZERO) > 0) {
                        timeout = configValue.multiply(BigDecimal.valueOf(1000));
                    }
                }
            } catch (Exception ex) {
                LogUtils.error(log, "获取企业超时配置失败", ex,
                        String.format("memberId: %d, enterpriseId: %d", memberId, enterpriseId));
                // 发生异常时使用默认超时时间
            }

            return timeout.divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
        }
    }


    /**
     * 判断是否有信任服务价格 - Stream版本
     *
     * @param priceConfig 企业价格配置
     * @return 是否有信任服务价格
     */
    private boolean hasTrustServicePrice(GetEnterprisePriceConfigResDto priceConfig) {
        if (priceConfig == null ||
                priceConfig.getServicePriceConfigs() == null ||
                priceConfig.getServicePriceConfigs().isEmpty()) {
            return false;
        }

        return priceConfig.getServicePriceConfigs().stream()
                .anyMatch(config ->
                        (config.getServicePriceType() == ServicePriceTypeEnum.TRUST.getCode() ||
                                config.getServicePriceType() == ServicePriceTypeEnum.GROUP_TRUST.getCode()) &&
                                config.getChargeAmount().compareTo(BigDecimal.ZERO) > 0
                );
    }

    public void rebuildPolicy(List<RoomTypeInfoDto> roomTypes, boolean isDistribution,
                              PlatEnum platId, LocalDateTime checkinTime, long decryptedMemberId,
                              long enterpriseId, boolean showUniversityProtocol, int customerRoleType) {

        if (CollUtil.isEmpty(roomTypes)) {
            return;
        }

        LocalDateTime currentTime = LocalDateTime.now();

        if (!isDistribution) {
            boolean isTestMember = publicConfigHelper.getHotelTestMemberIds()
                    .contains(String.valueOf(decryptedMemberId));
            if (isTestMember) {
                return;
            }

            // 使用并行流处理房型
            roomTypes.parallelStream().forEach(room -> {
                room.setWindowAndFloorPeoplesDesc(removeFloor(room.getWindowAndFloorPeoplesDesc()));

                if (!CollUtil.isEmpty(room.getPolicyInfos())) {
                    room.getPolicyInfos().parallelStream().forEach(policyInfo -> {
                        // 大床/双床处理
                        if ("大床".equals(room.getBedType()) || "双床".equals(room.getBedType())) {
                            String policyName = policyInfo.getPolicyName();
                            if (StringUtils.hasText(policyName)) {
                                policyInfo.setPolicyName(Pattern.compile("\\([^)]*\\)").matcher(policyName).replaceAll(""));
                            }
                        }

                        // 高校教师学生特惠标签处理
                        if (showUniversityProtocol) {
                            policyInfo.getPolicyTags().removeIf(item -> item.contains("协议价"));
                            if (customerRoleType != 0) {
                                String tag = customerRoleType == 1 ? "教师特惠" : "学生特惠";
                                if (!policyInfo.getPolicyTags().contains(tag)) {
                                    policyInfo.getPolicyTags().add(tag);
                                }
                            }
                        }

                        // 取消政策描述解析
                        processCancelPolicy(policyInfo, room, currentTime, checkinTime);
                    });
                }
            });
        }

        // 分销平台处理
        if (PlatEnum.DISTRIBUTION == platId) {
            roomTypes.parallelStream().forEach(room -> {
                if (!CollUtil.isEmpty(room.getPolicyInfos())) {
                    room.getPolicyInfos().parallelStream().forEach(policyInfo -> {
                        policyInfo.getPolicyTags().removeIf(item ->
                                item.contains("协议价") || item.contains("会员价"));
                    });
                }
            });
        }
    }

    private void processCancelPolicy(RoomTypePolicyInfo policyInfo, RoomTypeInfoDto room,
                                     LocalDateTime currentTime, LocalDateTime checkinTime) {

        // 信任房型且包含协议价标签
        if (room.isTrust() && policyInfo.getPolicyTags().stream().anyMatch(item -> item.contains("协议价"))) {
            if (policyInfo.getCancelRule() != CancelRuleEnum.NO_CANCEL.getValue()) {
                if (policyInfo.getLastCancelTime() != null) {
                    String hour = String.format("%02d", policyInfo.getLastCancelTime().getHour());
                    String minute = String.format("%02d", policyInfo.getLastCancelTime().getMinute());
                    policyInfo.setCancelDesc("限时取消");
                    policyInfo.setCancelRulePolicyDec(
                        String.format("在入住当日%s点%s分之前如未入住，可随时免费取消，若过时取消将收取全额房费。", hour, minute)
                    );
                }
            } else {
                policyInfo.setCancelDesc("不可取消");
            }
            return;
        }

        // 免费退产品
        if (IncomeTypeEnum.MAKE_FEEL_REFUND.getValue() == policyInfo.getIncomeType()) {
            policyInfo.setCancelDesc("随时退订或提前离店，全额退款");
            policyInfo.setCancelRulePolicyDec("在入住当日23点59分之前如未入住，可随时免费取消，若过时取消将收取全额房费。");
            policyInfo.setLastCancelTime(LocalDateTime.of(checkinTime.toLocalDate(),
                    java.time.LocalTime.of(23, 59, 0)));
            policyInfo.setHighlightCancelDescTag(true);
            policyInfo.setCancelRule(CancelRuleEnum.FREE_CANCEL.getValue());
        }
        // 取消险
        else if (IncomeTypeEnum.MAKE_CANCEL_INSURE.getValue() == policyInfo.getIncomeType() ||
                (policyInfo.getInsureInfos() != null &&
                        policyInfo.getInsureInfos().stream().anyMatch(it -> "赠送取消险".equals(it.getInsureTitle())))) {
            policyInfo.setCancelDesc("未入住随时可退");
        }
        // 推荐房型
        else if (IncomeTypeEnum.RECOMMEND_ROOM_TYPE.getValue() == policyInfo.getIncomeType()) {
            policyInfo.setCancelDesc("入住当天23:59前免费取消");
            policyInfo.setCancelRulePolicyDec("在入住当日23点59分之前如未入住，可随时免费取消，若过时取消将收取全额房费。");
            policyInfo.setLastCancelTime(LocalDateTime.of(checkinTime.toLocalDate(),
                    java.time.LocalTime.of(23, 59, 0)));
            policyInfo.setCancelRule(CancelRuleEnum.FREE_CANCEL.getValue());
            policyInfo.setHighlightCancelDescTag(true);
        }
        // 房型包装
        else if (IncomeTypeEnum.MAKE_ROOM_TYPE.getValue() == policyInfo.getIncomeType()) {
            if (policyInfo.getCancelRule() == CancelRuleEnum.NO_CANCEL.getValue()) {
                policyInfo.setCancelDesc("不可取消");
            } else {
                if (policyInfo.getOrgLastCancelTime() != null &&
                        policyInfo.getOrgLastCancelTime().getYear() != 1 &&
                        policyInfo.getOrgLastCancelTime().getYear() != 1900) {

                    LocalDateTime lastCancelTime = policyInfo.getOrgLastCancelTime().plusHours(2);
                    LocalDateTime upperLimit = LocalDateTime.of(
                            policyInfo.getOrgLastCancelTime().toLocalDate(),
                            java.time.LocalTime.of(22, 0, 0));
                    LocalDateTime lowerLimit = currentTime.plusHours(1);

                    if (lastCancelTime.isAfter(upperLimit)) {
                        lastCancelTime = upperLimit;
                    }
                    if (lastCancelTime.isBefore(lowerLimit)) {
                        lastCancelTime = lowerLimit;
                    }
                    buildCancelRuleDescByCancelTime(policyInfo, lastCancelTime, currentTime, checkinTime);
                }
            }
        }
        // 协议价处理
        else if (isNotSpecialIncomeType(policyInfo) &&
                policyInfo.getPolicyTags().stream().anyMatch(item -> item.contains("协议价"))) {
            handleAgreementPrice(policyInfo);
        }
        // 会员价处理
        else if (isNotSpecialIncomeType(policyInfo) &&
                policyInfo.getPolicyTags().stream().anyMatch(item -> item.contains("会员价"))) {
            handleMemberPrice(policyInfo);
        }
        // 常规政策
        else {
            handleRegularPolicy(policyInfo, currentTime, checkinTime);
        }
    }

    private void handleAgreementPrice(RoomTypePolicyInfo policyInfo) {
        if (policyInfo.getCancelRule() != CancelRuleEnum.NO_CANCEL.getValue()) {
            if (policyInfo.getLastCancelTime() != null) {
                String hour = String.format("%02d", policyInfo.getLastCancelTime().getHour());
                String minute = String.format("%02d", policyInfo.getLastCancelTime().getMinute());
                policyInfo.setCancelDesc("限时取消");
                policyInfo.setCancelRulePolicyDec(
                        String.format("在入住当日%s点%s分之前如未入住，可随时免费取消，若过时取消将收取全额房费。", hour, minute)
                );
            }
            policyInfo.setModifyCancelAndConfirm(false);
        } else {
            policyInfo.setCancelDesc("不可取消");
        }
    }

    private void handleMemberPrice(RoomTypePolicyInfo policyInfo) {
        if (policyInfo.getCancelRule() != CancelRuleEnum.NO_CANCEL.getValue()) {
            if (policyInfo.getLastCancelTime() != null) {
                String hour = String.format("%02d", policyInfo.getLastCancelTime().getHour());
                String minute = String.format("%02d", policyInfo.getLastCancelTime().getMinute());
                policyInfo.setCancelDesc("限时取消");
                policyInfo.setCancelRulePolicyDec(
                    String.format("在入住当日%s点%s分之前如未入住，可随时免费取消，若过时取消将收取全额房费。", hour, minute));
            }
            policyInfo.setModifyCancelAndConfirm(false);
        } else {
            policyInfo.setCancelDesc("不可取消");
        }
    }

    private void handleRegularPolicy(RoomTypePolicyInfo policyInfo, LocalDateTime currentTime, LocalDateTime checkinTime) {
        if (policyInfo.getCancelRule() == CancelRuleEnum.NO_CANCEL.getValue()) {
            policyInfo.setCancelDesc("不可取消");
        } else {
            if (policyInfo.getOrgLastCancelTime() != null &&
                    policyInfo.getOrgLastCancelTime().getYear() != 1 &&
                    policyInfo.getOrgLastCancelTime().getYear() != 1900) {

                LocalDateTime lastCancelTime = policyInfo.getOrgLastCancelTime().minusHours(2);
                buildCancelRuleDescByCancelTime(policyInfo, lastCancelTime, currentTime, checkinTime);
            }
        }
    }

    private boolean isNotSpecialIncomeType(RoomTypePolicyInfo policyInfo) {
        IncomeTypeEnum incomeType = IncomeTypeEnum.valueOf(policyInfo.getIncomeType());
        return incomeType != IncomeTypeEnum.RECOMMEND_ROOM_TYPE &&
                incomeType != IncomeTypeEnum.MAKE_ROOM_TYPE &&
                incomeType != IncomeTypeEnum.MAKE_FEEL_REFUND &&
                incomeType != IncomeTypeEnum.MAKE_CANCEL_INSURE;
    }

    private void buildCancelRuleDescByCancelTime(RoomTypePolicyInfo policyInfo, LocalDateTime lastCancelTime,
                                                 LocalDateTime currentTime, LocalDateTime checkinTime) {
        // 计算时间差，向上取整到0.5小时
        double hourDiff = Math.ceil(Duration.between(currentTime, lastCancelTime).toMinutes() / 30.0) * 0.5;

        if (hourDiff < 0) {
            policyInfo.setCancelDesc("不可取消");
            policyInfo.setCancelRulePolicyDec("不可取消");
        } else if (hourDiff > 0 && hourDiff < 1) {
            policyInfo.setCancelDesc("限时取消");
            policyInfo.setCancelRulePolicyDec("订单确认后30分钟内免费取消");
            policyInfo.setLastCancelTime(currentTime.plusMinutes(30));
            policyInfo.setCancelRule(CancelRuleEnum.TIME_LIMITED_CANCEL.getValue());
        } else if (hourDiff == 1) {
            policyInfo.setCancelDesc("限时取消");
            policyInfo.setCancelRulePolicyDec("订单确认后1小时内免费取消");
            policyInfo.setLastCancelTime(currentTime.plusHours(1));
            policyInfo.setCancelRule(CancelRuleEnum.TIME_LIMITED_CANCEL.getValue());
        } else {
            policyInfo.setCancelDesc("限时取消");

            LocalDate checkinDate = checkinTime.toLocalDate();
            LocalDate lastCancelDate = lastCancelTime.toLocalDate();

            if (checkinDate.isEqual(lastCancelDate)) {
                policyInfo.setCancelRulePolicyDec(
                        String.format("在入住当日%s点%s分之前如未入住，可随时免费取消，若过时取消将收取全额房费。",
                                lastCancelTime.getHour(),
                                lastCancelTime.getMinute()));
            } else {
                policyInfo.setCancelRulePolicyDec(
                        String.format("在%s日%s点%s分之前如未入住，可随时免费取消，若过时取消将收取全额房费。",
                                lastCancelDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                                lastCancelTime.getHour(),
                                lastCancelTime.getMinute()));
            }

            policyInfo.setLastCancelTime(LocalDateTime.of(
                    checkinTime.toLocalDate(),
                    LocalTime.of(lastCancelTime.getHour(), lastCancelTime.getMinute(), 0)));
            policyInfo.setCancelRule(CancelRuleEnum.TIME_LIMITED_CANCEL.getValue());
        }
    }

    private String removeFloor(String windowAndFloorPeoplesDesc) {
        if (!StringUtils.hasText(windowAndFloorPeoplesDesc)) {
            return windowAndFloorPeoplesDesc;
        }

        String substringToRemove = "层";
        int index = windowAndFloorPeoplesDesc.indexOf(substringToRemove);

        if (index != -1) {
            int spaceIndex = windowAndFloorPeoplesDesc.lastIndexOf(' ', index);
            if (spaceIndex != -1) {
                return windowAndFloorPeoplesDesc.substring(0, spaceIndex + 1) +
                        windowAndFloorPeoplesDesc.substring(index + substringToRemove.length());
            } else {
                return windowAndFloorPeoplesDesc.substring(index + substringToRemove.length());
            }
        } else {
            return windowAndFloorPeoplesDesc;
        }
    }
}
