package com.ceekee.hotel.query.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.common.AESEncryptUtil;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.policyquery.GetSupplierMembersReqDto;
import com.ceekee.hotel.query.dto.policyquery.GetSupplierMembersResDto;
import com.ceekee.hotel.query.dto.policyquery.SearchCompanyMemberResDto;
import com.ceekee.hotel.query.dto.policyquery.SupplierMember;
import com.ceekee.hotel.query.dto.register.*;
import com.ceekee.hotel.query.enums.PlatEnum;
import com.ceekee.hotel.query.enums.RefEnum;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.feign.CommonBusinessApiClient;
import com.ceekee.hotel.query.feign.SupplierDirectApiClient;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import com.ceekee.hotel.query.service.ISupplierMemberService;
import com.ceekee.hotel.query.service.ISupplierPriceQueryService;
import com.ceekee.hotel.query.utils.LogUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierMemberServiceImpl implements ISupplierMemberService {

    private final CommonBusinessApiClient commonBusinessApiClient;
    private final ICacheService cacheService;
    private final ObjectMapper objectMapper;
    private final ISupplierPriceQueryService supplierPriceQueryService;
    private final SupplierDirectApiClient supplierDirectApiClient;

    @Override
    public List<SupplierMember> getNotSelfSupplierMembersInfosAsync(GetSupplierMembersReqDto getSupplierMembersReq) {
        ApiResponse<GetSupplierMembersResDto> response = commonBusinessApiClient.GetNotSelfSupplierMemberList(getSupplierMembersReq);
        if(response == null || response.getData()==null){
            return null;
        }
        GetSupplierMembersResDto resDto = response.getData();
        return resDto.getList();
    }

    @Override
    public GetSupplierMembersResDto getSupplierMemberList(GetSupplierMembersReqDto reqDto) throws JsonProcessingException {
        String key = "customer:GetSupplierMemberList:" + reqDto.getMemberId();
        String cache = cacheService.get(key);
        if(StrUtil.isBlank(cache)) {
            ApiResponse<GetSupplierMembersResDto> result = commonBusinessApiClient.getSupplierMemberList(reqDto);
            if (result == null) {
                return null;
            }
            cacheService.set(key, objectMapper.writeValueAsString(result.getData()),5, TimeUnit.MINUTES);
            return result.getData();
        }else {
            return objectMapper.readValue(cache, GetSupplierMembersResDto.class);
        }
    }


    /**
     * 供应商会员查询，如果没有会自动注册
     *
     * @param reqDto 请求参数
     * @param customerInfo 客户信息
     * @return 供应商会员列表
     */
    @Override
    public List<SupplierMember> getSupplierMembersInfosAsync(GetSupplierMembersReqDto reqDto, GetCustomerResDto customerInfo) throws JsonProcessingException {
        List<SupplierMember> supplierMembers = new ArrayList<>();

        // 兼容神州浩天不传手机号的情况下，会根据会员ID查到绑定信息的问题
        if (this.isSameWithHaoTianMode(RefEnum.valueOf(reqDto.getRefId()))
                && StrUtil.isBlank(reqDto.getPhoneNumber())) {
            return supplierMembers;
        }

        // 获取供应商会员列表
        GetSupplierMembersResDto supplierMemberRsp = this.getSupplierMemberList(reqDto);
        if (supplierMemberRsp != null) {
            supplierMembers = supplierMemberRsp.getList() != null ? supplierMemberRsp.getList() : new ArrayList<>();
        }

        // 检查是否缺少必要供应商的绑定
        boolean hasCtrip = supplierMembers.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.CTRIP.getValue());
        boolean hasMeiTuan = supplierMembers.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.MEI_TUAN.getValue());
        boolean hasTongChengDirect = supplierMembers.stream().anyMatch(x -> x.getSupplierType() == SupplierTypeEnum.TONG_CHENG_DIRECT.getValue());

        if (!hasCtrip || !hasMeiTuan || !hasTongChengDirect) {
            // 没有手机号，不自动绑定
            if (StrUtil.isBlank(customerInfo.getCKCCPhone()) && StrUtil.isBlank(reqDto.getPhoneNumber())) {
                return supplierMembers;
            }

            if (StrUtil.isBlank(reqDto.getPhoneNumber())) {
                reqDto.setPhoneNumber(customerInfo.getCKCCPhone() != null ? customerInfo.getCKCCPhone() : "");
            }

            // 验证手机号格式
            if (!Pattern.matches("^1[3456789]\\d{9}$", reqDto.getPhoneNumber())) {
                return supplierMembers;
            }

            // 携程没有绑定过，要自动绑定
            if (!hasCtrip
                    && (reqDto.getSupplierTypes() == null || reqDto.getSupplierTypes().contains(SupplierTypeEnum.CTRIP.getValue()))) {
                SupplierMember result = registSupplierMemberInfoAsync(reqDto, SupplierTypeEnum.CTRIP);
                if (result != null && StrUtil.isNotBlank(result.getSupplierMemberId())) {
                    supplierMembers.add(result);
                }
            }

            // 美团没有绑定过，要自动绑定
            if (!hasMeiTuan
                    && (reqDto.getSupplierTypes() == null || reqDto.getSupplierTypes().contains(SupplierTypeEnum.MEI_TUAN.getValue()))) {
                SupplierMember result = registSupplierMemberInfoAsync(reqDto, SupplierTypeEnum.MEI_TUAN);
                if (result != null && StrUtil.isNotBlank(result.getPhone())) {
                    supplierMembers.add(result);
                }
            }

            // 同程没有绑定过，要自动绑定
            if (!hasTongChengDirect
                    && (reqDto.getSupplierTypes() == null || reqDto.getSupplierTypes().contains(SupplierTypeEnum.TONG_CHENG_DIRECT.getValue()))) {
                SupplierMember result = registSupplierMemberInfoAsync(reqDto, SupplierTypeEnum.TONG_CHENG_DIRECT);
                if (result != null && StrUtil.isNotBlank(result.getPhone())) {
                    supplierMembers.add(result);
                }
            }
        }

        // 移除被禁用的供应商会员
        supplierMembers.removeIf(item -> item.getIsBlocked() != null && item.getIsBlocked());

        // 去重处理，按供应商类型分组，每组只保留第一个
        if (!CollUtil.isEmpty(supplierMembers)) {
            Map<SupplierTypeEnum, SupplierMember> uniqueMembers = new LinkedHashMap<>();
            for (SupplierMember member : supplierMembers) {
                if (!uniqueMembers.containsKey(SupplierTypeEnum.valueOf(member.getSupplierType()))) {
                    uniqueMembers.put(SupplierTypeEnum.valueOf(member.getSupplierType()), member);
                }
            }
            return new ArrayList<>(uniqueMembers.values());
        }

        return supplierMembers;
    }

    /**
     * 注册供应商会员信息
     *
     * @param reqDto 请求参数
     * @param supplierType 供应商类型
     * @return 供应商会员信息
     */
    @Override
    public SupplierMember registSupplierMemberInfoAsync(GetSupplierMembersReqDto reqDto, SupplierTypeEnum supplierType) {
        if (reqDto == null || StrUtil.isBlank(reqDto.getPhoneNumber())) {
            return null;
        }

        try {
            // 注册供应商会员
            RegisterReqDto registerReq = new RegisterReqDto();
            registerReq.setMemberId(reqDto.getMemberId());
            registerReq.setPhone(reqDto.getPhoneNumber());
            registerReq.setSupplierType(supplierType.getValue());
            RegisterResDto registerRes = supplierMemberRegister(registerReq);

            if (registerRes != null && registerRes.isSuccess()) {
                // 保存供应商会员信息
                AddSupplierMemberReqDto addSupplierMemberReq = new AddSupplierMemberReqDto();
                addSupplierMemberReq.setMemberId(reqDto.getMemberId());
                addSupplierMemberReq.setPhone(reqDto.getPhoneNumber());
                addSupplierMemberReq.setSupplierType(supplierType);

                // 分销商查价注册的会员，标识为用户自己绑定
                boolean isDistribution = reqDto.getPlatId() != null && reqDto.getPlatId() == PlatEnum.DISTRIBUTION.getValue();
                boolean isHaoTianMode = this.isSameWithHaoTianMode(RefEnum.valueOf(reqDto.getRefId()));
                addSupplierMemberReq.setIsAuto(!(isDistribution || isHaoTianMode));

                addSupplierMemberReq.setPlatEnum(reqDto.getPlatId());
                addSupplierMemberReq.setSupplierMemberId(registerRes.getSupplierMemberId());
                addSupplierMemberReq.setIsNew(registerRes.isNew());

                commonBusinessApiClient.addSupplierMember(addSupplierMemberReq);

                // 构造返回结果
                SupplierMember result = new SupplierMember();
                result.setSupplierType(supplierType.getValue());
                result.setSupplierMemberId(registerRes.getSupplierMemberId());
                result.setIsAuto(addSupplierMemberReq.getIsAuto());
                result.setPhone(reqDto.getPhoneNumber());

                return result;
            }
        } catch (Exception e) {
            // 记录日志
            log.error("注册供应商会员信息异常, memberId: {}, supplierType: {}", reqDto.getMemberId(), supplierType, e);
        }

        return null;
    }

    /**
     * 供应商会员注册
     */
    public RegisterResDto supplierMemberRegister(RegisterReqDto reqDto) {
        RegisterResDto resDto = new RegisterResDto();
        SupplierTypeEnum supplierTypeEnum = SupplierTypeEnum.valueOf(reqDto.getSupplierType());
        switch (supplierTypeEnum) {
            case CTRIP:
                handleCtripRegistration(reqDto, resDto);
                break;

            case MEI_TUAN:
                // 美团没有提供会员注册接口
                resDto.setSuccess(true);
                resDto.setSupplierMemberId("");
                break;

            case TONG_CHENG_DIRECT:
                handleTongChengRegistration(reqDto, resDto);
                break;

            default:
                break;
        }

        return resDto;
    }

    private void handleCtripRegistration(RegisterReqDto reqDto, RegisterResDto resDto) {
        UserQueryRegisterResponse resApi = supplierPriceQueryService.userQueryRegister(reqDto.getPhone(), reqDto.getClientIp());
        if (resApi == null) {
            LogUtils.infoBusiness(log,resDto, reqDto.getPhone(), "注册携程会员手机号返回失败");
            return;
        }

        EditRegistFailureCustomerReqDto failureReq = buildFailureReq(reqDto);

        try {
            if (resApi.getErrors() != null) {
                List<String> codes = resApi.getErrors().stream()
                        .map(ErrorsModel::getCode)
                        .collect(Collectors.toList());

                if (codes.contains("610002")) {
                    setFailure(resDto, failureReq, "当前账号行为异常，已被限制注册");
                }
                if (codes.contains("201")) {
                    setFailure(resDto, failureReq, "登录名格式不正确");
                }
            }

            resDto.setSupplierMemberId(resApi.getResultInfo() != null ? resApi.getResultInfo().getUid() : "");
            if (resDto.getSupplierMemberId() != null && !resDto.getSupplierMemberId().isEmpty()) {
                commonBusinessApiClient.updateRegistFailureCustomer(failureReq);
                resDto.setSuccess(true);
                resDto.setNew(resApi.getErrors() == null ||
                        resApi.getErrors().stream().noneMatch(x -> "303".equals(x.getCode())));
            }
        } catch (Exception ex) {
            LogUtils.errorBusiness(log, resDto, ex, reqDto.getPhone(), "注册携程会员手机号返回异常");
        }
    }

    private void handleTongChengRegistration(RegisterReqDto reqDto, RegisterResDto resDto) {
        RegisterInfoReq reqDtoReq = new RegisterInfoReq();
        reqDtoReq.setPhoneNumber(reqDto.getPhone());
        reqDtoReq.setSupplierType(SupplierTypeEnum.TONG_CHENG.getValue());
        ApiResponse<RegisterResDto> response = supplierDirectApiClient.userRegister(reqDtoReq);
        if (response == null || response.getData() == null) {
            LogUtils.infoBusiness(log,resDto, reqDto.getPhone(), "注册同程会员手机号返回失败");
            return;
        }
        RegisterResDto res = response.getData();
        EditRegistFailureCustomerReqDto failureReq = buildFailureReq(reqDto);

        try {
            if (res.getError() != null) {
                if (res.getError().contains("H013001")) {
                    setFailure(resDto, failureReq, "访问频次已达上线");
                }
                if (res.getError().contains("H013003")) {
                    setFailure(resDto, failureReq, "会员注册失败");
                }
            }

            resDto.setSupplierMemberId(res.getSupplierMemberId());
            if (resDto.getSupplierMemberId() != null && !resDto.getSupplierMemberId().isEmpty()) {
                commonBusinessApiClient.updateRegistFailureCustomer(failureReq);
                resDto.setSuccess(true);
                resDto.setNew(true);
            }
        } catch (Exception ex) {
            LogUtils.errorBusiness(log, resDto, ex, reqDto.getPhone(), "注册同程会员手机号返回异常");
        }
    }


    private boolean isSameWithHaoTianMode(RefEnum refId){
       return new HashSet<>(Arrays.asList(
                RefEnum.szht,
                RefEnum.FudanTianYi,
                RefEnum.FudanTianYiDistribution,
                RefEnum.IntelligentTravelFromDingtalk,
                RefEnum.QuLangDistribution,
                RefEnum.ShengYiPlatform,
                RefEnum.JinYunShouChuang
        )).contains(refId);
    }


    @Override
    public List<SearchCompanyMemberResDto> getHotelSupplierTrustInfo(GetRoomListReqDto req) throws JsonProcessingException {
        String cacheKey = "HotelApi:GetHotelSupplierTrustInfo:" + req.getDecryptedMemberId() + ":V1";
        String cacheValue = cacheService.get(cacheKey);
        if(cacheValue.isBlank()){
            BaseRequestDto baseRequestDto =  new BaseRequestDto();
            baseRequestDto.setMemberId(req.getMemberId());
            ApiResponse<List<SearchCompanyMemberResDto>> response = commonBusinessApiClient.getHotelSupplierTrustInfo(baseRequestDto);
            if(response == null || response.getData() == null){
                return null;
            }
            cacheService.set(cacheKey,objectMapper.writeValueAsString(response.getData()),3, TimeUnit.MINUTES);
            return response.getData();
        }else {
            return objectMapper.readValue(cacheValue, new TypeReference<>() {
            });
        }
    }

    private EditRegistFailureCustomerReqDto buildFailureReq(RegisterReqDto reqDto) {
        EditRegistFailureCustomerReqDto registFailureCustomerReqDto =
         EditRegistFailureCustomerReqDto.builder()
                .phone(reqDto.getPhone())
                .supplierType(reqDto.getSupplierType()).build();
        registFailureCustomerReqDto.setMemberId(AESEncryptUtil.AESEncrypt(reqDto.getCKCCId().toString()));
        registFailureCustomerReqDto.setClientIp(reqDto.getClientIp());
        return registFailureCustomerReqDto;
    }

    private void setFailure(RegisterResDto resDto, EditRegistFailureCustomerReqDto failureReq, String reason) {
        failureReq.setReason(reason);
        commonBusinessApiClient.addRegistFailureCustomer(failureReq);
        resDto.setError(reason);
    }
}
