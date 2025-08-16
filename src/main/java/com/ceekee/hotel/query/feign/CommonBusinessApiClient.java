package com.ceekee.hotel.query.feign;


import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.enterprise.EnterpriseGlobalConfigModel;
import com.ceekee.hotel.query.dto.enterprise.GetEnterpriseConfigListByConfigTypeReqDto;
import com.ceekee.hotel.query.dto.enterprise.GetEnterpriseConfigListByConfigTypeResDto;
import com.ceekee.hotel.query.dto.enterprise.SearchEnterpriseGlobalConfigReqDto;
import com.ceekee.hotel.query.dto.policyquery.GetSupplierMembersReqDto;
import com.ceekee.hotel.query.dto.policyquery.GetSupplierMembersResDto;
import com.ceekee.hotel.query.dto.policyquery.SearchCompanyMemberResDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigReqDto;
import com.ceekee.hotel.query.dto.priceconfig.GetEnterprisePriceConfigResDto;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * CommonBusinessAPI的Feign客户端
 * 用于替代C#中的FastClient调用
 */
@FeignClient(name = "common-business-api", url = "${api.common.url}")
public interface CommonBusinessApiClient {

    /**
     * 获取客户信息
     * 对应C#中的GetCustomerById接口
     *
     * @param reqDto 请求参数
     * @return 客户信息响应
     */
    @PostMapping("/customer/GetCustomerById")
    ApiResponse<GetCustomerResDto> getCustomerById(@RequestBody GetCustomerReqDto reqDto);

    /**
     * 获取企业全局配置信息
     * 对应C#中的GetAllGlobalConfigsAsync接口
     *
     * @param reqDto 请求参数
     * @return 企业全局配置列表响应
     */
    @PostMapping("/enterprise/config/GetAllGlobalConfigsAsync")
    ApiResponse<List<EnterpriseGlobalConfigModel>> getAllGlobalConfigsAsync(@RequestBody SearchEnterpriseGlobalConfigReqDto reqDto);

    /**
     * 根据产品类型获取企业价格配置
     * 对应C#中的GetEnterprisePriceConfig接口
     *
     * @param reqDto 请求参数
     * @return 企业价格配置响应
     */
    @PostMapping("/enterprise/config/GetEnterprisePriceConfig")
    ApiResponse<GetEnterprisePriceConfigResDto> getEnterprisePriceConfig(@RequestBody GetEnterprisePriceConfigReqDto reqDto);

    /**
     * 是否上班时间
     * @param reqDto
     * @return
     */
    @PostMapping("/legalholiday/IsWorkTime")
    ApiResponse<LegalHolidayResDto> isWorkTime(@RequestBody LegalHolidayReqDto reqDto);


    /**
     * 获取供应商套手机号的会员Id
     * @param reqDto
     * @return
     */
    @PostMapping("customer/GetNotSelfSupplierMemberList")
    ApiResponse<GetSupplierMembersResDto> GetNotSelfSupplierMemberList(@RequestBody GetSupplierMembersReqDto reqDto);


    /**
     * 获取供应商的会员Id
     * @param reqDto
     * @return
     */
    @PostMapping("customer/GetSupplierMemberList")
    ApiResponse<GetSupplierMembersResDto> getSupplierMemberList(GetSupplierMembersReqDto reqDto);

    /**
     * 获取供应商的会员Id
     * @param reqDto
     * @return
     */
    @PostMapping("hz/Member/GetHotelSupplierTrustInfo")
    ApiResponse<List<SearchCompanyMemberResDto>> getHotelSupplierTrustInfo(BaseRequestDto reqDto);

    /**
     * 新增供应商的会员Id
     * @param reqDto
     * @return
     */
    @PostMapping("customer/AddSupplierMember")
    ApiResponse<Boolean> addSupplierMember(AddSupplierMemberReqDto reqDto);

    /**
     * 新增注册供应商会员失败信息
     * @param failureReq
     */
    @PostMapping("customer/AddRegistFailureCustomer")
    ApiResponse<EditRegistFailureCustomerResDto> addRegistFailureCustomer(EditRegistFailureCustomerReqDto failureReq);


    /**
     * 更新注册供应商会员失败信息
     * @param failureReq
     */
    @PostMapping("customer/UpdateRegistFailureCustomer")
    void updateRegistFailureCustomer(EditRegistFailureCustomerReqDto failureReq);

    /**
     * 根据产品类型获取企业价格配置
     * @param req
     * @return
     */
    @PostMapping("enterprise/config/GetEnterpriseConfigListByConfigType")
    ApiResponse<GetEnterpriseConfigListByConfigTypeResDto> getEnterpriseConfigListByConfigType(GetEnterpriseConfigListByConfigTypeReqDto req);
}