package com.ceekee.hotel.query.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ceekee.hotel.query.common.HotelHelper;
import com.ceekee.hotel.query.common.PublicConfigHelper;
import com.ceekee.hotel.query.common.SupplierMemberBuilder;
import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.dto.GetRoomListReqDto;
import com.ceekee.hotel.query.dto.HotelInfoDto;
import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.policyquery.*;
import com.ceekee.hotel.query.dto.priceconfig.DistributionPriceConfigResDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.dto.priceconfig.PriceConfigInfo;
import com.ceekee.hotel.query.dto.room.*;
import com.ceekee.hotel.query.entity.DistributorConfig;
import com.ceekee.hotel.query.enums.*;
import com.ceekee.hotel.query.repository.IDistributorConfigRepository;
import com.ceekee.hotel.query.service.HotelPolicyQueryService;
import com.ceekee.hotel.query.service.IExternalApiService;
import com.ceekee.hotel.query.service.ISupplierMemberService;
import com.ceekee.hotel.query.utils.ConstantDatas;
import com.ceekee.hotel.query.utils.LogUtils;
import com.ceekee.hotel.query.utils.UltraHighPerformanceConverter;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class HotelPolicyQueryServiceImpl implements HotelPolicyQueryService {

    @Value("${SearchLocalInDays}")
    private int searchLocalInDays;

    @Autowired
    private PublicConfigHelper publicConfigHelper;

    @Autowired
    private IExternalApiService externalApiService;

    @Autowired
    private SupplierMemberBuilder supplierMemberBuilder;

    @Autowired
    private ISupplierMemberService supplierMemberService;

    @Autowired
    private IDistributorConfigRepository distributorConfigRepository;
    @Autowired
    private SupplierTrustPolicyBuilder supplierTrustPolicyBuilder;
    @Autowired
    private RoomTypePolicyBuilder roomTypePolicyBuilder;

    /**
     * 查询房型政策信息 - 主入口方法
     */
    @Override
    public List<RoomTypeInfoDto> queryRoomsAndPolicies(GetRoomListReqDto req,
                                                       GetCustomerResDto customerInfo,
                                                       List<SupplierHotelMappingModel> hotelMappings,
                                                       boolean isDistribution,
                                                       HotelInfoDto hotelInfo,
                                                       BigDecimal timeOutOfSeconds,
                                                       GetEnterprisePriceConfigResDto priceConfig,
                                                       String guid) throws JsonProcessingException {

        if (CollUtil.isEmpty(hotelMappings)) {
            return null;
        }

        // 1. 初始化配置和变量
        QueryContext context = initializeQueryContext(req, customerInfo, isDistribution, guid, timeOutOfSeconds);

        // 2. 处理分销相关逻辑
        if (isDistribution) {
            if (!processDistributionLogic(req, customerInfo, hotelMappings, hotelInfo, context)) {
                return null;
            }
        } else {
            processNonDistributionLogic(req, customerInfo, context);
        }

        // 3. 处理托管信息
        processTrustInfo(req, customerInfo, hotelMappings, hotelInfo, isDistribution, context);

        // 4. 性能优化处理
        hotelMappings = optimizeHotelMappings(req, customerInfo, hotelMappings, context);

        // 5. 查询所有供应商政策
        List<RoomTypeInfoDto> results = queryAllSupplierPolicies(req, customerInfo, hotelMappings, hotelInfo, context);

        // 6. 后处理结果
        return postProcessResults(req, results, context);
    }

    /**
     * 1. 初始化查询上下文
     */
    private QueryContext initializeQueryContext(GetRoomListReqDto req,
                                                GetCustomerResDto customerInfo,
                                                boolean isDistribution,
                                                String guid,
                                                BigDecimal timeOutOfSeconds) {

        // 配置价格查询策略
        List<Long> notSearchDBPriceEnterpriseIds = publicConfigHelper.notSearchLocalDBPriceEnterprise();
        req.setIsLocalDBPriceAvailable(notSearchDBPriceEnterpriseIds.contains(-1L) ||
                !notSearchDBPriceEnterpriseIds.contains(customerInfo.getEnterpriseId()));

        // 华住落地开关
        List<Long> huazhuSearchLocalEnterpriseIds = publicConfigHelper.huazhuSearchLocalEnterpriseIds();
        req.setIsHuazhuSearchLocal(huazhuSearchLocalEnterpriseIds.contains(1L) ||
                huazhuSearchLocalEnterpriseIds.contains(customerInfo.getEnterpriseId()));

        return QueryContext.builder()
                .guid(guid)
                .timeOutOfSeconds(timeOutOfSeconds)
                .monitorLog(new StringBuilder())
                .startTime(System.currentTimeMillis())
                .totalStartTime(System.currentTimeMillis())
                .supplierMemberInfos(new ArrayList<>())
                .supplierTrustInfos(new ArrayList<>())
                .pricingSupplierTrustInfos(new ArrayList<>())
                .distributionPriceConfigs(new ArrayList<>())
                .isCtripCouponUsable(false)
                .isTryToFetchFromCacheQueryPolicies(true)
                .isTestMember(publicConfigHelper.getHotelTestMemberIds().contains(req.getDecryptedMemberId().toString()))
                .supplierHotelWithoutTrustNoConfigs(publicConfigHelper.getSupplierHotelWithoutTrustNoConfig())
                .isSearchPriceOptimize(false)
                .build();
    }

    /**
     * 2. 处理分销相关逻辑
     */
    private boolean processDistributionLogic(GetRoomListReqDto req,
                                             GetCustomerResDto customerInfo,
                                             List<SupplierHotelMappingModel> hotelMappings,
                                             HotelInfoDto hotelInfo,
                                             QueryContext context) throws JsonProcessingException {

        // 2.1 查询分销价格投放配置
        DistributionPriceConfigResDto distributionPrices = queryDistributionPriceConfig(req, customerInfo, hotelMappings);
        context.recordTime("查询分销价格投放配置");

        if (distributionPrices == null) {
            LogUtils.logBusinessWarning(log, "查询投放返回无结果",
                    String.format("查询投放返回无结果，企业id：%d，酒店id：%d", customerInfo.getEnterpriseId(), req.getHotelId()),
                    0L, "查询投放",
                    req.getDecryptedMemberId().toString(), req.getHotelId().toString());
            return false;
        }

        // 2.2 处理分销价格配置
        processDistributionPriceConfig(req, hotelMappings, hotelInfo, distributionPrices, context);

        // 2.3 处理分销会员逻辑
        processDistributionMemberLogic(req, customerInfo, context);
        context.recordTime("构建套手机号的会员");

        // 2.4 处理推资源模式
        processDistributionPushMode(customerInfo, context);

        return true;
    }

    /**
     * 2.1 查询分销价格投放配置
     */
    private DistributionPriceConfigResDto queryDistributionPriceConfig(GetRoomListReqDto req,
                                                                       GetCustomerResDto customerInfo,
                                                                       List<SupplierHotelMappingModel> hotelMappings) throws JsonProcessingException {
        List<Integer> hotelMappingSupplierTypes = hotelMappings.stream()
                .map(SupplierHotelMappingModel::getSupplierType)
                .collect(Collectors.toList());

        DistributionPriceConfigReqDto configReq = DistributionPriceConfigReqDto.builder()
                .hotelId(req.getHotelId())
                .enterpriseId(customerInfo.getEnterpriseId())
                .supplierTypeList(hotelMappingSupplierTypes)
                .build();

        return externalApiService.getDistributionPriceConfig(configReq, req.getIsFromCreateJob());
    }

    /**
     * 2.2 处理分销价格配置
     */
    private void processDistributionPriceConfig(GetRoomListReqDto req,
                                                List<SupplierHotelMappingModel> hotelMappings,
                                                HotelInfoDto hotelInfo,
                                                DistributionPriceConfigResDto distributionPrices,
                                                QueryContext context) {
        if (req.getIsFromCreateJob()) {
            context.setDistributionPriceConfigs(distributionPrices.getBasicPriceList());
        } else {
            context.setDistributionPriceConfigs(distributionPrices.getQueryPriceList());
            // 处理参考库存逻辑
            processReferenceStockLogic(req, hotelMappings, hotelInfo, context);
        }
    }

    /**
     * 2.2.1 处理参考库存逻辑 - 修复逻辑错误
     */
    private void processReferenceStockLogic(GetRoomListReqDto req,
                                            List<SupplierHotelMappingModel> hotelMappings,
                                            HotelInfoDto hotelInfo,
                                            QueryContext context) {
        // 修复：途牛C端跳过逻辑  
        if (req.getDecryptedMemberId().equals(6633873L)) {
            return;
        }

        // 修复：日期和酒店等级检查逻辑
        if (!HotelHelper.isSearchLocalInDays(req.getArrivalDate().toLocalDate(), req.getDepartureDate().toLocalDate(), searchLocalInDays) ||
                !ConstantDatas.HIGH_GRADE.contains(hotelInfo.getHotelSource().getHotelGrade())) {
            return;
        }

        List<String> distributionMergePolicyMemberIds = publicConfigHelper.getDistributionMergePolicySwitch();
        if (!distributionMergePolicyMemberIds.contains(req.getDecryptedMemberId().toString()) &&
                !distributionMergePolicyMemberIds.contains("-1")) {
            return;
        }

        // 添加携程会员价参考
        addCtripMemberPriceReference(hotelMappings, context);

        // 添加美团分销价参考
        addMeituanDistributionPriceReference(hotelMappings, context);

        // 添加华住托管价参考
        addHuazhuTrustPriceReference(req, hotelMappings, context);
    }

    /**
     * 2.3 处理分销会员逻辑
     */
    private void processDistributionMemberLogic(GetRoomListReqDto req, GetCustomerResDto customerInfo, QueryContext context) throws JsonProcessingException {
        if (!StringUtils.hasText(req.getPhoneNumber())) {
            return;
        }

        List<PriceConfigInfo> distributionMemberPrice = context.getDistributionPriceConfigs().stream()
                .filter(p -> Arrays.stream(p.getPriceType().split(","))
                        .mapToInt(Integer::parseInt)
                        .anyMatch(q -> q == ResourceTypeNewEnum.PEOPLE_MEMBER.ordinal()))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(distributionMemberPrice)) {
            return;
        }

        // 查询会员信息
        GetSupplierMembersReqDto getSupplierMembersReq = UltraHighPerformanceConverter.toSupplierMembersReq(req);
        List<SupplierMember> memberInfos = querySupplierMemberInfos(getSupplierMembersReq, customerInfo, distributionMemberPrice);

        // 构建套手机号的会员
        context.setSupplierMemberInfos(supplierMemberBuilder.buildCoverSupplierMember(req, memberInfos, getSupplierMembersReq, null));
    }

    /**
     * 3. 处理非分销逻辑
     */
    private void processNonDistributionLogic(GetRoomListReqDto req, GetCustomerResDto customerInfo, QueryContext context) throws JsonProcessingException {
        // 个人会员
        GetSupplierMembersReqDto getSupplierMembersReq = UltraHighPerformanceConverter.toSupplierMembersReq(req);
        List<SupplierMember> memberInfos = supplierMemberService.getSupplierMembersInfosAsync(getSupplierMembersReq, customerInfo);

        // 构建套手机号的会员
        context.setSupplierMemberInfos(supplierMemberBuilder.buildCoverSupplierMember(req, memberInfos, getSupplierMembersReq, null));

        // 设置搜索价格优化标志
        context.setSearchPriceOptimize(
                !req.isDistribution() && !req.getIsFromCreateJob() && !context.isTestMember() && publicConfigHelper.isSearchPriceOptimize(customerInfo.getEnterpriseId()));
    }

    /**
     * 4. 处理托管信息
     */
    private void processTrustInfo(GetRoomListReqDto req, GetCustomerResDto customerInfo,
                                  List<SupplierHotelMappingModel> hotelMappings, HotelInfoDto hotelInfo,
                                  boolean isDistribution, QueryContext context) throws JsonProcessingException {

        // 修复：托管价格配置获取逻辑
        List<PriceConfigInfo> distributionCardPoolPrice = context.getDistributionPriceConfigs().stream()
                .filter(p -> Arrays.stream(p.getPriceType().split(","))
                        .mapToInt(Integer::parseInt)
                        .anyMatch(q -> q == ResourceTypeNewEnum.TRUST.ordinal()))
                .collect(Collectors.toList());

        if (StringUtils.hasText(hotelInfo.getGroupName()) ||
                hotelMappings.stream().anyMatch(m -> ConstantDatas.MONOMER_TRUST_SUPPLIER_TYPES.contains(SupplierTypeEnum.valueOf(m.getSupplierType())))) {

            if (!isDistribution || CollUtil.isNotEmpty(distributionCardPoolPrice)) {
                // 查询托管信息
                context.setSupplierTrustInfos(supplierMemberService.getHotelSupplierTrustInfo(req));
                context.setPricingSupplierTrustInfos(publicConfigHelper.getGroupHotelCards());
                context.recordTime("获取酒店供应商托管信息耗时");
            }
        }

        // 修复：分销且无托管配置时直接返回
        if (isDistribution && CollUtil.isEmpty(distributionCardPoolPrice)) {
            return;
        }

        // 查询托管信息
        context.setSupplierTrustInfos(supplierMemberService.getHotelSupplierTrustInfo(req));
        context.setPricingSupplierTrustInfos(publicConfigHelper.getGroupHotelCards());
        context.recordTime("获取酒店供应商托管信息耗时");

        // 处理只套卡逻辑
        processOnlyTrustCardLogic(req, hotelMappings, context);

        // 处理指定渠道+供应商不使用套卡
        processSupplierWithoutTrustLogic(req, hotelMappings, context);
    }

    /**
     * 5. 优化酒店映射 - 修复条件判断
     */
    private List<SupplierHotelMappingModel> optimizeHotelMappings(GetRoomListReqDto req,
                                                                  GetCustomerResDto customerInfo,
                                                                  List<SupplierHotelMappingModel> hotelMappings,
                                                                  QueryContext context) {

        // 性能优化，自营平台客户端查价，只查指定类型的价格
        if (req.isDistributionOrUniversity() || !context.isSearchPriceOptimize()) {
            return hotelMappings;
        }

        List<SupplierTypeEnum> supplierTypes = determineOptimizedSupplierTypes(customerInfo, context, hotelMappings);

        return hotelMappings.stream()
                .filter(n -> supplierTypes.contains(SupplierTypeEnum.valueOf(n.getSupplierType())))
                .collect(Collectors.toList());
    }

    /**
     * 6. 查询所有供应商政策 - 重构任务执行逻辑
     */
    private List<RoomTypeInfoDto> queryAllSupplierPolicies(GetRoomListReqDto req,
                                                           GetCustomerResDto customerInfo,
                                                           List<SupplierHotelMappingModel> hotelMappings,
                                                           HotelInfoDto hotelInfo,
                                                           QueryContext context) {
        Integer cacheTime = publicConfigHelper.supplierPolicyCacheTime();
        context.recordTime("查询供应商会员、集团托管信息耗时、配置耗时");

        List<RoomTypeInfoDto> results = new ArrayList<>();

        // 准备查询任务
        List<Callable<List<RoomTypeInfoDto>>> queryTasks = prepareSupplierQueryTasks(
                req, customerInfo, hotelMappings, hotelInfo, context, cacheTime);

        // 执行查询任务
        executeQueryTasks(queryTasks, context, results);

        return results;
    }

    /**
     * 7. 后处理结果
     */
    private List<RoomTypeInfoDto> postProcessResults(GetRoomListReqDto req,
                                                     List<RoomTypeInfoDto> results,
                                                     QueryContext context) {

        context.recordTime("查询所有供应商政策价格耗时");
        logPerformanceMetrics(req, context);

        if (CollUtil.isEmpty(results)) {
            return null;
        }

        // 过滤无效房型
        results.removeIf(x -> !StringUtils.hasText(x.getName()) || "其他".equals(x.getName()));

        // 处理参考库存逻辑
        if (req.isDistribution()) {
            processReferToStockResults(results, context);
            processInvoiceTypeFiltering(req, results, context);
        }

        return results;
    }



    /**
     * 2.4 处理推资源模式
     */
    private void processDistributionPushMode(GetCustomerResDto customerInfo, QueryContext context) {
        try {
            // 飞猪、美团等是推资源模式 不设置价格列表缓存
            DistributorConfig distributorConfig = distributorConfigRepository.getDistributorConfigV2(customerInfo.getCKCCId());
            if (distributorConfig != null && Boolean.TRUE.equals(distributorConfig.getIsPush())) {
                context.setTryToFetchFromCacheQueryPolicies(false);
            }
        } catch (Exception e) {
            log.warn("获取分销配置失败，使用默认设置", e);
        }
    }

    /**
     * 添加携程会员价参考 - 修复条件判断
     */
    private void addCtripMemberPriceReference(List<SupplierHotelMappingModel> hotelMappings, QueryContext context) {
        // 修复：条件判断与.NET版本保持一致
        if (hotelMappings.stream().anyMatch(n -> n.getSupplierType().equals(SupplierTypeEnum.CTRIP.getValue())) &&
                (context.getDistributionPriceConfigs().stream().noneMatch(n ->
                        n.getSupplierType().equals(SupplierTypeEnum.CTRIP.ordinal()) && n.getPriceType().contains("2")) ||
                        context.getDistributionPriceConfigs().stream().anyMatch(n ->
                                n.getSupplierType().equals(SupplierTypeEnum.CTRIP.ordinal()) && n.getPriceType().contains("-1")))) {

            // 如果存在-1配置，先移除
            if (context.getDistributionPriceConfigs().stream().anyMatch(n ->
                    n.getSupplierType().equals(SupplierTypeEnum.CTRIP.ordinal()) && n.getPriceType().contains("-1"))) {
                context.getDistributionPriceConfigs().removeIf(n ->
                        n.getSupplierType().equals(SupplierTypeEnum.CTRIP.ordinal()));
            }

            PriceConfigInfo ctripConfig = PriceConfigInfo.builder()
                    .supplierType(SupplierTypeEnum.CTRIP.ordinal())
                    .priceType("1,2")  // 修复：应该包含分销价格和会员价格
                    .isForReferToStock(true)
                    .build();
            context.getDistributionPriceConfigs().add(ctripConfig);
        }
    }

    /**
     * 添加美团分销价参考 - 修复条件判断
     */
    private void addMeituanDistributionPriceReference(List<SupplierHotelMappingModel> hotelMappings, QueryContext context) {
        // 修复：条件判断与.NET版本保持一致
        if (hotelMappings.stream().anyMatch(n -> n.getSupplierType().equals(SupplierTypeEnum.MEI_TUAN.getValue())) &&
                (context.getDistributionPriceConfigs().stream().noneMatch(n ->
                        n.getSupplierType().equals(SupplierTypeEnum.MEI_TUAN.ordinal()) && n.getPriceType().contains("1")) ||
                        context.getDistributionPriceConfigs().stream().anyMatch(n ->
                                n.getSupplierType().equals(SupplierTypeEnum.MEI_TUAN.ordinal()) && n.getPriceType().contains("-1")))) {

            // 如果存在-1配置，先移除
            if (context.getDistributionPriceConfigs().stream().anyMatch(n ->
                    n.getSupplierType().equals(SupplierTypeEnum.MEI_TUAN.ordinal()) && n.getPriceType().contains("-1"))) {
                context.getDistributionPriceConfigs().removeIf(n ->
                        n.getSupplierType().equals(SupplierTypeEnum.MEI_TUAN.ordinal()));
            }

            PriceConfigInfo meituanConfig = PriceConfigInfo.builder()
                    .supplierType(SupplierTypeEnum.MEI_TUAN.ordinal())
                    .priceType("1")
                    .isForReferToStock(true)
                    .build();
            context.getDistributionPriceConfigs().add(meituanConfig);
        }
    }

    /**
     * 添加华住托管价参考
     */
    private void addHuazhuTrustPriceReference(GetRoomListReqDto req,
                                              List<SupplierHotelMappingModel> hotelMappings,
                                              QueryContext context) {
        // 分销参考库存,如果是华住走托管价,目前只有华住有落地价,等其他集团有落地价也进入参考
        if (req.getDecryptedMemberId().equals(6925222L)) {
            return;
        }

        Optional<SupplierHotelMappingModel> hotelMapping = hotelMappings.stream()
                .filter(n -> ConstantDatas.GROUP_SUPPLIER.contains(SupplierTypeEnum.valueOf(n.getSupplierType())))
                .findFirst();

        if (hotelMapping.isPresent() &&
                hotelMapping.get().getSupplierType() == SupplierTypeEnum.HUA_ZHU.getValue() &&
                context.getDistributionPriceConfigs().stream().noneMatch(n ->
                        n.getSupplierType().equals(hotelMapping.get().getSupplierType()) &&
                                n.getPriceType().contains(String.valueOf(ResourceTypeNewEnum.TRUST.ordinal())))) {

            PriceConfigInfo huazhuConfig = PriceConfigInfo.builder()
                    .supplierType(hotelMapping.get().getSupplierType())
                    .priceType(String.valueOf(ResourceTypeNewEnum.TRUST.ordinal()))
                    .isForReferToStock(true)
                    .build();
            context.getDistributionPriceConfigs().add(huazhuConfig);
        }
    }

    /**
     * 查询供应商会员信息
     */
    private List<SupplierMember> querySupplierMemberInfos(GetSupplierMembersReqDto getSupplierMembersReq,
                                                          GetCustomerResDto customerInfo,
                                                          List<PriceConfigInfo> distributionMemberPrice) throws JsonProcessingException {
        List<Integer> mappingSupplierType = getSupplierMembersReq.getSupplierTypes();
        List<SupplierTypeEnum> distributionMemberPriceSupplierTypes = distributionMemberPrice.stream()
                .map(p -> {
                    try {
                        return SupplierTypeEnum.valueOf(p.getSupplierType());
                    } catch (IllegalArgumentException e) {
                        log.warn("无效的供应商类型值: {}", p.getSupplierType());
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 酒店mapping与配置指定的供应商如果有交集则查会员信息
        if (mappingSupplierType.stream().map(SupplierTypeEnum::valueOf)
                .anyMatch(distributionMemberPriceSupplierTypes::contains)) {

            // 修改部分：转换为整数列表
            List<Integer> supplierTypeValues = distributionMemberPriceSupplierTypes.stream()
                    .map(SupplierTypeEnum::getValue)
                    .collect(Collectors.toList());

            getSupplierMembersReq.setSupplierTypes(supplierTypeValues);
            List<SupplierMember> supplierMemberInfos = supplierMemberService.getSupplierMembersInfosAsync(getSupplierMembersReq, customerInfo);
            // 筛选需要查询的供应商
            return supplierMemberInfos.stream()
                    .filter(q -> {
                        try {
                            return distributionMemberPriceSupplierTypes.contains(SupplierTypeEnum.valueOf(q.getSupplierType()));
                        } catch (IllegalArgumentException e) {
                            return false;
                        }
                    })
                    .collect(Collectors.toList());
        }

        return new ArrayList<>();
    }

    /**
     * 处理只套卡逻辑
     */
    private void processOnlyTrustCardLogic(GetRoomListReqDto req,
                                           List<SupplierHotelMappingModel> hotelMappings,
                                           QueryContext context) {
        // 可定检查，并且不pk的，托管订单
        if (req.getIsOnlyMappingTrustSupplier() != null &&
                context.getSupplierTrustInfos().stream().anyMatch(s ->
                        Objects.equals(s.getSupplierType(), req.getOnlyMappingTrustSupplier()) &&
                                Boolean.TRUE.equals(s.getIsSigned()))) {

            // 去掉其他mapping，只查与此供应商匹配的政策
            hotelMappings.removeIf(m -> !Objects.equals(m.getSupplierType(), req.getOnlyMappingTrustSupplier()));

            log.info("酒店政策查询触发不pk只套卡的逻辑，GUID: {}, 酒店ID: {}",
                    context.getGuid(), req.getHotelId());
        }
    }

    /**
     * 处理指定渠道+供应商不使用套卡
     */
    private void processSupplierWithoutTrustLogic(GetRoomListReqDto req,
                                                  List<SupplierHotelMappingModel> hotelMappings,
                                                  QueryContext context) {
        if (CollUtil.isEmpty(context.getSupplierHotelWithoutTrustNoConfigs())) {
            return;
        }

        context.getSupplierHotelWithoutTrustNoConfigs().forEach(c -> {
            if (Objects.equals(c.getPlatId(), req.getPlatId()) && !CollUtil.isEmpty(c.getSupplierTypes())) {
                c.getSupplierTypes().forEach(s -> {
                    if (hotelMappings.stream().anyMatch(m -> Objects.equals(m.getSupplierType(), s))) {
                        context.getSupplierTrustInfos().removeIf(st ->
                                Objects.equals(st.getSupplierType(), s) && !Boolean.TRUE.equals(st.getIsSelf()));
                    }
                });
            }
        });
    }

    /**
     * 确定优化后的供应商类型
     */
    private List<SupplierTypeEnum> determineOptimizedSupplierTypes(GetCustomerResDto customerInfo,
                                                                   QueryContext context,
                                                                   List<SupplierHotelMappingModel> hotelMappings) {
        List<SupplierTypeEnum> supplierTypes = new ArrayList<>();

        // 修复：托管判断逻辑，与.NET版本保持一致
        // 需要同时满足：1) 托管信息已签约 2) 托管供应商在酒店mapping中存在
        boolean hasTrustInfo = context.getSupplierTrustInfos().stream().anyMatch(n ->
                Boolean.TRUE.equals(n.getIsSigned()) &&
                        hotelMappings.stream().anyMatch(m -> Objects.equals(m.getSupplierType(), n.getSupplierType()))) ||
                // 这要注意自营托管没有托管卡号，所以不在SupplierTrustInfos里要单独判断
                // 有自己的托管卡,并且托管卡的供应商在当前酒店的mapping里则认为是托管酒店
                hotelMappings.stream().anyMatch(m ->
                        m.getSupplierType() == SupplierTypeEnum.CEEKEE_TRUST.getValue() &&
                                Objects.equals(m.getTrustEnterpriseId(), customerInfo.getEnterpriseId()));

        if (hasTrustInfo) {
            supplierTypes.add(SupplierTypeEnum.CTRIP);
            supplierTypes.add(SupplierTypeEnum.AZGO);

            // 添加已签约的托管供应商
            supplierTypes.addAll(context.getSupplierTrustInfos().stream()
                    .filter(n -> Boolean.TRUE.equals(n.getIsSigned()))
                    .map(searchCompanyMemberResDto -> SupplierTypeEnum.valueOf(searchCompanyMemberResDto.getSupplierType()))
                    .distinct()
                    .collect(Collectors.toList()));

            // 自营托管的处理
            supplierTypes.addAll(hotelMappings.stream()
                    .filter(m -> m.getSupplierType() == SupplierTypeEnum.CEEKEE_TRUST.getValue() &&
                            Objects.equals(m.getTrustEnterpriseId(), customerInfo.getEnterpriseId()))
                    .map(supplierHotelMappingModel -> SupplierTypeEnum.valueOf(supplierHotelMappingModel.getSupplierType()))
                    .distinct()
                    .collect(Collectors.toList()));
        } else {
            // 没有托管信息时的默认供应商
            supplierTypes = new ArrayList<>(Arrays.asList(
                    SupplierTypeEnum.CTRIP, SupplierTypeEnum.MEI_TUAN, SupplierTypeEnum.FEI_ZHU));

            // 修复：如果没有主要供应商在mapping中，才添加备选供应商
            List<SupplierTypeEnum> finalSupplierTypes = supplierTypes;
            if (hotelMappings.stream().noneMatch(m -> finalSupplierTypes.contains(SupplierTypeEnum.valueOf(m.getSupplierType())))) {
                supplierTypes.addAll(Arrays.asList(
                        SupplierTypeEnum.PIAO_YI, SupplierTypeEnum.DA_DU_SHI, SupplierTypeEnum.TI_TAN));
            }

            if (!CollUtil.isEmpty(context.getSupplierMemberInfos())) {
                supplierTypes.addAll(context.getSupplierMemberInfos().stream()
                        .map(supplierMember -> SupplierTypeEnum.valueOf(supplierMember.getSupplierType()))
                        .distinct()
                        .collect(Collectors.toList()));
            }
            supplierTypes.add(SupplierTypeEnum.AZGO);
        }

        return supplierTypes.stream().distinct().collect(Collectors.toList());
    }


    /**
     * 准备供应商查询任务 - 重构复杂的供应商查询逻辑
     */
    private List<Callable<List<RoomTypeInfoDto>>> prepareSupplierQueryTasks(GetRoomListReqDto req,
                                                                            GetCustomerResDto customerInfo,
                                                                            List<SupplierHotelMappingModel> hotelMappings,
                                                                            HotelInfoDto hotelInfo,
                                                                            QueryContext context,
                                                                            Integer cacheTime) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        for (SupplierHotelMappingModel mapping : hotelMappings) {
            // 分销投放配置检查
            if (req.isDistribution()) {
                PriceConfigInfo distributionConfig = context.getDistributionPriceConfigs().stream()
                        .filter(p -> p.getSupplierType() == mapping.getSupplierType().intValue())
                        .findFirst().orElse(null);

                if (distributionConfig == null) {
                    continue; // 分销投放后台如果没有配置此供应商则跳过
                }

                List<ResourceTypeNewEnum> resourceTypeList = Arrays.stream(distributionConfig.getPriceType().split(","))
                        .map(p -> ResourceTypeNewEnum.values()[Integer.parseInt(p)])
                        .collect(Collectors.toList());

                // 分销投放如果配置了供应商，但是类型是不输出也跳过
                if (resourceTypeList.contains(ResourceTypeNewEnum.NON)) {
                    continue;
                }
            }

            // 根据供应商类型创建不同的查询任务
            List<Callable<List<RoomTypeInfoDto>>> supplierTasks = createSupplierSpecificTasks(
                    req, customerInfo, mapping, hotelInfo, context, cacheTime);
            tasks.addAll(supplierTasks);
        }

        return tasks;
    }

    /**
     * 创建特定供应商的查询任务
     */
    private List<Callable<List<RoomTypeInfoDto>>> createSupplierSpecificTasks(GetRoomListReqDto req,
                                                                              GetCustomerResDto customerInfo,
                                                                              SupplierHotelMappingModel mapping,
                                                                              HotelInfoDto hotelInfo,
                                                                              QueryContext context,
                                                                              Integer cacheTime) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        SupplierTypeEnum supplierType = SupplierTypeEnum.valueOf(mapping.getSupplierType());

        // 获取当前供应商的会员信息
        List<SupplierMember> currentSupplierMembers = context.getSupplierMemberInfos().stream()
                .filter(x -> x.getSupplierType() == supplierType.getValue())
                .collect(Collectors.toList());

        SupplierMember primaryMember = currentSupplierMembers.isEmpty() ?
                new SupplierMember() : currentSupplierMembers.get(0);

        // 根据供应商类型处理不同的查询逻辑
        switch (supplierType) {
            case CTRIP:
                tasks.addAll(createCtripQueryTasks(req, customerInfo, mapping, hotelInfo, context,
                        primaryMember, currentSupplierMembers));
                break;

            case MEI_TUAN:
                tasks.addAll(createMeituanQueryTasks(req, customerInfo, mapping, hotelInfo, context,
                        primaryMember, currentSupplierMembers));
                break;

            case HUA_ZHU:
            case JIN_JIANG:
            case RU_JIA:
                tasks.addAll(createGroupHotelQueryTasks(req, customerInfo, mapping, hotelInfo, context,
                        primaryMember, currentSupplierMembers));
                break;

            default:
                tasks.addAll(createDefaultQueryTasks(req, customerInfo, mapping, hotelInfo, context,
                        primaryMember, currentSupplierMembers));
                break;
        }

        return tasks;
    }

    /**
     * 创建携程查询任务
     */
    private List<Callable<List<RoomTypeInfoDto>>> createCtripQueryTasks(GetRoomListReqDto req,
                                                                        GetCustomerResDto customerInfo,
                                                                        SupplierHotelMappingModel mapping,
                                                                        HotelInfoDto hotelInfo,
                                                                        QueryContext context,
                                                                        SupplierMember primaryMember,
                                                                        List<SupplierMember> allMembers) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        // 获取分销配置
        PriceConfigInfo distributionConfig = getDistributionConfig(context, SupplierTypeEnum.valueOf(mapping.getSupplierType()));
        List<ResourceTypeNewEnum> resourceTypeList = getResourceTypeList(distributionConfig);

        // 基础查询请求
        GetSupplierRoomListReqDto baseRequest = buildBaseSupplierRequest(req, customerInfo, mapping, hotelInfo, context, primaryMember);

        // 如果有会员信息，查询会员价格
        if (StrUtil.isNotBlank(primaryMember.getSupplierMemberId())) {
            baseRequest.setIsMemberPriceApi(true);

            // 查分销价格，分销价格有时候比会员价格便宜
            if (shouldQueryDistributionPrice(req, resourceTypeList, context)) {
                tasks.add(createDistributionPriceTask(baseRequest, mapping, customerInfo, hotelInfo, context));
            }

            // 如果是分销，且有套的会员信息，投放没有配套卡则跳过
            if (shouldSkipMemberQuery(req, primaryMember, resourceTypeList)) {
                return tasks;
            }
        }

        // 查普通会员价
        if (shouldQueryDefaultMemberPrice(req, resourceTypeList, context)) {
            tasks.add(createDefaultMemberPriceTask(baseRequest, mapping, customerInfo, hotelInfo, context));
        }

        // 主查询任务
        tasks.add(createMainQueryTask(baseRequest, mapping, customerInfo, hotelInfo, context));

        // 多会员查询任务
        tasks.addAll(createMultiMemberQueryTasks(req, baseRequest, mapping, customerInfo, hotelInfo, context,
                allMembers, primaryMember, resourceTypeList));

        return tasks;
    }

    /**
     * 创建美团查询任务
     */
    private List<Callable<List<RoomTypeInfoDto>>> createMeituanQueryTasks(GetRoomListReqDto req,
                                                                          GetCustomerResDto customerInfo,
                                                                          SupplierHotelMappingModel mapping,
                                                                          HotelInfoDto hotelInfo,
                                                                          QueryContext context,
                                                                          SupplierMember primaryMember,
                                                                          List<SupplierMember> allMembers) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        // 构建托管策略
        SupplierTrustCoverPolicy trustCoverPolicy = supplierTrustPolicyBuilder.buildCoverPolicy(context.getSupplierTrustInfos(),
                mapping.getSupplierType(), customerInfo, req.getRefId(), req.isDistribution(),
                req.getIsFromCreateJob(), req.getIsGoLowerTrust());

        GetSupplierRoomListReqDto baseRequest = buildBaseSupplierRequest(req, customerInfo, mapping, hotelInfo, context, primaryMember);
        baseRequest.setSupplierTrustInfo(trustCoverPolicy.getSupplierTrustInfo());

        PriceConfigInfo distributionConfig = getDistributionConfig(context, SupplierTypeEnum.valueOf(mapping.getSupplierType()));
        List<ResourceTypeNewEnum> resourceTypeList = getResourceTypeList(distributionConfig);

        // 如果有会员手机号，查询会员价格
        if (StringUtils.hasText(primaryMember.getPhone())) {
            baseRequest.setIsMemberPriceApi(true);

            // 查分销价格
            if (!req.isDistribution() || resourceTypeList.contains(ResourceTypeNewEnum.DISTRIBUTION)) {
                tasks.add(createDistributionPriceTask(baseRequest, mapping, customerInfo, hotelInfo, context));
            }

            // 检查是否跳过会员查询
            if (shouldSkipMeituanMemberQuery(req, primaryMember, resourceTypeList)) {
                return tasks;
            }
        }

        // 主查询任务
        tasks.add(createMainQueryTask(baseRequest, mapping, customerInfo, hotelInfo, context));

        // 多会员查询任务
        tasks.addAll(createMultiMemberQueryTasks(req, baseRequest, mapping, customerInfo, hotelInfo, context,
                allMembers, primaryMember, resourceTypeList));

        return tasks;
    }

    /**
     * 创建集团酒店查询任务
     */
    private List<Callable<List<RoomTypeInfoDto>>> createGroupHotelQueryTasks(GetRoomListReqDto req,
                                                                             GetCustomerResDto customerInfo,
                                                                             SupplierHotelMappingModel mapping,
                                                                             HotelInfoDto hotelInfo,
                                                                             QueryContext context,
                                                                             SupplierMember primaryMember,
                                                                             List<SupplierMember> allMembers) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        // 构建托管策略
        SupplierTrustCoverPolicy trustCoverPolicy = supplierTrustPolicyBuilder.buildCoverPolicy(context.getSupplierTrustInfos(),
                mapping.getSupplierType(), customerInfo, req.getRefId(), req.isDistribution(),
                req.getIsFromCreateJob(), req.getIsGoLowerTrust());

        GetSupplierRoomListReqDto baseRequest = buildBaseSupplierRequest(req, customerInfo, mapping, hotelInfo, context, primaryMember);
        baseRequest.setSupplierTrustInfo(trustCoverPolicy.getSupplierTrustInfo());

        PriceConfigInfo distributionConfig = getDistributionConfig(context, SupplierTypeEnum.valueOf(mapping.getSupplierType()));
        List<ResourceTypeNewEnum> resourceTypeList = getResourceTypeList(distributionConfig);

        // 如果有其他托管信息，查询套卡价格
        if (trustCoverPolicy.getOtherSupplierTrustInfo() != null) {
            if (shouldQueryTrustPrice(req, resourceTypeList)) {
                tasks.add(createTrustPriceTask(baseRequest, trustCoverPolicy, mapping, customerInfo, hotelInfo, context));
            }
        }

        // 如果有托管信息，查询分销价格
        if (trustCoverPolicy.getSupplierTrustInfo() != null && shouldQueryGroupDistributionPrice(mapping)) {
            tasks.addAll(createGroupDistributionTasks(baseRequest, mapping, customerInfo, hotelInfo, context, resourceTypeList));
        }

        // 如果没有托管信息，使用定价卡
        if (trustCoverPolicy.getSupplierTrustInfo() == null && trustCoverPolicy.getOtherSupplierTrustInfo() == null) {
            tasks.addAll(createPricingTasks(req, baseRequest, mapping, customerInfo, hotelInfo, context));
        }

        // 主查询任务
        if (!shouldSkipMainQuery(req, trustCoverPolicy, resourceTypeList)) {
            tasks.add(createMainQueryTask(baseRequest, mapping, customerInfo, hotelInfo, context));
        }

        // 多会员查询任务
        tasks.addAll(createMultiMemberQueryTasks(req, baseRequest, mapping, customerInfo, hotelInfo, context,
                allMembers, primaryMember, resourceTypeList));

        return tasks;
    }

    /**
     * 创建默认查询任务
     */
    private List<Callable<List<RoomTypeInfoDto>>> createDefaultQueryTasks(GetRoomListReqDto req,
                                                                          GetCustomerResDto customerInfo,
                                                                          SupplierHotelMappingModel mapping,
                                                                          HotelInfoDto hotelInfo,
                                                                          QueryContext context,
                                                                          SupplierMember primaryMember,
                                                                          List<SupplierMember> allMembers) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        GetSupplierRoomListReqDto baseRequest = buildBaseSupplierRequest(req, customerInfo, mapping, hotelInfo, context, primaryMember);

        PriceConfigInfo distributionConfig = getDistributionConfig(context, SupplierTypeEnum.valueOf(mapping.getSupplierType()));
        List<ResourceTypeNewEnum> resourceTypeList = getResourceTypeList(distributionConfig);

        // 如果有会员信息，查询会员价格和分销价格
        if (StringUtils.hasText(primaryMember.getSupplierMemberId())) {
            baseRequest.setIsMemberPriceApi(true);

            if (shouldQueryDistributionPrice(req, resourceTypeList, context)) {
                tasks.add(createDistributionPriceTask(baseRequest, mapping, customerInfo, hotelInfo, context));
            }

            if (shouldSkipMemberQuery(req, primaryMember, resourceTypeList)) {
                return tasks;
            }
        }

        // 主查询任务
        tasks.add(createMainQueryTask(baseRequest, mapping, customerInfo, hotelInfo, context));

        // 多会员查询任务
        tasks.addAll(createMultiMemberQueryTasks(req, baseRequest, mapping, customerInfo, hotelInfo, context,
                allMembers, primaryMember, resourceTypeList));

        return tasks;
    }

    /**
     * 执行查询任务
     */
    private void executeQueryTasks(List<Callable<List<RoomTypeInfoDto>>> queryTasks,
                                   QueryContext context,
                                   List<RoomTypeInfoDto> results) {
        if (CollUtil.isEmpty(queryTasks)) {
            return;
        }

        try {
            ExecutorService executor = Executors.newFixedThreadPool(Math.min(queryTasks.size(), 10));
            long timeoutMs = context.getTimeOutOfSeconds().multiply(new BigDecimal("1000")).longValue();

            List<Future<List<RoomTypeInfoDto>>> futures = executor.invokeAll(queryTasks, timeoutMs, TimeUnit.MILLISECONDS);

            for (Future<List<RoomTypeInfoDto>> future : futures) {
                try {
                    if (!future.isCancelled()) {
                        List<RoomTypeInfoDto> roomTypes = future.get();
                        if (!CollUtil.isEmpty(roomTypes)) {
                            results.addAll(roomTypes);
                        }
                    }
                } catch (Exception e) {
                    log.warn("获取供应商查询结果失败", e);
                }
            }

            executor.shutdown();
        } catch (InterruptedException e) {
            log.error("执行供应商查询任务被中断", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 记录性能指标
     */
    private void logPerformanceMetrics(GetRoomListReqDto req, QueryContext context) {
        long totalElapsed = System.currentTimeMillis() - context.getTotalStartTime();
        long currentElapsed = System.currentTimeMillis() - context.getStartTime();

        StringBuilder logMessage = new StringBuilder()
                .append("查询房型政策性能统计 - ")
                .append("GUID: ").append(context.getGuid())
                .append(", 总耗时: ").append(totalElapsed).append("ms")
                .append(", 当前阶段耗时: ").append(currentElapsed).append("ms")
                .append(", 超时设置: ").append(context.getTimeOutOfSeconds()).append("s");

        if (totalElapsed > context.getTimeOutOfSeconds().multiply(new BigDecimal("1000")).longValue()) {
            log.warn("房型政策查询超时: {}\n详细耗时: {}", logMessage, context.getMonitorLog());
        } else {
            log.info("房型政策查询完成: {}\n详细耗时: {}", logMessage, context.getMonitorLog());
        }
    }

    /**
     * 处理参考库存结果
     */
    private void processReferToStockResults(List<RoomTypeInfoDto> results, QueryContext context) {
        if (CollUtil.isEmpty(results)) {
            return;
        }

        List<PriceConfigInfo> referToStockDistributionConfig = context.getDistributionPriceConfigs().stream()
                .filter(n -> Boolean.TRUE.equals(n.getIsForReferToStock()))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(referToStockDistributionConfig)) {
            return;
        }

        results.forEach(roomType -> {
            // 这里还没有房型合并，还是供应商原始的房型价格数据，所以只要判断房型的供应商类型就可以
            if (roomType.getFromSupplier().equals(SupplierTypeEnum.CTRIP.getValue())) {
                if (referToStockDistributionConfig.stream().anyMatch(n ->
                        n.getSupplierType().equals(roomType.getFromSupplier()) && n.getPriceType().equals("2"))) {
                    // 普通会员价
                    if (!CollUtil.isEmpty(roomType.getPolicyInfos())) {
                        roomType.getPolicyInfos().stream()
                                .filter(n -> Boolean.TRUE.equals(n.isMemberPriceApi()) ||
                                        UnifiedPriceTypeEnum.MEMBER_PRICE.getValue() == n.getUnifiedPriceType())
                                .forEach(policyInfo -> policyInfo.setPolicyUsage(PolicyUsageEnum.refertostock.getValue()));
                    }
                }
            } else if (roomType.getFromSupplier().equals(SupplierTypeEnum.HUA_ZHU.getValue())) {
                if (referToStockDistributionConfig.stream().anyMatch(n ->
                        n.getSupplierType().equals(roomType.getFromSupplier()) &&
                                n.getPriceType().equals(String.valueOf(ResourceTypeNewEnum.TRUST.ordinal())))) {
                    // 托管价
                    if (!CollUtil.isEmpty(roomType.getPolicyInfos())) {
                        roomType.getPolicyInfos().stream()
                                .filter(n -> !Boolean.TRUE.equals(n.isMemberPriceApi()) &&
                                        isNeedToMergePolicy(n) &&
                                        UnifiedPriceTypeEnum.Huazhu85DiscountWithBreakfastPrice.getValue() == n.getUnifiedPriceType())
                                .forEach(policyInfo -> policyInfo.setPolicyUsage(PolicyUsageEnum.refertostock.getValue()));
                    }
                }
            } else if (referToStockDistributionConfig.stream().anyMatch(n ->
                    n.getSupplierType().equals(roomType.getFromSupplier()) && n.getPriceType().equals("1"))) {
                // 分销价
                if (!CollUtil.isEmpty(roomType.getPolicyInfos())) {
                    roomType.getPolicyInfos().stream()
                            .filter(n -> !Boolean.TRUE.equals(n.isMemberPriceApi()) &&
                                    isNeedToMergePolicy(n) &&
                                    (UnifiedPriceTypeEnum.TRUST_PRICE.getValue() != n.getUnifiedPriceType() &&
                                            UnifiedPriceTypeEnum.MEMBER_PRICE.getValue() != n.getUnifiedPriceType()))
                            .forEach(policyInfo -> policyInfo.setPolicyUsage(PolicyUsageEnum.refertostock.getValue()));
                }
            } else if (referToStockDistributionConfig.stream().anyMatch(n ->
                    n.getSupplierType().equals(roomType.getFromSupplier()) &&
                            n.getPriceType().equals(String.valueOf(ResourceTypeNewEnum.TRUST.ordinal())))) {
                // 托管价
                if (!CollUtil.isEmpty(roomType.getPolicyInfos())) {
                    roomType.getPolicyInfos().stream()
                            .filter(n -> !Boolean.TRUE.equals(n.isMemberPriceApi()) &&
                                    isNeedToMergePolicy(n) &&
                                    UnifiedPriceTypeEnum.TRUST_PRICE.getValue() == n.getUnifiedPriceType())
                            .forEach(policyInfo -> policyInfo.setPolicyUsage(PolicyUsageEnum.refertostock.getValue()));
                }
            }
        });
    }

    /**
     * 处理发票类型过滤
     */
    private void processInvoiceTypeFiltering(GetRoomListReqDto req,
                                             List<RoomTypeInfoDto> results,
                                             QueryContext context) {
        if (CollUtil.isEmpty(results)) {
            return;
        }

        // 分销根据开票类型投放
        Map<Integer, String> invoiceMap = context.getDistributionPriceConfigs().stream()
                .filter(p -> StringUtils.hasText(p.getInvoiceType()) && !"-1".equals(p.getInvoiceType()))
                .collect(Collectors.toMap(
                        PriceConfigInfo::getSupplierType,
                        PriceConfigInfo::getInvoiceType,
                        (existing, replacement) -> existing));

        if (!invoiceMap.isEmpty()) {
            results.forEach(roomType -> {
                if (!CollUtil.isEmpty(roomType.getPolicyInfos())) {
                    roomType.setPolicyInfos(roomType.getPolicyInfos().stream()
                            .filter(policy -> filterPolicyByInvoiceConfig(policy, invoiceMap))
                            .collect(Collectors.toList()));
                }
            });
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 获取分销配置
     */
    private PriceConfigInfo getDistributionConfig(QueryContext context, SupplierTypeEnum supplierType) {
        return context.getDistributionPriceConfigs().stream()
                .filter(p -> p.getSupplierType() == supplierType.ordinal())
                .findFirst().orElse(null);
    }

    /**
     * 获取资源类型列表
     */
    private List<ResourceTypeNewEnum> getResourceTypeList(PriceConfigInfo distributionConfig) {
        if (distributionConfig == null) {
            return new ArrayList<>();
        }
        return Arrays.stream(distributionConfig.getPriceType().split(","))
                .map(p -> ResourceTypeNewEnum.values()[Integer.parseInt(p)])
                .collect(Collectors.toList());
    }

    /**
     * 构建基础供应商请求
     * 对应原C#代码中构建 GetSupplierRoomListReqDto 的逻辑
     */
    private GetSupplierRoomListReqDto buildBaseSupplierRequest(GetRoomListReqDto req,
                                                               GetCustomerResDto customerInfo,
                                                               SupplierHotelMappingModel mapping,
                                                               HotelInfoDto hotelInfo,
                                                               QueryContext context,
                                                               SupplierMember supplierMember) {

        // 付迅、美团特殊情况的自营价格处理，参考定价的逻辑的判断,没有配置自由价就是false
        boolean isDistributionNotCeekeePrice = context.getDistributionPriceConfigs().stream()
                .anyMatch(x -> (x.getSupplierType().equals(SupplierTypeEnum.FU_XUN.ordinal()) ||
                        x.getSupplierType().equals(SupplierTypeEnum.MEI_TUAN.ordinal())) &&
                        !x.getPriceType().contains("5"));

        // 获取分销价格配置信息
        PriceConfigInfo distributionPriceConfigInfo = context.getDistributionPriceConfigs().stream()
                .filter(p -> p.getSupplierType().equals(mapping.getSupplierType()))
                .findFirst().orElse(null);

        GetSupplierRoomListReqDto request = GetSupplierRoomListReqDto.builder()
                .checkInDate(req.getArrivalDate())
                .checkOutDate(req.getDepartureDate())
                .numberOfAdults(req.getNumberOfAdults())
                .childAges(req.getChildAges())
                .memberId(req.getMemberId())
                .decryptedMemberId(req.getDecryptedMemberId())
                .enterpriseId(customerInfo.getEnterpriseId())
                .platEnum(req.getPlatId())
                .refId(req.getRefId())
                .version(req.getVersion())
                .ctripRecommendLevel(hotelInfo.getHotelSource().getRecommendLevel())
                .cityCode(hotelInfo.getHotelSource().getCity() != null ? hotelInfo.getHotelSource().getCity().getId() : 0)
                .cityName(hotelInfo.getHotelSource().getCity() != null ? hotelInfo.getHotelSource().getCity().getName() : "")
                .geo(hotelInfo.getHotelSource().getGeo())
                .isTravelBussiness(req.getTravelBussiness())
                .isLocalDBPriceAvailable(req.getIsLocalDBPriceAvailable())
                .isHuazhuSearchLocal(req.getIsHuazhuSearchLocal())
                .lat(req.getLat())
                .lon(req.getLon())
                .clientIp(req.getClientIp())
                .policyIdGeneratorVerson(req.getPolicyIdGeneratorVerson())
                .timeOutOfSeconds(context.getTimeOutOfSeconds())
                .isFromCreateJob(req.getIsFromCreateJob())
                .onlyPolicy(req.getOnlyPolicy())
                .distributionPush(req.getDistributionPush())
                .starRating(hotelInfo.getHotelSource().getStarRating())
                .isDistributionNotCeekeePrice(isDistributionNotCeekeePrice)
                .isBookCheck(req.getIsBookCheck())
                .isDistribution(req.isDistribution())
                .roomNum(Math.max(1, req.getCheckInRoomList() != null ? req.getCheckInRoomList().size() : 0))
                .isForReferToStock(distributionPriceConfigInfo != null ? distributionPriceConfigInfo.getIsForReferToStock() : false)
                .build();

        // 分销相关的超时设置
        if (req.isDistribution() && !req.getIsFromCreateJob() &&
                !ConstantDatas.NOT_FIX_TIMEOUT_SUPPLIER.contains(SupplierTypeEnum.valueOf(mapping.getSupplierType()))) {
            request.setTimeOutOfSeconds(new BigDecimal("0.8"));
        }

        // 设置供应商会员信息
        if (supplierMember != null) {
            SupplierMemberInfoModel memberInfo = SupplierMemberInfoModel.builder()
                    .supplierMemberId(supplierMember.getSupplierMemberId())
                    .phone(supplierMember.getPhone())
                    .isAuto(supplierMember.getIsAuto())
                    .build();
            request.setSupplierMemberInfo(memberInfo);
        } else {
            request.setSupplierMemberInfo(new SupplierMemberInfoModel());
        }

        return request;
    }

    private boolean shouldQueryDistributionPrice(GetRoomListReqDto req, List<ResourceTypeNewEnum> resourceTypeList, QueryContext context) {
        return (!req.isDistribution() && req.getIsFromCreateJob()) ||
                (req.isDistribution() && resourceTypeList.contains(ResourceTypeNewEnum.DISTRIBUTION)) ||
                context.isTestMember();
    }

    private boolean shouldSkipMemberQuery(GetRoomListReqDto req, SupplierMember member, List<ResourceTypeNewEnum> resourceTypeList) {
        return req.isDistribution() &&
                StringUtils.hasText(member.getSupplierMemberId()) &&
                !resourceTypeList.contains(ResourceTypeNewEnum.CARD_POOL_MEMBER);
    }

    private boolean shouldQueryDefaultMemberPrice(GetRoomListReqDto req, List<ResourceTypeNewEnum> resourceTypeList, QueryContext context) {
        return (!req.isDistribution() && !context.isSearchPriceOptimize()) ||
                (req.isDistribution() && resourceTypeList.contains(ResourceTypeNewEnum.DEFAULT_MEMBER));
    }

    private boolean shouldSkipMeituanMemberQuery(GetRoomListReqDto req, SupplierMember member, List<ResourceTypeNewEnum> resourceTypeList) {
        return req.isDistribution() &&
                (StringUtils.hasText(member.getSupplierMemberId()) || StringUtils.hasText(member.getPhone())) &&
                !resourceTypeList.contains(ResourceTypeNewEnum.CARD_POOL_MEMBER) &&
                !resourceTypeList.contains(ResourceTypeNewEnum.PEOPLE_MEMBER);
    }

    private boolean shouldQueryTrustPrice(GetRoomListReqDto req, List<ResourceTypeNewEnum> resourceTypeList) {
        return !req.isDistribution() ||
                (req.isDistribution() && resourceTypeList.contains(ResourceTypeNewEnum.TRUST));
    }

    private boolean shouldQueryGroupDistributionPrice(SupplierHotelMappingModel mapping) {
        return mapping.getSupplierType() < SupplierTypeEnum.SUPER8.getValue();
    }

    private boolean shouldSkipMainQuery(GetRoomListReqDto req, SupplierTrustCoverPolicy trustPolicy, List<ResourceTypeNewEnum> resourceTypeList) {
        return req.isDistribution() &&
                trustPolicy.getSupplierTrustInfo() != null &&
                !resourceTypeList.contains(ResourceTypeNewEnum.TRUST);
    }

    // 需要实现的其他方法占位符
    private Callable<List<RoomTypeInfoDto>> createDistributionPriceTask(GetSupplierRoomListReqDto baseRequest,
                                                                        SupplierHotelMappingModel mapping,
                                                                        GetCustomerResDto customerInfo,
                                                                        HotelInfoDto hotelInfo,
                                                                        QueryContext context) {
        return () -> {
            try {
                GetSupplierRoomListReqDto distributionRequest = copyRequest(baseRequest);
                distributionRequest.setIsMemberPriceApi(false);
                distributionRequest.setSupplierMemberInfo(new SupplierMemberInfoModel());

                return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(distributionRequest, mapping, customerInfo, hotelInfo, context, false);
            } catch (Exception e) {
                log.error("查询分销价格失败，供应商: {}", mapping.getSupplierType(), e);
                return new ArrayList<>();
            }
        };
    }

    private Callable<List<RoomTypeInfoDto>> createDefaultMemberPriceTask(GetSupplierRoomListReqDto baseRequest,
                                                                         SupplierHotelMappingModel mapping,
                                                                         GetCustomerResDto customerInfo,
                                                                         HotelInfoDto hotelInfo,
                                                                         QueryContext context) {
        return () -> {
            try {
                GetSupplierRoomListReqDto memberRequest = copyRequest(baseRequest);
                memberRequest.setSupplierMemberInfo(new SupplierMemberInfoModel());
                memberRequest.setIsMemberPriceApi(true);

                return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(memberRequest, mapping, customerInfo, hotelInfo, context, false);
            } catch (Exception e) {
                log.error("查询默认会员价格失败，供应商: {}", mapping.getSupplierType(), e);
                return new ArrayList<>();
            }
        };
    }

    private Callable<List<RoomTypeInfoDto>> createMainQueryTask(GetSupplierRoomListReqDto baseRequest,
                                                                SupplierHotelMappingModel mapping,
                                                                GetCustomerResDto customerInfo,
                                                                HotelInfoDto hotelInfo,
                                                                QueryContext context) {
        return () -> {
            try {
                // 华住特殊处理
                if (mapping.getSupplierType() == SupplierTypeEnum.HUA_ZHU.getValue() &&
                        baseRequest.getSupplierTrustInfo() != null &&
                        baseRequest.getSupplierTrustInfo().getPriceDiscount() != null &&
                        baseRequest.getSupplierTrustInfo().getPriceDiscount().compareTo(new BigDecimal("0.85")) <= 0) {

                    return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(baseRequest, mapping, customerInfo, hotelInfo, context, true);
                } else {
                    return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(baseRequest, mapping, customerInfo, hotelInfo, context, false);
                }
            } catch (Exception e) {
                log.error("查询主要价格失败，供应商: {}", mapping.getSupplierType(), e);
                return new ArrayList<>();
            }
        };
    }

    private Callable<List<RoomTypeInfoDto>> createTrustPriceTask(GetSupplierRoomListReqDto baseRequest,
                                                                 SupplierTrustCoverPolicy trustPolicy,
                                                                 SupplierHotelMappingModel mapping,
                                                                 GetCustomerResDto customerInfo,
                                                                 HotelInfoDto hotelInfo,
                                                                 QueryContext context) {
        return () -> {
            try {
                GetSupplierRoomListReqDto trustRequest = copyRequest(baseRequest);
                trustRequest.setSupplierTrustInfo(trustPolicy.getOtherSupplierTrustInfo());

                if (mapping.getSupplierType() == SupplierTypeEnum.HUA_ZHU.getValue()) {
                    return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(trustRequest, mapping, customerInfo, hotelInfo, context, true);
                } else {
                    return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(trustRequest, mapping, customerInfo, hotelInfo, context, false);
                }
            } catch (Exception e) {
                log.error("查询托管价格失败，供应商: {}", mapping.getSupplierType(), e);
                return new ArrayList<>();
            }
        };
    }

    private List<Callable<List<RoomTypeInfoDto>>> createGroupDistributionTasks(GetSupplierRoomListReqDto baseRequest,
                                                                               SupplierHotelMappingModel mapping,
                                                                               GetCustomerResDto customerInfo,
                                                                               HotelInfoDto hotelInfo,
                                                                               QueryContext context,
                                                                               List<ResourceTypeNewEnum> resourceTypeList) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        if (!baseRequest.getIsDistribution() || resourceTypeList.contains(ResourceTypeNewEnum.DISTRIBUTION)) {

            List<String> distributionCards = new ArrayList<>();
            distributionCards.add(""); // 默认空卡

            if (mapping.getSupplierType() == SupplierTypeEnum.HUA_ZHU.getValue()) {
                distributionCards = ConstantDatas.HUAZHU_DISTRIBUTION_CARD;
            }

            for (String cardNo : distributionCards) {
                tasks.add(() -> {
                    try {
                        GetSupplierRoomListReqDto distributionRequest = copyRequest(baseRequest);
                        distributionRequest.setSupplierTrustInfo(null);

                        if (StringUtils.hasText(cardNo)) {
                            SupplierDistributionInfo distributionInfo = new SupplierDistributionInfo();
                            distributionInfo.setCardNo(cardNo);
                            distributionRequest.setSupplierDistributionInfo(distributionInfo);
                        }

                        return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(distributionRequest, mapping, customerInfo, hotelInfo, context, false);
                    } catch (Exception e) {
                        log.error("查询集团分销价格失败，供应商: {}, 卡号: {}", mapping.getSupplierType(), cardNo, e);
                        return new ArrayList<>();
                    }
                });
            }
        }

        return tasks;
    }

    private List<Callable<List<RoomTypeInfoDto>>> createPricingTasks(GetRoomListReqDto req,
                                                                     GetSupplierRoomListReqDto baseRequest,
                                                                     SupplierHotelMappingModel mapping,
                                                                     GetCustomerResDto customerInfo,
                                                                     HotelInfoDto hotelInfo,
                                                                     QueryContext context) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        // 集团定价，如果没有托管信息且没有套卡则需要套一张卡去查询走定价
        SupplierTrustCoverPolicy pricingPolicy = supplierTrustPolicyBuilder.buildPricingCoverPolicy(
                context.getPricingSupplierTrustInfos(), SupplierTypeEnum.valueOf(mapping.getSupplierType()), req.getIsFromCreateJob());

        if (!req.isDistribution() && pricingPolicy.getSupplierTrustInfo() != null) {
            tasks.add(() -> {
                try {
                    GetSupplierRoomListReqDto pricingRequest = copyRequest(baseRequest);
                    pricingRequest.setSupplierTrustInfo(pricingPolicy.getSupplierTrustInfo());

                    return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(pricingRequest,
                            mapping, customerInfo, hotelInfo, context, false);
                } catch (Exception e) {
                    log.error("查询定价失败，供应商: {}", mapping.getSupplierType(), e);
                    return new ArrayList<>();
                }
            });
        }

        // 华住特殊处理：非托管情况下查询分销价
        if (mapping.getSupplierType() == SupplierTypeEnum.HUA_ZHU.getValue()) {
            List<String> distributionCards = ConstantDatas.HUAZHU_DISTRIBUTION_CARD;
            for (String cardNo : distributionCards) {
                tasks.add(() -> {
                    try {
                        GetSupplierRoomListReqDto distributionRequest = copyRequest(baseRequest);
                        distributionRequest.setSupplierTrustInfo(null);

                        SupplierDistributionInfo distributionInfo = new SupplierDistributionInfo();
                        distributionInfo.setCardNo(cardNo);
                        distributionRequest.setSupplierDistributionInfo(distributionInfo);

                        return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(distributionRequest, mapping, customerInfo, hotelInfo, context, false);
                    } catch (Exception e) {
                        log.error("查询华住非托管分销价格失败，卡号: {}", cardNo, e);
                        return new ArrayList<>();
                    }
                });
            }
        }

        return tasks;
    }

    private List<Callable<List<RoomTypeInfoDto>>> createMultiMemberQueryTasks(GetRoomListReqDto req,
                                                                              GetSupplierRoomListReqDto baseRequest,
                                                                              SupplierHotelMappingModel mapping,
                                                                              GetCustomerResDto customerInfo,
                                                                              HotelInfoDto hotelInfo,
                                                                              QueryContext context,
                                                                              List<SupplierMember> allMembers,
                                                                              SupplierMember primaryMember,
                                                                              List<ResourceTypeNewEnum> resourceTypeList) {
        List<Callable<List<RoomTypeInfoDto>>> tasks = new ArrayList<>();

        if (CollUtil.isEmpty(allMembers)) {
            return tasks;
        }

        boolean shouldQueryMultiMember = !req.isDistribution() ||
                (req.isDistribution() &&
                        (resourceTypeList.contains(ResourceTypeNewEnum.PEOPLE_MEMBER) ||
                                resourceTypeList.contains(ResourceTypeNewEnum.CARD_POOL_MEMBER)));

        if (!shouldQueryMultiMember) {
            return tasks;
        }

        // 美团特殊逻辑：随机选择一个会员走无票查询
        int randomIndex = -1;
        if (mapping.getSupplierType() == SupplierTypeEnum.MEI_TUAN.getValue() &&
                allMembers.size() > 3 &&
                StringUtils.hasText(req.getPhoneNumberOfFromPool())) {
            randomIndex = new Random().nextInt(allMembers.size());
        }

        for (int i = 0; i < allMembers.size(); i++) {
            SupplierMember member = allMembers.get(i);
            if (!member.getPhone().equals(primaryMember.getPhone())) {
                final int index = i;
                final boolean isRandomNoInvoice = (randomIndex == i);

                tasks.add(() -> {
                    try {
                        // 创供应商订单套会员查价时的延迟处理
                        if (req.getIsFromCreateJob() && shouldAddDelay(SupplierTypeEnum.valueOf(mapping.getSupplierType()))) {
                            addRandomDelay(index);
                        }

                        GetSupplierRoomListReqDto memberRequest = copyRequest(baseRequest);
                        memberRequest.setIsMemberPriceApi(true);

                        SupplierMemberInfoModel memberInfo = new SupplierMemberInfoModel();
                        memberInfo.setSupplierMemberId(member.getSupplierMemberId());
                        memberInfo.setPhone(member.getPhone());
                        memberInfo.setIsAuto(member.getIsAuto());
                        memberRequest.setSupplierMemberInfo(memberInfo);

                        if (isRandomNoInvoice) {
                            memberRequest.setIsHaveInvoice(false);
                            log.info("底价pk新逻辑 - 美团会员手机号走无票查询({})", member.getPhone());
                        }

                        return roomTypePolicyBuilder.buildRoomTypeAndPolicyInfos(memberRequest, mapping, customerInfo, hotelInfo, context, false);
                    } catch (Exception e) {
                        log.error("查询多会员价格失败，供应商: {}, 会员: {}", mapping.getSupplierType(), member.getPhone(), e);
                        return new ArrayList<>();
                    }
                });
            }
        }

        return tasks;
    }

    /**
     * 判断是否需要添加延迟
     */
    private boolean shouldAddDelay(SupplierTypeEnum supplierType) {
        return supplierType == SupplierTypeEnum.MEI_TUAN ||
                supplierType == SupplierTypeEnum.CTRIP ||
                supplierType == SupplierTypeEnum.NEW_FEI_ZHU;
    }

    /**
     * 添加随机延迟，避免被封号
     */
    private void addRandomDelay(int index) {
        try {
            Random random = new Random();
            int thousands = random.nextInt(2);
            int hundreds = random.nextInt(1000);
            int sleepTime = (thousands * 1000 + hundreds) * (index + 1);
            Thread.sleep(sleepTime);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("延迟被中断", e);
        }
    }

    /**
     * 复制请求对象
     */
    private GetSupplierRoomListReqDto copyRequest(GetSupplierRoomListReqDto original) {
        try {
            return original.deepCopy();
        } catch (Exception e) {
            log.error("复制请求对象失败", e);
            return original;
        }
    }


    /**
     * 判断是否需要合并政策
     */
    private boolean isNeedToMergePolicy(RoomTypePolicyInfo policyInfo) {
        if (policyInfo.isRealHostedPrice()) {
            //真实托管政策，则不参与到政策合并逻辑中
            return false;
        }
        if (policyInfo.isShowLogo()) {
            return false;
        }
        return true;
    }

    /**
     * 分销根据开票类型投放
     *
     * @param policy     房型政策信息
     * @param invoiceMap 供应商类型 -> 发票类型字符串（逗号分隔）
     * @return 是否符合投放条件
     */
    private boolean filterPolicyByInvoiceConfig(RoomTypePolicyInfo policy, Map<Integer, String> invoiceMap) {
        Integer supplierTypeCode = policy.getSupplierType().hashCode();
        if (invoiceMap.containsKey(supplierTypeCode)) {
            // 如果投放配置了供应商, 则按照该供应商投放的发票类型进行输出
            String invoiceType = invoiceMap.get(supplierTypeCode);
            if (invoiceType == null || invoiceType.trim().isEmpty()) {
                return true;
            }
            List<String> invoiceTypeList = Arrays.stream(invoiceType.split(","))
                    .map(type -> {
                        switch (type) {
                            case "0":
                                return String.valueOf(InvoiceTitleEnum.NONE.hashCode());
                            case "1":
                                return String.valueOf(InvoiceTitleEnum.COMPANY.hashCode());
                            case "2":
                                return String.valueOf(InvoiceTitleEnum.COMPANY_INDI.hashCode());
                            default:
                                return type;
                        }
                    })
                    .collect(Collectors.toList());

            return invoiceTypeList.contains(String.valueOf(policy.getSupplierInvoiceType().hashCode()));
        } else {
            // 如果投放配置未配置该供应商, 则默认输出该供应商的政策
            return true;
        }
    }
}
