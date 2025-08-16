package com.ceekee.hotel.query.common;

import com.ceekee.hotel.query.dto.GetRoomListReqDto;
import com.ceekee.hotel.query.dto.policyquery.*;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.service.IExternalApiService;
import com.ceekee.hotel.query.service.ISupplierMemberService;
import com.ceekee.hotel.query.utils.LogUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SupplierMemberBuilder {

    @Autowired
    private PublicConfigHelper publicConfigHelper;

    @Autowired
    private ISupplierMemberService supplierMemberService;

    @Autowired
    private IExternalApiService externalApiService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 构建套手机号的会员
     */
    public List<SupplierMember> buildCoverSupplierMember(
            GetRoomListReqDto req,
            List<SupplierMember> supplierMemberInfos,
            GetSupplierMembersReqDto getSupplierMembersReq,
            GetEnterprisePriceConfigResDto priceConfig) {

        if (supplierMemberInfos == null || supplierMemberInfos.isEmpty()) {
            supplierMemberInfos = new ArrayList<>();
        }

        // 低价PK和运营下单的账号查价时取套卡会员,美团套会员的数量根据指定参数控制
        if (Boolean.TRUE.equals(req.getIsUseSupplierMemberPool()) || (req.getDecryptedMemberId() != null && "31686".equals(req.getDecryptedMemberId().toString()))) {

            getSupplierMembersReq.setSupplierRecordCounts(
                    publicConfigHelper.getSupplierMemberCountInfo(req.isDistribution())
            );

            // 构建无订单会员请求
            String noOrderMemberReq = toJson(builderNoOrderReq(getSupplierMembersReq));

            // 异步获取无订单会员信息
            CompletableFuture<List<SupplierMember>> noOrderSupplierMembers =
                    CompletableFuture.supplyAsync(() -> getNoOrderSupplierMemberInfo(noOrderMemberReq, req.getHotelId()));

            // 构建非自有会员请求
            List<SupplierRecordCount> notSelfMemberReq = builderNotSelfMemberReq(getSupplierMembersReq.getSupplierRecordCounts());
            getSupplierMembersReq.setSupplierRecordCounts(notSelfMemberReq);

            // 获取非自有会员信息
            List<SupplierMember> notSelfSupplierMemberInfos =
                    supplierMemberService.getNotSelfSupplierMembersInfosAsync(getSupplierMembersReq);

            // 等待异步任务完成并合并结果
            try {
                List<SupplierMember> noOrderResult = noOrderSupplierMembers.get();
                if (noOrderResult != null && !noOrderResult.isEmpty()) {
                    notSelfSupplierMemberInfos.addAll(noOrderResult);
                }
            } catch (Exception e) {
                // 处理异步任务异常
                log.error("Failed to complete the asynchronous task", e);
            }

            if (notSelfSupplierMemberInfos != null && !notSelfSupplierMemberInfos.isEmpty()) {
                // 将禁用的会员剔除掉
                if (priceConfig.getDisableCoverSupplierMemberConfigs() != null &&
                        !priceConfig.getDisableCoverSupplierMemberConfigs().isEmpty()) {
                    notSelfSupplierMemberInfos.removeIf(item ->
                            priceConfig.getDisableCoverSupplierMemberConfigs().contains(item.getSupplierType())
                    );
                }

                if (req.getPhoneNumberOfFromPool() != null && !req.getPhoneNumberOfFromPool().trim().isEmpty()) {
                    // 查请求参数中指定会员
                    notSelfSupplierMemberInfos.removeIf(i ->
                            i.getSupplierType().equals(req.getPhoneNumberOfFromPoolSupplierType())
                    );

                    GetSupplierMembersReqDto specifiedReq = new GetSupplierMembersReqDto();
                    specifiedReq.setPhoneNumber(req.getPhoneNumberOfFromPool());
                    specifiedReq.setSupplierTypes(Collections.singletonList(req.getPhoneNumberOfFromPoolSupplierType()));

                    List<SupplierMember> specifiedPhoneResult =
                            supplierMemberService.getNotSelfSupplierMembersInfosAsync(specifiedReq);

                    if (specifiedPhoneResult != null && !specifiedPhoneResult.isEmpty()) {
                        supplierMemberInfos.add(specifiedPhoneResult.get(0));
                    }
                }

                for (SupplierMember item : notSelfSupplierMemberInfos) {
                    item.setIsAuto(true);
                    supplierMemberInfos.add(item);
                }
            }
        }

        return supplierMemberInfos;
    }

    /**
     * 构建查未创建订单的会员请求实体
     */
    private GetNoOrderSupplierMembersReqDto builderNoOrderReq(GetSupplierMembersReqDto getSupplierMembersReq) {
        GetNoOrderSupplierMembersReqDto buildResult = new GetNoOrderSupplierMembersReqDto();

        List<SupplierRecordCount> noOrderMemberReq = new ArrayList<>();

        for (SupplierRecordCount item : getSupplierMembersReq.getSupplierRecordCounts()) {
            if (item.getSupplierType().equals(SupplierTypeEnum.CTRIP.getValue()) ||
                    item.getSupplierType().equals(SupplierTypeEnum.MEI_TUAN.getValue()) ||
                    item.getSupplierType().equals(SupplierTypeEnum.AZGO.getValue())) {

                // 只要低等级 (MemberLevel = 1)
                List<MemberLevelRecords> memberLevelOneList = item.getMemberLevelRecords().stream()
                        .filter(n -> n.getMemberLevel().equals(1))
                        .collect(Collectors.toList());

                if (!memberLevelOneList.isEmpty()) {
                    SupplierRecordCount supplierRecord =
                            new SupplierRecordCount();
                    supplierRecord.setSupplierType(item.getSupplierType());

                    List<MemberLevelRecords> memberLevelRecords = new ArrayList<>();
                    for (MemberLevelRecords n : memberLevelOneList) {
                        MemberLevelRecords memberLevelRecord =
                                new MemberLevelRecords();
                        memberLevelRecord.setMemberLevel(n.getMemberLevel());
                        memberLevelRecord.setRecordsCount(n.getRecordsCount());
                        memberLevelRecords.add(memberLevelRecord);
                    }
                    supplierRecord.setMemberLevelRecords(memberLevelRecords);
                    noOrderMemberReq.add(supplierRecord);
                }
            }
        }

        buildResult.setSupplierRecordCounts(noOrderMemberReq);
        return buildResult;
    }

    /**
     * 获取无订单会员
     */
    private List<SupplierMember> getNoOrderSupplierMemberInfo(String getSupplierMembersReq, Long hotelId) {
        try {
            GetNoOrderSupplierMembersReqDto noOrderMemberReq = fromJson(getSupplierMembersReq, GetNoOrderSupplierMembersReqDto.class);

            // 过滤指定的供应商类型
            List<SupplierRecordCount> filteredCounts =
                    noOrderMemberReq.getSupplierRecordCounts().stream()
                            .filter(n -> n.getSupplierType().equals(SupplierTypeEnum.MEI_TUAN.getValue()) ||
                                    n.getSupplierType().equals(SupplierTypeEnum.CTRIP.getValue()) ||
                                    n.getSupplierType().equals(SupplierTypeEnum.AZGO.getValue()))
                            .collect(Collectors.toList());

            noOrderMemberReq.setSupplierRecordCounts(filteredCounts);
            noOrderMemberReq.setHotelId(hotelId);

            List<NoOrderSupplierMember> noOrderSupplierMemberTask =
                    externalApiService.getNoOrderSupplierMember(noOrderMemberReq);

            if (noOrderSupplierMemberTask == null || noOrderSupplierMemberTask.isEmpty()) {
                return new ArrayList<>();
            }
            return noOrderSupplierMemberTask.stream()
                    .map(this::convertToSupplierMember)
                    .collect(Collectors.toList());

        } catch (Exception ex) {
            // 记录错误日志
            Map<String, Object> logData = new HashMap<>();
            logData.put("ex", ex.getMessage());
            logData.put("getSupplierMembersReq", getSupplierMembersReq);
            logData.put("hotelId", hotelId);

            LogUtils.errorBusiness(log, logData, ex, "GetNoOrderSupplierMemberInfo", "GetNoOrderSupplierMemberInfo");

            return new ArrayList<>();
        }
    }

    /**
     * 构建非自有会员请求 (这个方法需要你提供实现)
     */
    private List<SupplierRecordCount> builderNotSelfMemberReq(List<SupplierRecordCount> supplierRecordCounts) {
        // 这里需要根据你的业务逻辑实现
        // 原C#代码中没有显示这个方法的实现
        return supplierRecordCounts;
    }

    // JSON工具方法
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }

    private <T> T fromJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }

    private <T> T fromJson(String json, com.fasterxml.jackson.core.type.TypeReference<T> typeRef) {
        try {
            return objectMapper.readValue(json, typeRef);
        } catch (Exception e) {
            throw new RuntimeException("JSON反序列化失败", e);
        }
    }

    /**
     * 将NoOrderSupplierMember转换为SupplierMember
     * 使用直接字段赋值，避免JSON转换的性能开销
     */
    private SupplierMember convertToSupplierMember(NoOrderSupplierMember noOrderMember) {
        SupplierMember supplierMember = new SupplierMember();

        // 直接字段映射转换
        supplierMember.setSupplierType(noOrderMember.getSupplierType());
        supplierMember.setSupplierMemberId(noOrderMember.getSupplierMemberId());
        supplierMember.setIsAuto(noOrderMember.getIsAuto() != null ? noOrderMember.getIsAuto() : false);
        supplierMember.setPhone(noOrderMember.getPhone());
        supplierMember.setPhoneProvider(noOrderMember.getPhoneProvider() != null ? noOrderMember.getPhoneProvider() : 0);
        supplierMember.setIsBlocked(noOrderMember.getIsBlocked() != null ? noOrderMember.getIsBlocked() : false);
        supplierMember.setOnlyPolicy(noOrderMember.getOnlyPolicy() != null ? noOrderMember.getOnlyPolicy() : false);
        supplierMember.setDistributionPush(noOrderMember.getDistributionPush() != null ? noOrderMember.getDistributionPush() : false);

        return supplierMember;
    }
}