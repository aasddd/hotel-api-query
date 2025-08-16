package com.ceekee.hotel.query.feign;

import com.ceekee.hotel.query.dto.policyquery.*;
import com.ceekee.hotel.query.dto.priceconfig.DistributionPriceConfigResDto;
import com.ceekee.hotel.query.dto.room.*;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "external-api", url = "${api.external.url}")
public interface ExternalApiClient {

    /**
     * 保存房型增量信息
     * @param reqDto
     * @return
     */
    @PostMapping("SupplierHotelSync/saveIncrementDataList")
    ApiResponse<?> saveIncrementDataList(@RequestBody SupplierHotelRoomTypeIncrementReq reqDto);

    /**
     * 取房型
     * @param reqDto
     * @return
     */
    @PostMapping("hotel/roomInfos")
    ApiResponse<List<GetInternalRoomListResDto>> roomInfos(@RequestBody GetInternalRoomListReqDto reqDto);

    /**
     * 取房型
     * @param reqDto
     * @return
     */
    @PostMapping("distribution-management/price-control-config")
    ApiResponse<DistributionPriceConfigResDto> priceControlConfig(@RequestBody DistributionPriceConfigReqDto reqDto);

    /**
     * 查询未创建会员单的供应商会员
     * @param reqDto
     * @return
     */
    @PostMapping("supplier/no-order-supplier-member")
    ApiResponse<List<NoOrderSupplierMember>> getNoOrderSupplierMember(@RequestBody GetNoOrderSupplierMembersReqDto reqDto);


    /**
     * 获取底价和定价规则配置
     * @param reqDto
     * @return
     */
    @PostMapping("resource-management/pricingRuleList")
    ApiResponse<GerPriceConfigResDto> gerPriceConfig(GerPriceConfigReqDto reqDto);

    /**
     * 获取企业酒店跟踪记录数
     * @param reqDto
     * @return
     */
    @PostMapping("track/distribution-hotel-search-count")
    ApiResponse<Long> distributionHotelSearchCount(TrackSearchReqDto reqDto);

    @PostMapping("track/distributionHotelMetrics")
    ApiResponse<EnterpriseHotelMetricsResDto> distributionHotelMetrics(EnterpriseHotelMetricsReqDto reqDto);
}
