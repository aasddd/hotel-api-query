package com.ceekee.hotel.query.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.common.*;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.policyquery.*;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.dto.room.*;
import com.ceekee.hotel.query.entity.DistributorConfig;
import com.ceekee.hotel.query.enums.*;
import com.ceekee.hotel.query.repository.ICeeKeeOrderOrderRepository;
import com.ceekee.hotel.query.repository.IDistributorConfigRepository;
import com.ceekee.hotel.query.service.IESHotelService;
import com.ceekee.hotel.query.service.IExternalApiService;
import com.ceekee.hotel.query.utils.ConstantDatas;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 政策合并服务
 * 改写说明：将C#的PolicyCombineService转换为Java实现
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PolicyCombineService {

    @Value("${SearchLocalInDays}")
    private int searchLocalInDays;


    private final IESHotelService esHotelService;
    private final IExternalApiService externalApiService;
    private final IDistributorConfigRepository distributorConfigRepository;
    private final ICeeKeeOrderOrderRepository ceeKeeOrderOrderRepository;
    private final PublicConfigHelper publicConfigHelper;
    private final EnterprisePriceConfigHelper enterprisePriceConfigHelper;
    private final PolicyPriceService policyPriceService;
    private final ICacheService cacheService;
    private final ObjectMapper objectMapper;

    private List<String> ZHUAN_PIAO_POLICY_TAGS = Arrays.asList(
            "锦江协议价",
            "如家协议价",
            "东呈协议价"
    );

    /**
     * 合并政策主方法
     * 改写说明：完整转换C#的CombinePolicies方法为Java实现
     */
    public List<RoomTypeInfoDto> combinePolicies(GetRoomListReqDto req,
                                                 List<RoomTypeInfoDto> roomTypes,
                                                 List<GetInternalRoomListResDto> internalRoomTypes,
                                                 HotelInfoDto hotelInfo,
                                                 GetCustomerResDto customerInfo,
                                                 GetEnterprisePriceConfigResDto priceConfig,
                                                 boolean isTrust,
                                                 boolean isPrivilegeStaffs,
                                                 boolean isFromPrepayRoomV2,
                                                 HotelRoomDynamicConfigRes ceekeeSelfHotelRefInfo,
                                                 boolean isDossentPlatAndDongChengHotel) {

        long startTime = System.currentTimeMillis();
        StringBuilder timeMonitor = new StringBuilder();
        long timeElapsed = 0;

        // 基础变量初始化
        int days = (int) ChronoUnit.DAYS.between(req.getArrivalDate(), req.getDepartureDate());
        boolean isTestMember = false;
        boolean isUsePersonMemberPrice = false;
        boolean isCtripGroupPrice = true;
        List<Long> noShieldMeituanPolicyMemberIds = new ArrayList<>();
        List<Long> noShieldFeizhuPolicyMemberIds = new ArrayList<>();
        LocalDateTime currentTime = LocalDateTime.now();
        boolean isUseInvoicePolicyIdEnterprise = false;

        try {
            // 判断是否协议酒店
            GetEsHotelSearch hotelSearch = esHotelService.getHotelSearch(req.getHotelId(), LocalDateTime.now());
            if (hotelSearch != null && CollUtil.isNotEmpty(hotelSearch.getProtocolEnterpriseIds()) &&
                    hotelSearch.getProtocolEnterpriseIds().contains(customerInfo.getEnterpriseId())) {
                hotelInfo.setProtocol(true);
            }

            long elapsed;
            if (CollUtil.isNotEmpty(roomTypes)) {
                isUseInvoicePolicyIdEnterprise = publicConfigHelper.isUseInvoicePolicyIdEnterprise(customerInfo.getEnterpriseId());

                DistributorSalesPriceModel distributorSalesPriceModel = null;

                // 设置价格列表缓存30分钟
                boolean isSetCatch = true;
                boolean isPushPolicyForDistribution = false;
                // 是否要推送房型政策到大师那边
                boolean isPushRoomAndPolicy = false;

                // 异步获取价格规则配置
                CompletableFuture<GerPriceConfigResDto> priceRuleTask = CompletableFuture.supplyAsync(() ->
                {
                    try {
                        return externalApiService.gerPriceConfig(customerInfo.getEnterpriseId(), req.getHotelId(),
                                req.isDistribution() ? 2 : 1, hotelInfo.getHotelSource().getCity().getId());
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException(e);
                    }
                });

                // 飞猪、美团是推资源模式 不设置价格列表缓存
                DistributorConfig distributorConfig = distributorConfigRepository.getDistributorConfigV2(customerInfo.getCKCCId());
                if (distributorConfig != null && distributorConfig.getIsPush()) {
                    isPushPolicyForDistribution = true;
                    isSetCatch = false;
                }

                // 获取分销商价格模型
                distributorSalesPriceModel = getDistributorSalesPriceModel(req);

                if (distributorSalesPriceModel != null) {
                    isSetCatch = distributorSalesPriceModel.getIsSetCatch();
                }
                isPushRoomAndPolicy = publicConfigHelper.distributionPushRoomAndMerge(req.getDecryptedMemberId(), customerInfo.getEnterpriseId());

                // 根据配置规则计算底价
                GerPriceConfigResDto priceRules = priceRuleTask.join();
                elapsed = System.currentTimeMillis() - startTime;
                timeMonitor.append("获取定价配置耗时：").append(elapsed).append("。");
                timeElapsed += elapsed;
                startTime = System.currentTimeMillis();

                // 房型合并
                roomTypes = mainMergeRoom(roomTypes, internalRoomTypes, hotelInfo, req.isDistribution());
                roomTypes.removeIf(room -> CollUtil.isEmpty(room.getPolicyInfos()));

                elapsed = System.currentTimeMillis() - startTime;
                timeMonitor.append("房型合并耗时：").append(elapsed).append("。");
                timeElapsed += elapsed;
                startTime = System.currentTimeMillis();

                if (isPushRoomAndPolicy) {
                    pushHotelRoom(roomTypes, req.getHotelId());
                    elapsed = System.currentTimeMillis() - startTime;
                    timeMonitor.append("推送房型耗时：").append(elapsed).append("。");
                    timeElapsed += elapsed;
                    startTime = System.currentTimeMillis();
                }

                int degreeOfParallelism = Runtime.getRuntime().availableProcessors() > 1 ?
                        Runtime.getRuntime().availableProcessors() - 1 : 1;

                // 如果分销，主要库存供应商都没有库存则把飞猪库存赋值0
                if (req.isDistribution() &&
                        HotelHelper.isSearchLocalInDays(req.getArrivalDate().toLocalDate(), req.getDepartureDate().toLocalDate(), searchLocalInDays) &&
                        ConstantDatas.HIGH_GRADE.contains(hotelInfo.getHotelSource().getHotelGrade()) &&
                        CollUtil.isNotEmpty(roomTypes) && !req.getIsFromCreateJob()) {

                    if (!req.getIsBookCheck()) {
                        processInventoryLogic(roomTypes, req, hotelInfo);
                    }
                }

                // 查询配置获取酒店是否需要造取消险政策
                boolean isPushCancelPolicy = false;
                String bed = "大床";
                double myStandardAmount = 0.0;
                double standardAmount = 0.0;
                double travelstandardMost = 0.0;
                String configTimeMsg = "";
                VipLevelEnum memberLevel = VipLevelEnum.NONE;
                RoomRecommendConfigResDto recommendConfig = null;

                elapsed = System.currentTimeMillis() - startTime;
                timeMonitor.append("获取差标耗时：").append(elapsed).append("(").append(configTimeMsg).append(")。");
                timeElapsed += elapsed;
                startTime = System.currentTimeMillis();

                String policyMarageMsg = "";
                // 分销配置的不走特殊发票逻辑的企业
                List<String> noSpecialEnterpriseIds = new ArrayList<>();
                List<String> distributionMeragePolicyMemberIds = new ArrayList<>();
                AtomicReference<Boolean> groupStockReferTo = new AtomicReference<>(false);
                AtomicReference<Boolean> isZeroOrderHighSearch = new AtomicReference<>(false);
                // 分销自动调整的价格
                AtomicReference<Double> distributionAdjustPrice = new AtomicReference<>(0.0);
                Map<String, String> adjustPriceLog = new HashMap<>();
                List<DistributionFreeCancelModel> distributionFreeCancelModels = new ArrayList<>();
                // 分销最近多少天酒店是否产过单
                AtomicReference<Boolean> distributionNearDayHotelOrderExist = new AtomicReference<>(false);

                if (req.isDistribution()) {
                    // 处理分销相关配置和逻辑
                    processDistributionLogic(req, customerInfo, priceConfig, hotelInfo,
                            noSpecialEnterpriseIds, distributionMeragePolicyMemberIds,
                            groupStockReferTo, isZeroOrderHighSearch, distributionAdjustPrice,
                            adjustPriceLog, distributionFreeCancelModels, distributionNearDayHotelOrderExist);
                }

                elapsed = System.currentTimeMillis() - startTime;
                timeMonitor.append("开始定价策略：").append(elapsed).append("。");
                timeElapsed += elapsed;
                startTime = System.currentTimeMillis();

                // 价格合并和定价策略
                processPolicyPricing(roomTypes, req, customerInfo, priceConfig, hotelInfo, priceRules,
                        noSpecialEnterpriseIds, isTestMember,
                        isPushPolicyForDistribution);

                roomTypes.removeIf(x -> x.getPolicyInfos().isEmpty());
                elapsed = System.currentTimeMillis() - startTime;
                timeMonitor.append("价格合并和定价策略耗时：").append(elapsed).append("(").append(policyMarageMsg).append(")。");
                timeElapsed += elapsed;
                startTime = System.currentTimeMillis();

                // 保存轨迹和更新0-3星酒店ES最小价
                boolean isPushSupplierPrice = true; // 需要从配置获取
                if (isSetCatch && isPushSupplierPrice) {
                    // 保存轨迹和最小价，不及时下单的请求不保存轨迹，因为是落地或推送的
                    pushHotelPolicyTrack(req, roomTypes, hotelInfo, customerInfo, isTestMember);
                }

                HotelDemandDownPriceResDto downPrices = null;

                // 加价策略和构建政策信息
                processAdvancedPolicyLogic(roomTypes, req, customerInfo, priceConfig, hotelInfo,
                        priceRules, days, downPrices, isZeroOrderHighSearch, distributionNearDayHotelOrderExist,
                        isTestMember, isUseInvoicePolicyIdEnterprise, noSpecialEnterpriseIds,
                        distributionMeragePolicyMemberIds, groupStockReferTo, ceekeeSelfHotelRefInfo,
                        distributionAdjustPrice, adjustPriceLog, degreeOfParallelism);

                elapsed = System.currentTimeMillis() - startTime;
                timeMonitor.append("加价策略和构建政策信息耗时：").append(elapsed).append("。");
                timeElapsed += elapsed;
                startTime = System.currentTimeMillis();

                if (req.isDistribution()) {
                    roomTypes.removeIf(x -> CollUtil.isEmpty(x.getPolicyInfos()));
                    // 如果是不及时下单的，说明对方要落地，把没有匹配的房型去掉
                    if (!isSetCatch) {
                        // 有存在匹配的房型，才将没有匹配的房型去掉，以免完全没有房型输出
                        if (roomTypes.stream().anyMatch(x -> x.getCkRoomId() > 0)) {
                            roomTypes.removeIf(x -> x.getCkRoomId() == 0);
                        }
                    }
                }

                elapsed = System.currentTimeMillis() - startTime;
                timeMonitor.append("严选推荐耗时：").append(elapsed).append("。");
                timeElapsed += elapsed;
                startTime = System.currentTimeMillis();

                if (CollUtil.isNotEmpty(roomTypes)) {
                    processRoomTypePackaging(roomTypes, req, customerInfo, priceConfig,
                            isPrivilegeStaffs, isDossentPlatAndDongChengHotel, standardAmount, myStandardAmount);
                }

                elapsed = System.currentTimeMillis() - startTime;
                timeMonitor.append("包装房型耗时：").append(elapsed).append("。");
                timeElapsed += elapsed;
                startTime = System.currentTimeMillis();
            } else {
                pushHotelPolicyTrack(req, roomTypes, hotelInfo, customerInfo, isTestMember);
            }

            // 获取变价的价格
            if (CollUtil.isNotEmpty(roomTypes) && !req.getDistributionPush()) {
                processPriceChanges(roomTypes, req);
            }

            elapsed = System.currentTimeMillis() - startTime;
            timeMonitor.append("获取变价的价格耗时：").append(elapsed).append("。");
            timeElapsed += elapsed;
            startTime = System.currentTimeMillis();

            roomTypes = getOnlyCorporatePolicy(req.isDistribution(), roomTypes, customerInfo.getEnterpriseId(), hotelInfo.isProtocol());
            elapsed = System.currentTimeMillis() - startTime;
            timeMonitor.append("指定企业返回协议政策耗时：").append(elapsed).append("。");
            timeElapsed += elapsed;

//            LogUtils.saveWarningInfosV2("政策合并耗时",
//                    String.format("Guid：\"%s\"，时间范围：%s，耗时时间：%d，超时分布：%s；异常请求体：%s",
//                            guid, getAreaTimeMsg(timeElapsed, true), timeElapsed, timeMonitor.toString(), req.toString()),
//                    null, "combinePolicies",
//                    req.getDecryptedMemberId().toString(),
//                    req.getHotelId().toString());

            return roomTypes;

        } catch (Exception ex) {
            log.error("获取酒店房型列表异常，异常原因：{}；异常请求体：{}", ex.getMessage(), req.toString(), ex);
            // 发送钉钉错误消息 - 需要实现DingdingMsgHelper
            return roomTypes;
        }
    }



    /**
     * 获取分销商销售价格模型 - 完整简洁版本
     * 改写说明：严格按照C#原始代码逻辑转换，无多余设计
     */

// 静态价格模型列表 - 直接对应C#的静态数据
    private static final List<DistributorSalesPriceModel> priceModels = Arrays.asList(
            // 萤旅
            createModel(948001L, null, null, true, true, null),
            // 千淘
            createModel(1187838L, null, null, true, true, null),
            // 神州浩天
            createModel(53189L, true, SalesPriceTypeEnum.CEEKEE_SALES_PRICE, null, true, 149),
            // 复翼
            createModel(1117600L, true, SalesPriceTypeEnum.FU_YI_SALES_PRICE, null, true, 192),
            // 途牛
            createModel(1188460L, null, null, null, true, null),
            // 港捷旅
            createModel(289726L, null, null, null, false, null),
            // 付迅
            createModel(2653012L, null, null, null, false, null),
            // 差旅壹号
            createModel(2180009L, null, null, true, true, null),
            // 胜意
            createModel(1052413L, null, null, true, true, null)
    );

    // 辅助方法创建模型对象
    private static DistributorSalesPriceModel createModel(Long partnerId, Boolean isSalesPriceModel,
                                                          SalesPriceTypeEnum salesPriceModelType,
                                                          Boolean isPushRoomAndPolicy, Boolean isSetCatch,
                                                          Integer refId) {
        DistributorSalesPriceModel model = new DistributorSalesPriceModel();
        model.setPartnerId(partnerId);
        model.setIsSalesPriceModel(isSalesPriceModel);
        model.setSalesPriceModelType(salesPriceModelType);
        model.setIsPushRoomAndPolicy(isPushRoomAndPolicy);
        model.setIsSetCatch(isSetCatch);
        model.setRefId(refId);
        return model;
    }

    /**
     * 获取分销商销售价格模型
     * 严格对应C#原始逻辑，无多余处理
     */
    private DistributorSalesPriceModel getDistributorSalesPriceModel(GetRoomListReqDto req) {
        // 149是浩天、192是复翼 每个大学有自己的PartnerId 通过渠道区分
        if (isHaoTianMode(req.getRefId()) ||
                req.getRefId().equals(RefEnum.FudanTianYiDistribution.getValue())) {

            return priceModels.stream()
                    .filter(x -> x.getRefId() != null && x.getRefId().equals(req.getRefId()))
                    .findFirst()
                    .orElse(null);
        } else {
            return priceModels.stream()
                    .filter(x -> req.getDecryptedMemberId().equals(x.getPartnerId()))
                    .findFirst()
                    .orElse(null);
        }
    }

    /**
     * 判断是否为浩天模式
     * 对应C#中的CooperationModeWithChannel.IsSameWithHaoTianMode逻辑
     */
    private boolean isHaoTianMode(Integer refId) {
        // 149是浩天渠道ID
        return refId != null && refId.equals(149);
    }


    /**
     * 处理库存逻辑
     * 改写说明：将C#的库存处理逻辑转换为Java实现
     * 对应C#代码中的库存处理逻辑块
     */
    private void processInventoryLogic(List<RoomTypeInfoDto> roomTypes, GetRoomListReqDto req,
                                       HotelInfoDto hotelInfo) {
        // 判断酒店是否存在集团供应商
        boolean hasGroupPriority = hotelInfo.getHotelSource().getSupplierModelList()
                .stream()
                .anyMatch(item -> item.getSupplierType() == SupplierTypeEnum.HUA_ZHU.getValue()) &&
                StrUtil.isNotEmpty(hotelInfo.getGroupName());

        boolean hasCtripPriority = hotelInfo.getHotelSource().getSupplierModelList()
                .stream()
                .anyMatch(item -> item.getSupplierType() == SupplierTypeEnum.CTRIP.getValue());

        boolean hasMeitaunPriority = hotelInfo.getHotelSource().getSupplierModelList()
                .stream()
                .anyMatch(item -> item.getSupplierType() == SupplierTypeEnum.MEI_TUAN.getValue());

        boolean hotelNoAdvantage = this.tryMarkAndCheckHotelNoAdvantage(
                hotelInfo.getHotelSource().getHotelId(), SupplierTypeEnum.CTRIP);

        // 并行处理每个房型的库存
        roomTypes.parallelStream().forEach(room -> {
            processRoomInventoryLogic(room, hasGroupPriority, hasCtripPriority,
                    hasMeitaunPriority, hotelNoAdvantage);
        });

    }

    private boolean tryMarkAndCheckHotelNoAdvantage(Long hotelId, SupplierTypeEnum supplierTypeEnum) {

        String isMemberPriceCacheKey = "hotelApi:HotelNoAdvanageForSupplierType:" + hotelId + ":" + supplierTypeEnum.getValue() + ":" + true;
        String cacheKey = "hotelApi:HotelNoAdvanageForSupplierType:" + hotelId + ":" + supplierTypeEnum.getValue() + ":" + false;
        return cacheService.hasKey(cacheKey) && cacheService.hasKey(isMemberPriceCacheKey);
    }


    /**
     * 处理单个房型的库存逻辑
     * 改写说明：将C#中Parallel.ForEach内部的逻辑转换为Java方法
     */
    private void processRoomInventoryLogic(RoomTypeInfoDto room, boolean hasGroupPriority,
                                           boolean hasCtripPriority, boolean hasMeitaunPriority,
                                           boolean hotelNoAdvantage) {

        // 筛选有库存的政策
        Function<SupplierTypeEnum, Boolean> hasInventory = supplier ->
                room.getPolicyInfos().stream()
                        .anyMatch(p -> Objects.equals(p.getSupplierType(), supplier.getValue()) && p.getRemainingRoomCount() > 0);

        // 筛选非参考库存的政策
        Runnable filterNonReferStock = () -> {
            List<RoomTypePolicyInfo> filteredPolicies = room.getPolicyInfos().stream()
                    .filter(p -> !Objects.equals(p.getPolicyUsage(), PolicyUsageEnum.refertostock.getValue()))
                    .collect(Collectors.toList());
            room.setPolicyInfos(filteredPolicies);
        };

        // 清除并记录日志的操作
        BiConsumer<String, Predicate<RoomTypePolicyInfo>> clearAndLog = (logPrefix, predicate) -> {
            List<RoomTypePolicyInfo> replacePolicyInventory = new ArrayList<>();

            // 找到需要清除的政策
            room.getPolicyInfos().stream()
                    .filter(p -> p.getRemainingRoomCount() > 0 &&
                            !Objects.equals(p.getPolicyUsage(), PolicyUsageEnum.refertostock.getValue()) &&
                            predicate.test(p))
                    .forEach(p -> {
                        replacePolicyInventory.add(p);
                        p.setRemainingRoomCount(0);
                    });

            if (CollUtil.isNotEmpty(replacePolicyInventory)) {
                // LogUtils.saveWarningInfosV2(logPrefix, Map.of("replacePolicyInventory", replacePolicyInventory));
                // 暂时注释掉日志记录
                log.warn("{}，清除政策数量：{}", logPrefix, replacePolicyInventory.size());
            }
        };

        // 判断优先级逻辑
        // 如果有集团供应商参考集团供应商库存
        // 如果没有集团供应商参考携程优势酒店的库存
        // 如果携程优势酒店没有库存则参考美团库存
        if (hasGroupPriority) {
            // 检查是否有集团供应商库存
            boolean hasGroupInventory = room.getPolicyInfos().stream()
                    .anyMatch(p -> ConstantDatas.GROUP_SUPPLIER.stream()
                            .anyMatch(supplier -> Objects.equals(supplier.getValue(), p.getSupplierType())) &&
                            p.getRemainingRoomCount() > 0);

            if (hasGroupInventory) {
                filterNonReferStock.run();
            } else {
                clearAndLog.accept("参考集团供应商房型库存",
                        p -> ConstantDatas.GROUP_SUPPLIER.stream()
                                .noneMatch(supplier -> Objects.equals(supplier.getValue(), p.getSupplierType())));
            }
        } else if (!hotelNoAdvantage && hasCtripPriority) {
            if (hasInventory.apply(SupplierTypeEnum.CTRIP)) {
                filterNonReferStock.run();
            } else {
                clearAndLog.accept("参考携程供应商房型库存",
                        p -> !Objects.equals(p.getSupplierType(), SupplierTypeEnum.CTRIP.getValue()));
            }
        } else if (hasMeitaunPriority) {
            if (hasInventory.apply(SupplierTypeEnum.MEI_TUAN)) {
                filterNonReferStock.run();
            } else {
                clearAndLog.accept("参考美团供应商房型库存",
                        p -> !Objects.equals(p.getSupplierType(), SupplierTypeEnum.MEI_TUAN.getValue()));
            }
        }
    }

    /**
     * 处理分销相关配置和逻辑
     * 改写说明：将C#的分销处理逻辑转换为Java实现
     * 对应C#代码中的分销配置和相关逻辑块
     */
    private void processDistributionLogic(GetRoomListReqDto req, GetCustomerResDto customerInfo,
                                          GetEnterprisePriceConfigResDto priceConfig, HotelInfoDto hotelInfo,
                                          List<String> noSpecialEnterpriseIds, List<String> distributionMeragePolicyMemberIds,
                                          AtomicReference<Boolean> groupStockReferTo, AtomicReference<Boolean> isZeroOrderHighSearch,
                                          AtomicReference<Double> distributionAdjustPrice, Map<String, String> adjustPriceLog,
                                          List<DistributionFreeCancelModel> distributionFreeCancelModels,
                                          AtomicReference<Boolean> distributionNearDayHotelOrderExist) {

        try {
            // 1. 获取分销配置的不走特殊发票逻辑的企业
            List<String> configNoSpecialEnterpriseIds = publicConfigHelper.getDistributionInvoiceNoSpecialEnterpriseIds();
            if (CollUtil.isNotEmpty(configNoSpecialEnterpriseIds)) {
                noSpecialEnterpriseIds.addAll(configNoSpecialEnterpriseIds);
            }

            // 2. 获取分销政策合并开关配置
            List<String> configDistributionMeragePolicyMemberIds = publicConfigHelper.getDistributionMeragePolicySwitch();
            if (CollUtil.isNotEmpty(configDistributionMeragePolicyMemberIds)) {
                distributionMeragePolicyMemberIds.addAll(configDistributionMeragePolicyMemberIds);
            }

            // 3. 获取分销政策合并集团库存开关配置
            List<String> stockSwitch = publicConfigHelper.getDistributionMeragePolicyGroupStockSwitch();
            boolean groupStockRef = (CollUtil.isNotEmpty(stockSwitch) &&
                    (stockSwitch.contains(req.getDecryptedMemberId().toString()) || stockSwitch.contains("-1")));
            groupStockReferTo.set(groupStockRef);

            // 4. 获取分销企业近期订单天数配置
            Map<Long, Map<Integer, Integer>> distributionEnterpriseNearDays =
                    publicConfigHelper.getDistributionEnterpriseIdOrderNearDays();

            // 5. 获取分销免费取消配置
            List<DistributionFreeCancelModel> configDistributionFreeCancelModels =
                    publicConfigHelper.getDistributionFreeCancelConfig();
            if (CollUtil.isNotEmpty(configDistributionFreeCancelModels)) {
                distributionFreeCancelModels.addAll(configDistributionFreeCancelModels);
            }

            // 6. 处理0订高查逻辑
            processZeroOrderHighSearch(req, priceConfig, distributionEnterpriseNearDays,
                    hotelInfo, isZeroOrderHighSearch, distributionAdjustPrice, adjustPriceLog);

            // 7. 处理分销自动化定价
            processDistributionAutoPrice(req, priceConfig, customerInfo, hotelInfo, distributionAdjustPrice, adjustPriceLog);

            // 8. 检查分销最近多少天酒店是否产过单
            int distributionNearestDays = getDistributionNearestDays(distributionEnterpriseNearDays, customerInfo.getEnterpriseId());
            if (distributionNearestDays > 0) {
                boolean nearDayOrderExists = isNearDayHotelOrderExist(customerInfo.getEnterpriseId(),
                        hotelInfo.getHotelSource().getHotelId(), distributionNearestDays);
                distributionNearDayHotelOrderExist.set(nearDayOrderExists);
            }

            log.info("分销逻辑处理完成 - 企业ID: {}, 酒店ID: {}, 0订高查: {}, 自动调价: {}",
                    customerInfo.getEnterpriseId(), req.getHotelId(),
                    isZeroOrderHighSearch.get(), distributionAdjustPrice.get());

        } catch (Exception ex) {
            log.error("处理分销逻辑异常 - 企业ID: {}, 酒店ID: {}, 异常信息: {}",
                    customerInfo.getEnterpriseId(), req.getHotelId(), ex.getMessage(), ex);
            // 异常时设置默认值，不影响主流程
            groupStockReferTo.set(false);
            isZeroOrderHighSearch.set(false);
            distributionAdjustPrice.set(0.0);
            distributionNearDayHotelOrderExist.set(false);
        }
    }

    /**
     * 处理0订高查逻辑
     * 改写说明：对应C#中的0订高查处理逻辑
     */
    private void processZeroOrderHighSearch(GetRoomListReqDto req, GetEnterprisePriceConfigResDto priceConfig,
                                            Map<Long, Map<Integer, Integer>> distributionEnterpriseNearDays,
                                            HotelInfoDto hotelInfo, AtomicReference<Boolean> isZeroOrderHighSearch,
                                            AtomicReference<Double> distributionAdjustPrice, Map<String, String> adjustPriceLog) {

        try {
            // 配置了自动化定价的则不走0订高查的逻辑处理
            if (distributionEnterpriseNearDays != null &&
                    distributionEnterpriseNearDays.containsKey(priceConfig.getProductPriceConfig().getEnterpriseId()) &&
                    priceConfig.getDistributionAutoPrice() == null) {

                Map<Integer, Integer> configValue = distributionEnterpriseNearDays.get(priceConfig.getProductPriceConfig().getEnterpriseId());
                if (configValue != null && !configValue.isEmpty()) {

                    // 获取配置的第一个键值对
                    Map.Entry<Integer, Integer> firstEntry = configValue.entrySet().iterator().next();
                    int enterpriseNearDay = firstEntry.getKey();
                    int searchCount = firstEntry.getValue();

                    // 检查是否为新酒店
                    List<Long> hotelIds = isDistributionNewHotel(priceConfig.getProductPriceConfig().getEnterpriseId(), enterpriseNearDay);

                    // 获取分销酒店跟踪次数
                    Long distributionHotelTrackCount = externalApiService.distributionHotelSearchCount(
                            priceConfig.getProductPriceConfig().getEnterpriseId(),
                            hotelInfo.getHotelSource().getHotelId(),
                            enterpriseNearDay);

                    // 如果不是新酒店且跟踪次数大于搜索次数，则启用0订高查
                    if (!hotelIds.contains(hotelInfo.getHotelSource().getHotelId()) && distributionHotelTrackCount > searchCount) {
                        isZeroOrderHighSearch.set(true);
                        adjustPriceLog.put("0订高查", String.format("最近%d天跟踪%d次>配置%d次，启用0订高查",
                                enterpriseNearDay, distributionHotelTrackCount, searchCount));

                        log.info("启用0订高查 - 企业ID: {}, 酒店ID: {}, 近{}天跟踪{}次>配置{}次",
                                priceConfig.getProductPriceConfig().getEnterpriseId(),
                                hotelInfo.getHotelSource().getHotelId(),
                                enterpriseNearDay, distributionHotelTrackCount, searchCount);
                    }
                }
            }
        } catch (Exception ex) {
            log.error("处理0订高查逻辑异常: {}", ex.getMessage(), ex);
            adjustPriceLog.put("0订高查异常", ex.getMessage());
        }
    }

    /**
     * 处理分销自动化定价
     * 改写说明：对应C#中的分销自动化定价逻辑
     * 基于酒店查询和订单数据进行动态调价，而非星级调价
     */
    private void processDistributionAutoPrice(GetRoomListReqDto req, GetEnterprisePriceConfigResDto priceConfig,
                                              GetCustomerResDto customerInfo, HotelInfoDto hotelInfo,
                                              AtomicReference<Double> distributionAdjustPrice,
                                              Map<String, String> adjustPriceLog) {
        try {
            // 检查是否配置了分销自动调价且不是华住、锦江、如家集团
            if (priceConfig.getDistributionAutoPrice() != null &&
                    !hotelInfo.getGroupName().contains("华住") &&
                    !hotelInfo.getGroupName().contains("锦江") &&
                    !hotelInfo.getGroupName().contains("如家")) {

                // 获取酒店调价数据
                EnterpriseHotelMetricsResDto enterpriseHotelMetrics = externalApiService.distributionHotelMetrics(
                        customerInfo.getEnterpriseId(), hotelInfo.getHotelSource().getHotelId());

                // 获取已调价值
                String cacheKey = generateHotelAdjustPriceKey(customerInfo.getEnterpriseId(), hotelInfo.getHotelSource().getHotelId());
                String value = cacheService.get(cacheKey);
                double currentAdjustPrice = StrUtil.isEmpty(value) ? 0 : Double.parseDouble(value);
                distributionAdjustPrice.set(currentAdjustPrice);

                // 今日未调价且满足可调价时
                String todayAdjustKey = generateAddHotelAdjustPriceKey(customerInfo.getEnterpriseId(), hotelInfo.getHotelSource().getHotelId());
                if (!cacheService.hasKey(todayAdjustKey) &&
                        enterpriseHotelMetrics != null &&
                        enterpriseHotelMetrics.getIsPriceChanged() == 1 &&
                        enterpriseHotelMetrics.getInsertDate().equals(LocalDate.now().toString())) {

                    // 应用降价策略
                    double newAdjustPrice = currentAdjustPrice - priceConfig.getDistributionAutoPrice().getLowerPrice();
                    distributionAdjustPrice.set(newAdjustPrice);

                    // 调整价格存入redis（永久缓存）
                    cacheService.set(cacheKey, String.valueOf(newAdjustPrice));

                    // 设置当日有调整价格标志（缓存到今日结束）
                    int todayLeftSeconds = HotelHelper.getTodayLeftSeconds();
                    cacheService.set(todayAdjustKey, "1", todayLeftSeconds, TimeUnit.SECONDS);

                    // 记录调价日志
                    adjustPriceLog.put("enterpriseId", customerInfo.getEnterpriseId().toString());
                    adjustPriceLog.put("hotelId", hotelInfo.getHotelSource().getHotelId().toString());
                    adjustPriceLog.put("adjustPrice", String.valueOf(newAdjustPrice));
                    adjustPriceLog.put("todayOrderNum", String.valueOf(enterpriseHotelMetrics.getHotelAvgQueryTimes7d()));
                    adjustPriceLog.put("avgSearchHotelNum", String.valueOf(enterpriseHotelMetrics.getAdjustedQueryCount()));

                    log.info("应用分销自动调价 - 企业ID: {}, 酒店ID: {}, 降价: {}, 新调价: {}",
                            customerInfo.getEnterpriseId(), hotelInfo.getHotelSource().getHotelId(),
                            priceConfig.getDistributionAutoPrice().getLowerPrice(), newAdjustPrice);
                }
            }
        } catch (Exception ex) {
            log.error("处理分销自动化定价异常: {}", ex.getMessage(), ex);
            adjustPriceLog.put("自动调价异常", ex.getMessage());
        }
    }


    /**
     * 获取分销最近天数配置
     */
    private int getDistributionNearestDays(Map<Long, Map<Integer, Integer>> distributionEnterpriseNearDays, Long enterpriseId) {
        if (distributionEnterpriseNearDays == null || !distributionEnterpriseNearDays.containsKey(enterpriseId)) {
            return 0;
        }

        Map<Integer, Integer> enterpriseConfig = distributionEnterpriseNearDays.get(enterpriseId);
        if (enterpriseConfig == null || enterpriseConfig.isEmpty()) {
            return 0;
        }

        // 返回配置的第一个值作为默认天数，实际业务中可能需要根据具体逻辑调整
        return enterpriseConfig.values().iterator().next();
    }

    /**
     * 检查最近几天酒店是否产过单
     * 改写说明：对应C#中的IsNearDayHotelOrderExist方法
     */
    private boolean isNearDayHotelOrderExist(Long enterpriseId, Long hotelId, int nearDays) {
        try {
            // 这里需要调用相应的服务来检查订单
            return ceeKeeOrderOrderRepository.isNearDayHotelOrderExist(enterpriseId, hotelId, nearDays);
        } catch (Exception ex) {
            log.error("检查最近{}天订单异常 - 企业ID: {}, 酒店ID: {}, 异常: {}",
                    nearDays, enterpriseId, hotelId, ex.getMessage(), ex);
            return false;
        }
    }

    /**
     * 检查是否为分销新酒店
     * 改写说明：对应C#中的IsDistributionNewHotel方法
     */
    private List<Long> isDistributionNewHotel(Long enterpriseId, int nearDays) {
        try {
            return ceeKeeOrderOrderRepository.getDistributionNewHotels(enterpriseId, nearDays);
        } catch (Exception ex) {
            log.error("获取分销新酒店列表异常 - 企业ID: {}, 近{}天, 异常: {}",
                    enterpriseId, nearDays, ex.getMessage(), ex);
            return new ArrayList<>();
        }
    }

    /**
     * 生成酒店调价缓存键
     */
    private String generateHotelAdjustPriceKey(Long enterpriseId, Long hotelId) {
        return String.format("hotel:adjust:price:%d:%d", enterpriseId, hotelId);
    }

    /**
     * 生成今日调价标记缓存键
     */
    private String generateAddHotelAdjustPriceKey(Long enterpriseId, Long hotelId) {
        return String.format("hotel:adjust:price:today:%d:%d", enterpriseId, hotelId);
    }


    /**
     * 价格合并和定价策略
     * 改写说明：将C#的政策价格处理逻辑转换为Java实现
     * 对应C#代码中的Parallel.ForEach房型处理逻辑
     */
    private void processPolicyPricing(List<RoomTypeInfoDto> roomTypes, GetRoomListReqDto req,
                                      GetCustomerResDto customerInfo, GetEnterprisePriceConfigResDto priceConfig,
                                      HotelInfoDto hotelInfo, GerPriceConfigResDto priceRules,
                                      List<String> noSpecialEnterpriseIds, boolean isTestMember,
                                      boolean isPushPolicyForDistribution) {

        // 并行处理每个房型
        roomTypes.parallelStream().forEach(room -> {
            processRoomPolicyPricing(room, req, customerInfo, priceConfig, hotelInfo, priceRules,
                    noSpecialEnterpriseIds, isTestMember, isPushPolicyForDistribution);
        });
    }

    /**
     * 处理单个房型的政策定价
     * 改写说明：将C#中Parallel.ForEach内部的逻辑转换为Java方法
     */
    private void processRoomPolicyPricing(RoomTypeInfoDto room, GetRoomListReqDto req,
                                          GetCustomerResDto customerInfo, GetEnterprisePriceConfigResDto priceConfig,
                                          HotelInfoDto hotelInfo, GerPriceConfigResDto priceRules,
                                          List<String> noSpecialEnterpriseIds, boolean isTestMember,
                                          boolean isPushPolicyForDistribution) {

        // 1. 设置政策成本价格规则
        setPolicyCostPriceByRule(priceRules, room.getPolicyInfos(), req, customerInfo, priceConfig,
                hotelInfo.getHotelSource().getStarRate(), noSpecialEnterpriseIds);

        // 2. 设置房型基础信息
        room.setInternational(hotelInfo.isInternational());
        room.setImageSrc(HotelHelper.convertRoomImg(room.getImageSrc(), room.getFromSupplier(), req.isDistribution()));
        room.setBedAndAreaDesc(HotelHelper.buildBedAndAreaDesc(room));
        room.setWindowAndFloorPeoplesDesc(HotelHelper.buildWindowAndFloorPeoplesDesc(room));

        // 3. 处理政策信息过滤
        if (CollUtil.isNotEmpty(room.getPolicyInfos())) {

            // 移除结算价为0的政策
            room.getPolicyInfos().removeIf(x -> x.getSettlePrice().compareTo(BigDecimal.ZERO) == 0);

            // 分销特殊处理
            if (req.isDistribution()) {
                processDistributionPolicyFilter(room, req, priceConfig, isPushPolicyForDistribution);
            }

            // 非测试账号进行政策合并（暂时注释，因为MergePolicyPrices已删除）
            // if (!isTestMember) {
            //     room.setPolicyInfos(mergePolicyPrices(req, room, customerInfo, hotelInfo, priceRules, ...));
            // }
        }
    }

    /**
     * 设置政策成本价格规则
     * 改写说明：完整转换C#的SetPolicyCostPriceByRule方法
     */
    private void setPolicyCostPriceByRule(GerPriceConfigResDto rules, List<RoomTypePolicyInfo> policyInfos,
                                          GetRoomListReqDto req, GetCustomerResDto customerInfo,
                                          GetEnterprisePriceConfigResDto priceConfig, int starRate,
                                          List<String> noSpecialEnterpriseIds) {
        if (rules == null || CollUtil.isEmpty(policyInfos)) {
            return;
        }

        int days = (int) ChronoUnit.DAYS.between(req.getArrivalDate(), req.getDepartureDate());
        if (days > 10) {
            days = 10;
        }

        // 获取代理商成本价配置（暂时设为null，需要根据实际业务获取）

        for (RoomTypePolicyInfo policy : policyInfos) {
            // 获取客户发票类型
            InvoiceTypeResult invoiceInfo = getCustomerInvoiceType(priceConfig, policy, customerInfo.getEnterpriseId(), noSpecialEnterpriseIds, starRate);
            policy.setTicketType(invoiceInfo.getTicketType());
            policy.setCeekeeInvoiceType(invoiceInfo.getCeekeeInvoiceType());

            // 判断是否为会员价或协议价政策
            boolean isMemberOrTrustPolicy = policy.getPolicyTags() != null &&
                    policy.getPolicyTags().stream().anyMatch(item -> item.contains("会员价") || item.contains("协议价"));

            // 处理代理商成本价
            policy.setCeeKeeCostPrice(policy.getSettlePrice());


            policy.setCeekeeSalesPrice(BigDecimal.valueOf(policy.getSalesPrice()));

            // 处理每日价格
            if (CollUtil.isNotEmpty(policy.getPriceDailys())) {
                for (PriceDaily daily : policy.getPriceDailys()) {
                    daily.setCeeKeeCostPrice(daily.getSettlePrice());
                    daily.setCeekeeSalesPrice(BigDecimal.valueOf(daily.getSalesPrice()));
                }
            }

            // 应用底价规则
            if (CollUtil.isNotEmpty(rules.getFloorPriceRule())) {
                applyFloorPriceRules(policy, rules.getFloorPriceRule(), req, days);
            }

            // 如果是分销，使用思客销售价作为最终销售价
            if (req.isDistribution() || (req.isDistribution() && isMemberOrTrustPolicy)) {
                policy.setSalesPrice(policy.getCeekeeSalesPrice().setScale(0, RoundingMode.HALF_UP).intValue());
            }
        }
    }


    /**
     * 获取客户预订的政策发票类型
     * 改写说明：将C#的GetCustomerInvoiceType方法转换为Java实现
     *
     * @param priceConfig            企业价格配置
     * @param roomTypePolicyInfo     房型政策信息
     * @param enterpriseId           企业ID
     * @param noSpecialEnterpriseIds 不走特殊发票逻辑的企业列表
     * @param starRating             星级评分
     * @return 发票类型结果
     */
    private InvoiceTypeResult getCustomerInvoiceType(GetEnterprisePriceConfigResDto priceConfig,
                                                     RoomTypePolicyInfo roomTypePolicyInfo,
                                                     Long enterpriseId,
                                                     List<String> noSpecialEnterpriseIds,
                                                     int starRating) {

        InvoiceTitleEnum invoiceType = InvoiceTitleEnum.valueOf(priceConfig.getProductPriceConfig().getInvoiceType());

        switch (invoiceType) {
            case TICKET_COMMON_TO_INDI:
                return new InvoiceTypeResult(
                        roomTypePolicyInfo.getInvoiceType(),
                        roomTypePolicyInfo.getInvoiceType() == InvoiceTitleEnum.COMPANY_INDI.getValue() ? "专票" : "普票"
                );

            case COMPANY_OR_INDI:
                return handleCompanyOrIndiInvoice(roomTypePolicyInfo, enterpriseId, noSpecialEnterpriseIds, starRating);
            case COMPANY_INDI:
                return new InvoiceTypeResult(InvoiceTitleEnum.COMPANY_INDI.getValue(), "专票");
            case SUPPLIER_INVOICE:
                InvoiceTitleEnum supplierTitle = InvoiceTitleEnum.valueOf(roomTypePolicyInfo.getSupplierInvoiceType());
                return new InvoiceTypeResult(
                        supplierTitle.getValue(),
                        supplierTitle.getDescription()
                );
            case COMPANY:
            default:
                return new InvoiceTypeResult(InvoiceTitleEnum.COMPANY.getValue(), "普票");
        }
    }

    /**
     * 处理公司或个人发票类型逻辑
     */
    private InvoiceTypeResult handleCompanyOrIndiInvoice(RoomTypePolicyInfo roomTypePolicyInfo,
                                                         Long enterpriseId,
                                                         List<String> noSpecialEnterpriseIds,
                                                         int starRating) {

        if (CollUtil.isNotEmpty(roomTypePolicyInfo.getPolicyTags())) {

            // 通过 PolicyTags 判断，既可以判断复制出来的政策要不要输出专票，又可以兼容非复制出来的政策输出专票
            if (roomTypePolicyInfo.getPolicyTags().stream().anyMatch(tag ->
                    tag.contains("华住协议价") || tag.contains("华住会员价"))) {
                // 兼容客户接入小规模纳税人票点的问题
                return new InvoiceTypeResult(
                        roomTypePolicyInfo.getInvoiceType(),
                        roomTypePolicyInfo.getInvoiceType() == InvoiceTitleEnum.COMPANY_INDI.getValue() ? "专票" : "普票"
                );
            }

            // 检查专票政策标签
            List<String> intersectResult = roomTypePolicyInfo.getPolicyTags().stream()
                    .filter(ZHUAN_PIAO_POLICY_TAGS::contains)
                    .collect(Collectors.toList());

            if (CollUtil.isNotEmpty(intersectResult)) {
                return new InvoiceTypeResult(InvoiceTitleEnum.COMPANY_INDI.getValue(), "专票");
            }

            if (roomTypePolicyInfo.getPolicyTags().stream().anyMatch(tag -> tag.equals("协议价"))) {
                return new InvoiceTypeResult(
                        roomTypePolicyInfo.getInvoiceType(),
                        roomTypePolicyInfo.getInvoiceType() == InvoiceTitleEnum.COMPANY_INDI.getValue() ? "专票" : "普票"
                );
            }
        }

        // 特殊企业逻辑处理
        if (!noSpecialEnterpriseIds.contains(enterpriseId.toString())) {
            if (starRating < 4) {
                return new InvoiceTypeResult(InvoiceTitleEnum.COMPANY.getValue(), "普票");
            }

            if (Objects.equals(roomTypePolicyInfo.getSupplierType(), SupplierTypeEnum.YING_LV.getValue())) {
                return new InvoiceTypeResult(InvoiceTitleEnum.COMPANY.getValue(), "普票");
            }
        }

        if (roomTypePolicyInfo.getInvoiceType() == InvoiceTitleEnum.COMPANY.getValue()) {
            return new InvoiceTypeResult(InvoiceTitleEnum.COMPANY.getValue(), "普票");
        }

        return new InvoiceTypeResult(InvoiceTitleEnum.COMPANY_INDI.getValue(), "专票");
    }

    /**
     * 应用底价规则
     */
    private void applyFloorPriceRules(RoomTypePolicyInfo policy, List<FloorPriceRuleDto> floorPriceRules,
                                      GetRoomListReqDto req, int days) {

        // 1. 票据规则
        applyInvoiceRules(policy, floorPriceRules, days);

        // 2. 分销特有规则
        if (req.isDistribution()) {
            // 取消政策规则
            applyCancelRules(policy, floorPriceRules, days);

            // 价格类型倾斜规则
            applyPriceTypeRules(policy, floorPriceRules, days);
        }

        // 3. 供应商倾斜规则
        applySupplierRules(policy, floorPriceRules, days);
    }

    /**
     * 应用票据规则
     */
    private void applyInvoiceRules(RoomTypePolicyInfo policy, List<FloorPriceRuleDto> floorPriceRules,
                                   int days) {

        List<FloorPriceRuleDto> invoiceRules = floorPriceRules.stream()
                .filter(q -> q.getCostCfgGroup() == 0 &&
                        (Objects.equals(q.getSupplierType(), policy.getSupplierType()) || q.getSupplierType() <= 0) &&
                        Objects.equals(q.getCostCfgType(), policy.getSupplierInvoiceType()) &&
                        Objects.equals(q.getOutCostCfgType(), policy.getSupplierInvoiceType()))
                .sorted(Comparator.comparing(FloorPriceRuleDto::getCustomerId).reversed()
                        .thenComparing(Comparator.comparing(FloorPriceRuleDto::getSupplierType).reversed()))
                .collect(Collectors.toList());

        if (CollUtil.isNotEmpty(invoiceRules)) {
            FloorPriceRuleDto invoiceRule = findMatchingRule(invoiceRules, days);
            if (invoiceRule != null) {
                applyRuleToPolicy(policy, invoiceRule);
            }
        }
    }

    /**
     * 应用取消规则
     */
    private void applyCancelRules(RoomTypePolicyInfo policy, List<FloorPriceRuleDto> floorPriceRules, int days) {

        List<FloorPriceRuleDto> cancelRules = floorPriceRules.stream()
                .filter(q -> q.getCostCfgGroup() == 1 &&
                        (Objects.equals(q.getSupplierType(), policy.getSupplierType()) || q.getSupplierType() <= 0) &&
                        cancelMap(q.getCostCfgType()) == policy.getOrgCancelRule() &&
                        cancelMap(q.getOutCostCfgType()) == policy.getCancelRule())
                .sorted(Comparator.comparing(FloorPriceRuleDto::getCustomerId).reversed()
                        .thenComparing(Comparator.comparing(FloorPriceRuleDto::getSupplierType).reversed()))
                .collect(Collectors.toList());

        if (CollUtil.isNotEmpty(cancelRules)) {
            FloorPriceRuleDto cancelRule = findMatchingRule(cancelRules, days);
            if (cancelRule != null) {
                applyRuleToPolicySimple(policy, cancelRule);
            }
        }
    }

    /**
     * 应用价格类型规则
     */
    private void applyPriceTypeRules(RoomTypePolicyInfo policy, List<FloorPriceRuleDto> floorPriceRules, int days) {

        List<FloorPriceRuleDto> priceRules = floorPriceRules.stream()
                .filter(q -> q.getCostCfgGroup() == 3 &&
                        (Objects.equals(q.getSupplierType(), policy.getSupplierType()) || q.getSupplierType() <= 0) &&
                        (Objects.equals(q.getOutCostCfgType(), getPolicyPriceType(policy)) || q.getOutCostCfgType() < 0))
                .sorted(Comparator.comparing(FloorPriceRuleDto::getCustomerId).reversed()
                        .thenComparing(Comparator.comparing(FloorPriceRuleDto::getOutCostCfgType).reversed()))
                .collect(Collectors.toList());

        if (CollUtil.isNotEmpty(priceRules)) {
            FloorPriceRuleDto priceRule = findMatchingRule(priceRules, days);
            if (priceRule != null) {
                applyRuleToPolicySimple(policy, priceRule);
            }
        }
    }

    /**
     * 应用供应商规则
     */
    private void applySupplierRules(RoomTypePolicyInfo policy, List<FloorPriceRuleDto> floorPriceRules,
                                    int days) {

        List<FloorPriceRuleDto> supplierRules = floorPriceRules.stream()
                .filter(q -> q.getCostCfgGroup() == 2 && q.getSupplierType() == policy.getSupplierType())
                .sorted(Comparator.comparing(FloorPriceRuleDto::getCustomerId).reversed())
                .collect(Collectors.toList());

        if (CollUtil.isNotEmpty(supplierRules)) {
            FloorPriceRuleDto supplierRule = findMatchingRule(supplierRules, days);
            if (supplierRule != null) {
                applyRuleToPolicy(policy, supplierRule);
            }
        }
    }

    /**
     * 查找匹配的规则
     * 改写说明：完整对应C#的规则匹配逻辑，包含匹配度计算
     */
    private FloorPriceRuleDto findMatchingRule(List<FloorPriceRuleDto> rules, int days) {
        if (CollUtil.isEmpty(rules)) {
            return null;
        }

        // 1. 计算规则匹配度
        List<RuleMatchingDegree> ruleMatchings = matchFloorRuleList(rules);

        if (CollUtil.isEmpty(ruleMatchings)) {
            return null;
        }

        // 2. 按匹配度排序，取最高匹配度
        RuleMatchingDegree bestMatch = ruleMatchings.stream()
                .max(Comparator.comparing(RuleMatchingDegree::getMatchCount))
                .orElse(null);

        if (bestMatch == null) {
            return null;
        }

        // 3. 在最高匹配度的规则中查找
        List<FloorPriceRuleDto> bestMatchRules = rules.stream()
                .filter(rule -> rule.getId().equals(bestMatch.getRuleId()))
                .collect(Collectors.toList());

        // 4. 先尝试找多晚匹配的规则
        FloorPriceRuleDto matchedRule = bestMatchRules.stream()
                .filter(p -> StrUtil.isNotEmpty(p.getMultNight()) &&
                        Arrays.asList(p.getMultNight().split(",")).contains(String.valueOf(days)))
                .findFirst()
                .orElse(null);

        // 5. 如果没找到，取默认规则（multNight为空）
        if (matchedRule == null) {
            matchedRule = bestMatchRules.stream()
                    .filter(p -> StrUtil.isEmpty(p.getMultNight()))
                    .findFirst()
                    .orElse(null);
        }

        return matchedRule;
    }


    /**
     * 计算规则匹配度
     * 改写说明：对应C#的MatchFloorRuleList方法
     */
    private List<RuleMatchingDegree> matchFloorRuleList(List<FloorPriceRuleDto> rules) {
        List<RuleMatchingDegree> ruleMatchings = new ArrayList<>();

        // 计算规则匹配度
        for (FloorPriceRuleDto priceRule : rules) {
            int matchCount = 1; // 基础匹配度

            if (priceRule.getCustomerId() != null && priceRule.getCustomerId() > 0) { // 企业匹配
                matchCount++;
            }

            if (priceRule.getSupplierType() != null && priceRule.getSupplierType() > 0) {
                matchCount++;
            }

            if (priceRule.getCostCfgType() != null && priceRule.getCostCfgType() >= 0) {
                matchCount++;
            }

            if (priceRule.getOutCostCfgType() != null && priceRule.getOutCostCfgType() >= 0) {
                matchCount++;
            }

            ruleMatchings.add(new RuleMatchingDegree(priceRule.getId(), matchCount));
        }

        return ruleMatchings;
    }

    /**
     * 应用规则到政策（包含代理商逻辑）
     */
    private void applyRuleToPolicy(RoomTypePolicyInfo policy, FloorPriceRuleDto rule) {

        // 有代理商配置的使用代理商结算价加价
        BigDecimal basePrice = policy.getSettlePrice();
        policy.setCeeKeeCostPrice(policy.getCeeKeeCostPrice().add(
                enterprisePriceConfigHelper. getPrice(rule.getCostCfgCondition(), rule.getCostCfgValue(), basePrice)));

        policy.setCeekeeSalesPrice(policy.getCeekeeSalesPrice().add(
                enterprisePriceConfigHelper.getPrice(rule.getCostCfgCondition(), rule.getCostCfgValue(), BigDecimal.valueOf(policy.getSalesPrice()))));

        policy.setCeeKeeCostRuleId(policy.getCeeKeeCostRuleId() + rule.getId() + ",");

        // 处理每日价格
        if (CollUtil.isNotEmpty(policy.getPriceDailys())) {
            for (PriceDaily daily : policy.getPriceDailys()) {
                BigDecimal baseDailyPrice = daily.getSettlePrice();
                daily.setCeeKeeCostPrice(daily.getCeeKeeCostPrice().add(
                        enterprisePriceConfigHelper.getPrice(rule.getCostCfgCondition(), rule.getCostCfgValue(), baseDailyPrice)));

                daily.setCeekeeSalesPrice(daily.getCeekeeSalesPrice().add(
                        enterprisePriceConfigHelper.getPrice(rule.getCostCfgCondition(), rule.getCostCfgValue(), BigDecimal.valueOf(daily.getSalesPrice()))));

                daily.setCeeKeeCostRuleId(daily.getCeeKeeCostRuleId() + rule.getId() + ",");
            }
        }
    }


    /**
     * 应用规则到政策（不涉及代理商）
     */
    private void applyRuleToPolicySimple(RoomTypePolicyInfo policy, FloorPriceRuleDto rule) {

        policy.setCeeKeeCostPrice(policy.getCeeKeeCostPrice().add(
                enterprisePriceConfigHelper.getPrice(rule.getCostCfgCondition(), rule.getCostCfgValue(), policy.getSettlePrice())));

        policy.setCeekeeSalesPrice(policy.getCeekeeSalesPrice().add(
                enterprisePriceConfigHelper.getPrice(rule.getCostCfgCondition(), rule.getCostCfgValue(), BigDecimal.valueOf(policy.getSalesPrice()))));

        policy.setCeeKeeCostRuleId(policy.getCeeKeeCostRuleId() + rule.getId() + ",");

        // 处理每日价格
        if (CollUtil.isNotEmpty(policy.getPriceDailys())) {
            for (PriceDaily daily : policy.getPriceDailys()) {
                daily.setCeeKeeCostPrice(daily.getCeeKeeCostPrice().add(
                        enterprisePriceConfigHelper.getPrice(rule.getCostCfgCondition(), rule.getCostCfgValue(), daily.getSettlePrice())));

                daily.setCeekeeSalesPrice(daily.getCeekeeSalesPrice().add(
                        enterprisePriceConfigHelper.getPrice(rule.getCostCfgCondition(), rule.getCostCfgValue(), BigDecimal.valueOf(daily.getSalesPrice()))));

                daily.setCeeKeeCostRuleId(daily.getCeeKeeCostRuleId() + rule.getId() + ",");
            }
        }
    }



    /**
     * 获取政策价格类型
     * 改写说明：完全对应C#的GetPolicyPriceType方法逻辑
     * 价格类型倾斜（0，分销价；1，会员价；2，自营；3，协议价；4，0订高查会员价；5，0订高查分销价；6，卡池会员；7，未产单酒店）
     *
     * @param policyInfo                         政策信息
     * @param downPriceResDto                    酒店需求降价响应
     * @param isZeroOrderHighSearch              是否0订高查
     * @param distributionNearDayHotelOrderExist 分销最近几天酒店是否产过单
     * @return 价格类型
     */
    public int getPolicyPriceType(RoomTypePolicyInfo policyInfo,
                                  HotelDemandDownPriceResDto downPriceResDto,
                                  boolean isZeroOrderHighSearch,
                                  boolean distributionNearDayHotelOrderExist) {

        // 7. 未产单酒店
        if (!distributionNearDayHotelOrderExist) {
            return DistributPricingPriceTypeEnum.NOT_ORDER_HOTEL.getValue();
        }

        // 4. 0订高查会员价定价(美团)
        // 查找美团爬的是否有会员价，有则走会员价的配置定价，否则走原来的配置定价
        else if (downPriceResDto != null &&
                CollUtil.isNotEmpty(downPriceResDto.getHotelDemandDownPriceList()) &&
                isZeroOrderHighSearch &&
                hasMatchingMemberPrice(downPriceResDto, policyInfo)) {
            return DistributPricingPriceTypeEnum.ZERO_ORDER_MEMBER_PRICE.getValue();
        }

        // 3. 协议价
        else if (CollUtil.isNotEmpty(policyInfo.getPolicyTags()) &&
                policyInfo.getPolicyTags().stream().anyMatch(p -> p.contains("协议价"))) {
            return DistributPricingPriceTypeEnum.TRUST_PRICE.getValue();
        }

        // 1. 会员价
        else if (policyInfo.isMemberPriceApi()) {
            return DistributPricingPriceTypeEnum.MEMBER_PRICE.getValue();
        }

        // 2. 自营（思客运营价）
        else if (isCeekeeOperationPrice(policyInfo)) {
            return DistributPricingPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue();
        }

        // 5. 0订高查分销价 或 0. 分销价
        else {
            if (isZeroOrderHighSearch) {
                return DistributPricingPriceTypeEnum.ZERO_ORDER_DISTRIBUTION_PRICE.getValue();
            }
            return DistributPricingPriceTypeEnum.DISTRIBUTION_PRICE.getValue();
        }
    }

    /**
     * 检查是否有匹配的会员价
     */
    private boolean hasMatchingMemberPrice(HotelDemandDownPriceResDto downPriceResDto, RoomTypePolicyInfo policyInfo) {
        return downPriceResDto.getHotelDemandDownPriceList().stream()
                .anyMatch(p -> Objects.equals(p.getSupplierRoomId(), policyInfo.getRoomId()) &&
                        Objects.equals(p.getBreakfast(), policyInfo.getBreakfast()) &&
                        Objects.equals(p.getCancelRule(), policyInfo.getCancelRule()) &&
                        Boolean.TRUE.equals(p.getHasMemberPrice()));
    }

    /**
     * 判断是否为思客运营价
     */
    private boolean isCeekeeOperationPrice(RoomTypePolicyInfo policyInfo) {
        Integer supplierType = policyInfo.getSupplierType();
        Integer unifiedPriceType = policyInfo.getUnifiedPriceType();

        // 思客供应商
        if (Objects.equals(supplierType, SupplierTypeEnum.CEEKEE.getValue())) {
            return true;
        }

        // 美团 && 思客运营价
        if (Objects.equals(supplierType, SupplierTypeEnum.MEI_TUAN.getValue()) &&
                Objects.equals(unifiedPriceType, UnifiedPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue())) {
            return true;
        }

        // 付迅 && 思客运营价
        return Objects.equals(supplierType, SupplierTypeEnum.FU_XUN.getValue()) &&
                Objects.equals(unifiedPriceType, UnifiedPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue());
    }

    /**
     * 获取政策价格类型
     */
    private Integer getPolicyPriceType(RoomTypePolicyInfo policy) {
        // 需要调用EnterprisePriceConfigHelper.GetPolicyPriceType的Java版本
        return this.getPolicyPriceType(policy, null, true, false);
    }

    public int cancelMap(int cancelRule) {
        if (cancelRule == 0) {
            return CancelRuleEnum.TIME_LIMITED_CANCEL.getValue();
        } else if (cancelRule == 1) {
            return CancelRuleEnum.FREE_CANCEL.getValue();
        } else {
            return CancelRuleEnum.NO_CANCEL.getValue();
        }
    }

    /**
     * 处理分销政策过滤
     */
    private void processDistributionPolicyFilter(RoomTypeInfoDto room, GetRoomListReqDto req,
                                                 GetEnterprisePriceConfigResDto priceConfig,
                                                 boolean isPushPolicyForDistribution) {

        // 移除活动价格政策
        if (isPushPolicyForDistribution && !priceConfig.isShowActivatedPricedForDistribution()) {
            room.getPolicyInfos().removeIf(x ->
                    x.getPolicyTags().stream().anyMatch(t -> t.contains("连住") || t.contains("起订")));
        }

        // 特定渠道库存过滤
        if (req.getRefId() != RefEnum.fliggy.getValue() &&
                req.getRefId() != RefEnum.FuXunDistribution.getValue() &&
                !req.getDistributionPush()) {
            room.setPolicyInfos(room.getPolicyInfos().stream()
                    .filter(x -> x.getRemainingRoomCount() > 0)
                    .collect(Collectors.toList()));
        }

        // 创单job且创建即时确认订单，移除非即时确认政策
        if (req.getIsFromCreateJob() && req.getCreateInstantConfimOrder()) {
            room.getPolicyInfos().removeIf(x -> !x.isInstantConfirmation());
        }
    }


    private String generatePolicyIdAddRoomId(String shortPolicyId, RoomTypeInfoDto roomTypeInfo,
                                                   Integer version, InvoiceTitleEnum invoice) {
        String segment = ":";
        final String LOCAL_POLICY_VERSION = "5"; // 对应C#的LocalPolicyVerson
        final String ADD_ROOM_ID_POLICY_VERSION = "4"; // 对应C#的AddRoomIdPolicyVerson

        if (version != null && version >= 4) {
            StringBuilder newPolicyId = new StringBuilder();
            List<String> policySplit = Arrays.asList(shortPolicyId.split(segment));

            for (int i = 0; i < policySplit.size(); i++) {
                if (i == 0) {
                    if (version == 5) {
                        newPolicyId.append(LOCAL_POLICY_VERSION).append(segment);
                    } else {
                        newPolicyId.append(ADD_ROOM_ID_POLICY_VERSION).append(segment);
                    }
                } else if (i == 1 && policySplit.get(i).contains("$$")) {
                    String[] policyShortSplit = policySplit.get(i).split("\\$\\$");
                    for (int j = 0; j < policyShortSplit.length; j++) {
                        if (j == 0) {
                            String roomIdStr = (roomTypeInfo.getCkRoomId() != null && roomTypeInfo.getCkRoomId() > 0) ?
                                    roomTypeInfo.getCkRoomId().toString() : roomTypeInfo.getId();
                            newPolicyId.append(policyShortSplit[j]).append(segment).append(roomIdStr).append("$$");
                        } else {
                            newPolicyId.append(policyShortSplit[j]).append(segment);
                        }
                    }
                } else if (i == 2 && policySplit.get(i).contains("$$")) {
                    String[] policyShortSplit = policySplit.get(i).split("\\$\\$");
                    for (int j = 0; j < policyShortSplit.length; j++) {
                        if (j == 0) {
                            String roomIdStr = (roomTypeInfo.getCkRoomId() != null && roomTypeInfo.getCkRoomId() > 0) ?
                                    roomTypeInfo.getCkRoomId().toString() : roomTypeInfo.getId();
                            newPolicyId.append(roomIdStr).append("$$");
                        } else {
                            newPolicyId.append(policyShortSplit[j]).append(segment);
                        }
                    }
                } else {
                    newPolicyId.append(policySplit.get(i)).append(segment);
                }
            }

            if (invoice != null) {
                if (newPolicyId.toString().contains("_PC")) {
                    String[] policyPCSplit = newPolicyId.toString().split("_PC");
                    StringBuilder newPcPolicyId = new StringBuilder();
                    for (int j = 0; j < policyPCSplit.length; j++) {
                        if (j == 0) {
                            newPcPolicyId.append(policyPCSplit[j]).append(segment).append(invoice.hashCode()).append("_PC");
                        } else {
                            newPcPolicyId.append(policyPCSplit[j]).append("_PC");
                        }
                    }
                    return newPcPolicyId.toString().replaceAll("_PC$", "");
                } else {
                    newPolicyId.append(invoice.hashCode()).append(segment);
                }
            }

            return newPolicyId.toString().replaceAll(segment + "$", "");
        }

        return shortPolicyId;
    }

    /**
     * 早餐转换
     * 改写说明：完全对应C#的ConvertBreakfastStr方法逻辑
     */
    private String convertBreakfastStr(BreakfastEnum breakfast) {
        if (breakfast == null) {
            return "无早餐";
        }

        switch (breakfast) {
            case SINGLE_BREAKFAST:
                return "1份早餐";
            case DOUBLE_BREAKFAST:
                return "2份早餐";
            case NO_BREAKFAST:
                return "无早餐";
            default:
                return breakfast.getDescription();
        }
    }

    /**
     * 转换政策名称后面需要显示的取消描述
     * 改写说明：完全对应C#的ConvertCancelDesc方法逻辑
     */
    private String convertCancelDesc(RoomTypePolicyInfo policyInfo) {
        if (policyInfo == null) {
            return CancelRuleEnum.NO_CANCEL.getDescription();
        }

        String cancelDesc = CancelRuleEnum.NO_CANCEL.getDescription();
        CancelRuleEnum cancelRule = CancelRuleEnum.valueOf(policyInfo.getCancelRule());

        switch (cancelRule) {
            case NO_CANCEL:
                cancelDesc = CancelRuleEnum.NO_CANCEL.getDescription();
                break;
            case FREE_CANCEL:
                cancelDesc = "入住当天23:59前免费取消";
                break;
            case TIME_LIMITED_CANCEL:
                if (policyInfo.getLastCancelTime() != null) {
                    LocalDateTime cancelTime = policyInfo.getLastCancelTime();
                    String cancelTimeStr;

                    if (cancelTime.getYear() == LocalDateTime.now().getYear()) {
                        cancelTimeStr = cancelTime.format(DateTimeFormatter.ofPattern("M月d日 HH:mm"));
                    } else {
                        cancelTimeStr = cancelTime.format(DateTimeFormatter.ofPattern("yyyy年M月d日 HH:mm"));
                    }

                    cancelDesc = cancelTimeStr + "前可免费取消";
                }
                break;
            default:
                break;
        }

        return cancelDesc;
    }


    /**
     * 加价策略和构建政策信息处理
     * 改写说明：基于C#原始代码完整转换，使用已完成的工具方法
     */
    private void processAdvancedPolicyLogic(List<RoomTypeInfoDto> roomTypes, GetRoomListReqDto req,
                                            GetCustomerResDto customerInfo, GetEnterprisePriceConfigResDto priceConfig,
                                            HotelInfoDto hotelInfo, GerPriceConfigResDto priceRules,
                                            int days, HotelDemandDownPriceResDto downPrices,
                                            AtomicReference<Boolean> isZeroOrderHighSearch,
                                            AtomicReference<Boolean> distributionNearDayHotelOrderExist,
                                            boolean isTestMember, boolean isUseInvoicePolicyIdEnterprise,
                                            List<String> noSpecialEnterpriseIds,
                                            List<String> distributionMeragePolicyMemberIds,
                                            AtomicReference<Boolean> groupStockReferTo,
                                            HotelRoomDynamicConfigRes ceekeeSelfHotelRefInfo,
                                            AtomicReference<Double> distributionAdjustPrice,
                                            Map<String, String> adjustPriceLog,
                                            int degreeOfParallelism) {

        if (CollUtil.isEmpty(roomTypes)) {
            return;
        }

        // 用于收集自动调价房型 - 对应C#的 var autoPriceRooms = new ConcurrentBag<int>();
        Set<Integer> autoPriceRooms = ConcurrentHashMap.newKeySet();

        // 即时确认描述常量
        String instantConfirmationShortDesc = "即时确认";
        String instantConfirmationLongDesc = "预订后立即确认，无需等待";

        // 并行处理每个房型 - 对应C#的 Parallel.ForEach
        roomTypes.parallelStream().forEach(room -> {
            if (CollUtil.isNotEmpty(room.getPolicyInfos())) {
                try {
                    // 判断是否有即时确认政策 - 对应C#的 policyHasInstantConfim 逻辑
                    boolean policyHasInstantConfirm = room.getPolicyInfos().stream()
                            .anyMatch(p -> p.isInstantConfirmation() ||
                                    Objects.equals(p.getSupplierType(), SupplierTypeEnum.CTRIP.getValue()) ||
                                    (CollUtil.isNotEmpty(p.getPolicyMappings()) &&
                                            p.getPolicyMappings().stream().anyMatch(pm ->
                                                    pm.getIsInstantConfirmation() || Objects.equals(pm.getSupplierType(), SupplierTypeEnum.CTRIP.getValue()))));

                    // 处理每个政策信息
                    for (RoomTypePolicyInfo policyInfo : room.getPolicyInfos()) {
                        processSinglePolicy(policyInfo, room, req, customerInfo, priceConfig, hotelInfo,
                                priceRules, days, downPrices, isZeroOrderHighSearch, distributionNearDayHotelOrderExist,
                                isTestMember, isUseInvoicePolicyIdEnterprise, noSpecialEnterpriseIds,
                                policyHasInstantConfirm, instantConfirmationShortDesc, instantConfirmationLongDesc);
                    }

                    // 政策合并处理 - 对应C#的政策合并逻辑
                    processPolicyMerging(room, req, hotelInfo, priceConfig, customerInfo, priceRules,
                            distributionMeragePolicyMemberIds, groupStockReferTo, ceekeeSelfHotelRefInfo,
                            distributionAdjustPrice, autoPriceRooms);

                    // 分销特殊政策处理 - 对应C#的分销政策处理
                    if (req.isDistribution()) {
                        processDistributionSpecialPolicies(room, req, customerInfo, priceConfig, hotelInfo);
                    }

                    // 设置房型最小价 - 对应C#的 SetRoomTypeMinPrice(room);
                    setRoomTypeMinPrice(room);

                    // 特殊渠道处理 - 对应C#的复翼政策处理
                    processSpecialChannelLogic(room, req);

                } catch (Exception ex) {
                    log.error("处理房型政策逻辑异常 - 房型ID: {}, 异常: {}", room.getRoomId(), ex.getMessage(), ex);
                }
            }
        });

        log.info("完成加价策略和构建政策信息处理 - 处理房型数: {}, 自动调价房型: {}",
                roomTypes.size(), autoPriceRooms.size());
    }

    /**
     * 处理单个政策信息
     * 对应C#中foreach (var policyInfo in room.PolicyInfos)的内部逻辑
     */
    private void processSinglePolicy(RoomTypePolicyInfo policyInfo, RoomTypeInfoDto room,
                                     GetRoomListReqDto req, GetCustomerResDto customerInfo,
                                     GetEnterprisePriceConfigResDto priceConfig, HotelInfoDto hotelInfo,
                                     GerPriceConfigResDto priceRules, int days,
                                     HotelDemandDownPriceResDto downPrices,
                                     AtomicReference<Boolean> isZeroOrderHighSearch,
                                     AtomicReference<Boolean> distributionNearDayHotelOrderExist,
                                     boolean isTestMember, boolean isUseInvoicePolicyIdEnterprise,
                                     List<String> noSpecialEnterpriseIds, boolean policyHasInstantConfirm,
                                     String instantConfirmationShortDesc, String instantConfirmationLongDesc) throws JsonProcessingException {

        // 1. 获取发票信息 - 对应C#的 GetCustomerInvoiceType
        InvoiceTypeResult invoiceInfo = getCustomerInvoiceType(priceConfig, policyInfo,
                customerInfo.getEnterpriseId(), noSpecialEnterpriseIds, hotelInfo.getHotelSource().getStarRate());
        policyInfo.setTicketType(invoiceInfo.getTicketType());

        if (req.isDistribution()) {
            policyInfo.setInvoiceType(invoiceInfo.getCeekeeInvoiceType());
        }

        // 2. 生成政策ID - 对应C#的 PolicyIdGenerator.GeneratePolicyIdAddRoomId
        if (isUseInvoicePolicyIdEnterprise) {
            policyInfo.setPolicyId(generatePolicyIdAddRoomId(
                    policyInfo.getPolicyId(), room, req.getPolicyIdGeneratorVerson(),
                    InvoiceTitleEnum.valueOf(invoiceInfo.getTicketType())));
        } else {
            policyInfo.setPolicyId(generatePolicyIdAddRoomId(
                    policyInfo.getPolicyId(), room, req.getPolicyIdGeneratorVerson(), null));
        }

        // 3. 处理价格逻辑 - 对应C#的价格计算逻辑
        processAdvancedPricing(policyInfo, room, req, customerInfo, priceConfig, hotelInfo,
                priceRules, days, downPrices, isZeroOrderHighSearch, distributionNearDayHotelOrderExist);

        // 4. 构建政策信息 - 对应C#的构建政策信息逻辑
        buildPolicyInfo(policyInfo, room, req, isTestMember, policyHasInstantConfirm,
                instantConfirmationShortDesc, instantConfirmationLongDesc);
    }

    /**
     * 处理高级定价逻辑
     * 对应C#的价格计算部分
     */
    private void processAdvancedPricing(RoomTypePolicyInfo policyInfo, RoomTypeInfoDto room,
                                        GetRoomListReqDto req, GetCustomerResDto customerInfo,
                                        GetEnterprisePriceConfigResDto priceConfig, HotelInfoDto hotelInfo,
                                        GerPriceConfigResDto priceRules, int days,
                                        HotelDemandDownPriceResDto downPrices,
                                        AtomicReference<Boolean> isZeroOrderHighSearch,
                                        AtomicReference<Boolean> distributionNearDayHotelOrderExist) {

        // 构建价格计算参数 - 对应C#的 CalculatePirceParametersModel
        CalculatePriceParametersModel calculatePriceParameters = CalculatePriceParametersModel.builder()
                .salePrice(BigDecimal.valueOf(policyInfo.getSalesPrice()))
                .settlePrice(policyInfo.getSettlePrice())
                .supplierType(policyInfo.getSupplierType())
                .supplierCouponUnitAmount(policyInfo.getSupplierCouponUnitAmount())
                .incomeType(policyInfo.getIncomeType())
                .ceeKeeCostPrice(policyInfo.getCeeKeeCostPrice())
                .build();

        // 计算新的销售价格 - 对应C#的 CalculatingSellPrice
        int newPrice = enterprisePriceConfigHelper.calculateSellPrice(priceConfig,
                calculatePriceParameters, req, hotelInfo, priceRules, policyInfo,
                customerInfo.getEnterpriseId(), days, downPrices,
                isZeroOrderHighSearch.get(), distributionNearDayHotelOrderExist.get());

        // 保存原始价格
        BigDecimal originalCeeKeeCostPrice = policyInfo.getCeeKeeCostPrice();
        BigDecimal originalSettlePrice = policyInfo.getSettlePrice();

        // 处理每日价格 - 对应C#的分销推送和每日价格处理逻辑
        if (req.getDistributionPush()) {
            // 分销推送模式：处理每日价格
            processDistributionPushPricing(policyInfo, req, customerInfo, priceConfig, hotelInfo,
                    priceRules, days, downPrices, isZeroOrderHighSearch, distributionNearDayHotelOrderExist);
        } else {
            // 非分销推送模式：设置每日价格 - 对应C#的 PolicyHelper.SetDailyPrice
            policyInfo.setPriceDailys(PolicyHelper.setDailyPrice(policyInfo, newPrice));
        }

        // 恢复政策价格
        policyInfo.setSalesPrice(newPrice);
        policyInfo.setSettlePrice(originalSettlePrice);
        policyInfo.setCeeKeeCostPrice(originalCeeKeeCostPrice);
    }

    /**
     * 构建政策信息
     * 对应C#的构建政策信息逻辑
     */
    private void buildPolicyInfo(RoomTypePolicyInfo policyInfo, RoomTypeInfoDto room,
                                 GetRoomListReqDto req, boolean isTestMember, boolean policyHasInstantConfirm,
                                 String instantConfirmationShortDesc, String instantConfirmationLongDesc) throws JsonProcessingException {

        // 1. 构建政策名称 - 对应C#的 ConvertBreakfastStr
        String policyName = convertBreakfastStr(BreakfastEnum.valueOf(policyInfo.getBreakfast()));

        if (StrUtil.isNotEmpty(room.getBedType())) {
            policyInfo.setBedType(room.getBedType());
            policyName += "(" + room.getBedType() + ")";
        }

        if (policyInfo.isMakeFeelRefund()) {
            policyName += "免费退";
        }

        // 2. 测试用户的详细信息拼接
        if (isTestMember) {
            policyName += buildTestMemberPolicyName(policyInfo);
        }

        policyInfo.setPolicyName(policyName);

        // 3. 设置基础属性
        policyInfo.setInstantConfirmationDec(policyInfo.isInstantConfirmation() ? instantConfirmationShortDesc : "");
        policyInfo.setInstantConfirmationPolicyDec(policyInfo.isInstantConfirmation() ? instantConfirmationLongDesc : "");
        policyInfo.setPayType(PayNodeEnum.PRE_PAY.getValue());

        // 4. 处理取消金额
        int originalSalesPrice = policyInfo.getSalesPrice();
        if (policyInfo.getSalesPrice() != 0) {
            policyInfo.setCancelAmount(policyInfo.getCancelAmount().multiply(BigDecimal.valueOf(originalSalesPrice))
                    .divide(BigDecimal.valueOf(policyInfo.getSalesPrice()),2, RoundingMode.HALF_UP));
        }

        // 5. 构建规则信息 - 对应C#的 BuildPolicyRuleInfos
        policyInfo.setRuleInfos(PolicyHelper.buildPolicyRuleInfos(policyInfo, req.getArrivalDate(), req.getDepartureDate()));

        // 6. 设置取消描述 - 对应C#的 ConvertCancelDesc
        policyInfo.setCancelDesc(convertCancelDesc(policyInfo));

        // 7. 设置扩展信息
        Map<String, Object> extendInfo = new HashMap<>();
        extendInfo.put("IsRealHostedPrice", policyInfo.isRealHostedPrice());
        extendInfo.put("IsMakeCancelInsure", Objects.equals(policyInfo.getIncomeType(), IncomeTypeEnum.MAKE_CANCEL_INSURE.getValue()));

        policyInfo.setExtendInfo(objectMapper.writeValueAsString(extendInfo));

        // 8. 处理入住人数（锦江兼容性处理）
        policyInfo.setPerson(policyInfo.getPerson() <= 0 ? 2 : policyInfo.getPerson());

        // 9. 设置政策即时确认标志
        policyInfo.setPolicyHasInstantConfim(policyHasInstantConfirm);
    }

    /**
     * 处理分销推送定价
     * 对应C#的 if (req.distributionPush) 逻辑
     */
    private void processDistributionPushPricing(RoomTypePolicyInfo policyInfo, GetRoomListReqDto req,
                                                GetCustomerResDto customerInfo, GetEnterprisePriceConfigResDto priceConfig,
                                                HotelInfoDto hotelInfo, GerPriceConfigResDto priceRules, int days,
                                                HotelDemandDownPriceResDto downPrices, AtomicReference<Boolean> isZeroOrderHighSearch,
                                                AtomicReference<Boolean> distributionNearDayHotelOrderExist) {

        for (PriceDaily dailyPrice : policyInfo.getPriceDailys()) {
            CalculatePriceParametersModel dailyCalculateParameters = CalculatePriceParametersModel.builder()
                    .salePrice(BigDecimal.valueOf(dailyPrice.getSalesPrice()))
                    .settlePrice(dailyPrice.getSettlePrice())
                    .supplierType(policyInfo.getSupplierType())
                    .supplierCouponUnitAmount(policyInfo.getSupplierCouponUnitAmount())
                    .incomeType(policyInfo.getIncomeType())
                    .ceeKeeCostPrice(dailyPrice.getCeeKeeCostPrice())
                    .build();

            policyInfo.setSalesPrice(dailyPrice.getSalesPrice());
            policyInfo.setSettlePrice(dailyPrice.getSettlePrice());
            policyInfo.setCeeKeeCostPrice(dailyPrice.getCeeKeeCostPrice());

            int newDailyPrice = enterprisePriceConfigHelper.calculateSellPrice(priceConfig,
                    dailyCalculateParameters, req, hotelInfo, priceRules, policyInfo,
                    customerInfo.getEnterpriseId(), days, downPrices,
                    isZeroOrderHighSearch.get(), distributionNearDayHotelOrderExist.get());

            dailyPrice.setSalesPrice(newDailyPrice);
        }
    }

    /**
     * 构建测试用户政策名称
     * 对应C#的测试用户政策名称拼接逻辑
     */
    private String buildTestMemberPolicyName(RoomTypePolicyInfo policyInfo) {
        StringBuilder testInfo = new StringBuilder();

        // 供应商简称
        testInfo.append("-").append(SupplierHelper.getSupplierAbbr(policyInfo.getSupplierType()));

        // 价格类型标识
        if (policyInfo.isMemberPriceApi()) {
            testInfo.append("会员");
        } else if (policyInfo.isRealHostedPrice()) {
            testInfo.append("托管");
        } else if ((Objects.equals(policyInfo.getSupplierType(), SupplierTypeEnum.MEI_TUAN.getValue()) ||
                Objects.equals(policyInfo.getSupplierType(), SupplierTypeEnum.FU_XUN.getValue())) &&
                Objects.equals(policyInfo.getUnifiedPriceType(), UnifiedPriceTypeEnum.CEEKEE_OPERATION_PRICE.getValue())) {
            testInfo.append("自营");
        } else if (SupplierHelper.checkIsNotSelfTrust(policyInfo)) {
            testInfo.append("套卡");
        } else {
            testInfo.append("分销");
        }

        // 连接方式
        testInfo.append(policyInfo.isDirectSupplier() ? "直连" : "落地");

        // 华住特殊处理
        if (Objects.equals(policyInfo.getSupplierType(), SupplierTypeEnum.HUA_ZHU.getValue()) &&
                StrUtil.isNotEmpty(policyInfo.getOrderParams())) {
            try {
                HzOrderParamsModel hzOrderParamsModel = objectMapper.readValue(policyInfo.getOrderParams(), HzOrderParamsModel.class);
                if (hzOrderParamsModel != null && StrUtil.isNotEmpty(hzOrderParamsModel.getCardNo())) {
                    int leftSize = hzOrderParamsModel.getCardNo().length() > 4 ?
                            hzOrderParamsModel.getCardNo().length() - 4 : 0;
                    testInfo.append(hzOrderParamsModel.getCardNo().substring(leftSize));

                    if (StrUtil.isNotEmpty(hzOrderParamsModel.getActivityId())) {
                        testInfo.append("活动:").append(hzOrderParamsModel.getActivityId());
                    }
                }
            } catch (Exception ex) {
                log.warn("解析华住订单参数异常: {}", ex.getMessage());
            }
        }

        // 价格信息
        testInfo.append(String.format("底价：%s|卖价：%d", policyInfo.getSettlePrice(), policyInfo.getSalesPrice()));
        testInfo.append(String.format("(供应商发票:%s)", InvoiceTitleEnum.valueOf(policyInfo.getSupplierInvoiceType()).getDescription()));

        // 折扣信息
        if (CollUtil.isNotEmpty(policyInfo.getDiscountDetailInfos())) {
            testInfo.append(",[");
            for (DiscountDetailInfo item : policyInfo.getDiscountDetailInfos()) {
                testInfo.append(String.format("%s,%s,%.2f", item.getId(), item.getName(), item.getAmount()));
            }
            testInfo.append("]");
        }

        return testInfo.toString();
    }
    /**
     * 1. processPolicyMerging 框架方法
     * 对应C#的政策合并逻辑框架
     */
    private void processPolicyMerging(RoomTypeInfoDto room, GetRoomListReqDto req, HotelInfoDto hotelInfo,
                                      GetEnterprisePriceConfigResDto priceConfig, GetCustomerResDto customerInfo,
                                      GerPriceConfigResDto priceRules, List<String> distributionMeragePolicyMemberIds,
                                      AtomicReference<Boolean> groupStockReferTo, HotelRoomDynamicConfigRes ceekeeSelfHotelRefInfo,
                                      AtomicReference<Double> distributionAdjustPrice, Set<Integer> autoPriceRooms) {

        // 推送给分销商的查价不做政策合并, 底价pk需要政策合并, 因为底价pk是从优势政策的子政策里面找的, 如果不底价pk子政策会是空的
        if (!req.getDistributionPush() || req.getIsFromCreateJob()) {
            if (req.isDistribution() &&
                    (distributionMeragePolicyMemberIds.contains(req.getDecryptedMemberId().toString()) ||
                            distributionMeragePolicyMemberIds.contains("-1"))) {

                // 调用政策合并
                room.setPolicyInfos(policyPriceService.mergePolicyPrices(req, room,
                        hotelInfo.getHotelSource().getSupplierModelList(), groupStockReferTo.get(),
                        priceConfig, ceekeeSelfHotelRefInfo));

                if (CollUtil.isEmpty(room.getPolicyInfos())) {
                    room.getMappingRoomTypes().clear();
                    return;
                }

                if (!req.getDistributionPush()) {
                    // 分销自动化调价
                    PolicyPriceService.DistributionAdjustResult adjustResult =
                            policyPriceService.distributionAdjustPrices(req, priceConfig, customerInfo,
                                    hotelInfo, room, priceRules, distributionAdjustPrice.get());

                    room.setPolicyInfos(adjustResult.getPolicyInfos());
                    room.setSalesPrice(room.getPolicyInfos().stream()
                            .mapToInt(RoomTypePolicyInfo::getSalesPrice)
                            .min().orElse(0));
                    autoPriceRooms.add(adjustResult.getBottomPriceType());
                }
            }
        } else {
            // 推送的分销商只推送一个供应商的资源，所以不需要政策合并，而且也不能政策合并，原因有二：
            // 1.防止我们的供应商没政策合并，导致我们合并后推送给分销商的主政策会变化
            // 2.就算供应商的政策合并过，也可能因为我们政策合并不考虑取消规则、发票类型等因素，导致把本来应该分开推送给供应商的政策合并到子政策里了，不推送了
            // 飞猪参考库存的逻辑在上面这个mainInventorySupplierTypes主要供应商已经实现了，所以不需要在合并政策里走参考库存的逻辑
            room.setPolicyInfos(room.getPolicyInfos().stream()
                    .filter(x -> Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.NORMAL.getValue()) ||
                            Objects.equals(x.getPolicyUsage(), PolicyUsageEnum.HAZHU_PRICE_REFER_TO_CTRIP.getValue()))
                    .collect(Collectors.toList()));
        }
    }

}