package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.GetCustomerResDto;
import com.ceekee.hotel.query.dto.GetRoomListReqDto;
import com.ceekee.hotel.query.dto.policyquery.GetSupplierMembersReqDto;
import com.ceekee.hotel.query.dto.policyquery.GetSupplierMembersResDto;
import com.ceekee.hotel.query.dto.policyquery.SearchCompanyMemberResDto;
import com.ceekee.hotel.query.dto.policyquery.SupplierMember;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface ISupplierMemberService {
    List<SupplierMember> getNotSelfSupplierMembersInfosAsync(GetSupplierMembersReqDto getSupplierMembersReq);

    GetSupplierMembersResDto getSupplierMemberList(GetSupplierMembersReqDto reqDto) throws JsonProcessingException;

    List<SupplierMember> getSupplierMembersInfosAsync(GetSupplierMembersReqDto reqDto, GetCustomerResDto customerInfo) throws JsonProcessingException;

    SupplierMember registSupplierMemberInfoAsync(GetSupplierMembersReqDto reqDto, SupplierTypeEnum supplierType);

    List<SearchCompanyMemberResDto> getHotelSupplierTrustInfo(GetRoomListReqDto req) throws JsonProcessingException;
}
