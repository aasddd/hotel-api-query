package com.ceekee.hotel.query.service.impl;


import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.enums.ImageTypeEnum;
import com.ceekee.hotel.query.service.IESHotelService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * ES酒店信息服务实现类
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ESHotelService implements IESHotelService {

    // 注入酒店搜索ES客户端服务
    // private IHotelSearchEsClientService hotelSearchEsClient;

    private String getEsHotelInfoKey(long hotelId) {
        return "HotelAPI:BaseInfo:GetEsHotelInfo:" + hotelId;
    }

    private final RestHighLevelClient elasticsearchClient;
    private final ObjectMapper objectMapper;
    private final ICacheService cacheService;

    @Value("${elasticsearch.hotel.index:hotelsearch}")
    private String hotelSearchIndex;

    /**
     * 获取ES酒店记录转换成可使用数据类型
     *
     * @param hotelId 酒店ID
     * @return HotelInfoEsDto
     */
    @Override
    public HotelInfoEsDto getEsHotelInfo(Long hotelId) throws JsonProcessingException {
        String cache = cacheService.get(this.getEsHotelInfoKey(hotelId));
        if (cache != null) {
            return objectMapper.readValue(cache, HotelInfoEsDto.class);
        }else {
            HotelInfoEsDto dto = getEsHotelInfoFromEs(hotelId);
            cacheService.set(this.getEsHotelInfoKey(hotelId), objectMapper.writeValueAsString(dto),5, TimeUnit.MINUTES);
            return dto;
        }
    }
    public HotelInfoEsDto getEsHotelInfoFromEs(Long hotelId) {
        try {
            GetEsHotelSearch esInfo = getEsHotelInfoFromSearch(hotelId);
            if (esInfo == null) {
                return null;
            }

            // 处理年份数据
            LocalDateTime openYear = esInfo.getOpenYear();
            if (openYear != null && openYear.getYear() < 1900) {
                openYear = LocalDateTime.of(1900, 1, 1, 0, 0);
            }

            LocalDateTime renovationYear = esInfo.getRenovationYear();
            if (renovationYear != null && renovationYear.getYear() < 1900) {
                renovationYear = LocalDateTime.of(1900, 1, 1, 0, 0);
            }

            // 构建DTO对象
            HotelInfoEsDto dto = HotelInfoEsDto.builder()
                    .hotelId(esInfo.getHotelId())
                    .hotelName(esInfo.getHotelName() != null ? esInfo.getHotelName() : "")
                    .hotelNameEn(esInfo.getHotelNameEn() != null ? esInfo.getHotelNameEn() : "")
                    .hotelGrade(esInfo.getHotelGrade() != null ? esInfo.getHotelGrade() : "")
                    .address(esInfo.getAddress() != null ? esInfo.getAddress() : "")
                    .adjacentIntersection("")
                    .areaCode(parseToInt(esInfo.getAreaCode()))
                    .areaName(esInfo.getAreaSearch())
                    .bookable(true)
                    .brandCode(parseToInt(esInfo.getBrandCode()))
                    .brandName(esInfo.getBrandName() != null ? esInfo.getBrandName() : "")
                    .businessDistrictCode(esInfo.getBusinessDistrictCode() != null ? esInfo.getBusinessDistrictCode() : "")
                    .businessDistrictName(esInfo.getBusinessDistrictSearch() != null ? esInfo.getBusinessDistrictSearch() : "")
                    .city(CitysModel.builder()
                            .id(esInfo.getCityCode() != null ? esInfo.getCityCode() : 0)
                            .name(esInfo.getCityName() != null ? esInfo.getCityName() : "")
                            .build())
                    .descriptions(new ArrayList<>())
                    .facilities(esInfo.getFacilities() != null ? esInfo.getFacilities() : "")
                    .fax("")
                    .geo(GeoModel.builder()
                            .lat(parseToDouble(esInfo.getCoordinatesBaidu() != null ? esInfo.getCoordinatesBaidu().getLat() : null))
                            .lon(parseToDouble(esInfo.getCoordinatesBaidu() != null ? esInfo.getCoordinatesBaidu().getLon() : null))
                            .build())
                    .aMapGeo(GeoModel.builder()
                            .lat(parseToDouble(esInfo.getCoordinatesGaoDe() != null ? esInfo.getCoordinatesGaoDe().getLat() : null))
                            .lon(parseToDouble(esInfo.getCoordinatesGaoDe() != null ? esInfo.getCoordinatesGaoDe().getLon() : null))
                            .build())
                    .guestOverallRating(esInfo.getGuestOverallRating() != null ? esInfo.getGuestOverallRating() : 0.0)
                    .importantNotices("")
                    .logo(esInfo.getLogo() != null ? esInfo.getLogo() : "")
                    .openYear(openYear)
                    .policies(esInfo.getFeatures() != null ? esInfo.getFeatures() : "")
                    .postalCode("")
                    .recommendLevel(esInfo.getRecommendLevel() != null ? esInfo.getRecommendLevel() : 3)
                    .renovationYear(renovationYear)
                    .roomQuantity(10)
                    .starRating(esInfo.getStarRating() != null ? esInfo.getStarRating().intValue() : 1)
                    .telephone(esInfo.getTelephone())
                    .themes(esInfo.getThemes() != null ? esInfo.getThemes() : "")
                    .userRating(esInfo.getUserRating() != null ? esInfo.getUserRating() : 0.0)
                    .groupName(esInfo.getGroupName() != null ? esInfo.getGroupName() : "")
                    .goodReviewRate(esInfo.getGoodReviewRate() != null ? esInfo.getGoodReviewRate() : 0.0)
                    .reviewCount(esInfo.getReviewCount() != null ? esInfo.getReviewCount() : 0)
                    .isInternational(esInfo.getIsInternational())
                    .advantage_rate(esInfo.getAdvantage_Rate())
                    .bizManagementOperation(esInfo.getBizManagementOperation())
                    .hotelPicture(new ArrayList<>())
                    .hotelFacility(new ArrayList<>())
                    .supplierModelList(new ArrayList<>())
                    .build();

            // 转换设施信息
            convertEsHotelFacility(esInfo, dto);
            // 转换图片信息
            convertEsHotelPicture(esInfo, dto);
            // 转换供应商映射信息
            if (esInfo.getHotelMapping() != null && !esInfo.getHotelMapping().isEmpty()) {
                convertEsHotelMapping(esInfo, dto);
            }

            return dto;
        } catch (Exception e) {
            log.error("获取ES酒店信息失败, hotelId: {}", hotelId, e);
            return null;
        }
    }
    /**
     * 根据酒店ID和销售日期获取酒店搜索信息
     *
     * @param hotelId 酒店ID
     * @param saleDate 销售日期
     * @return GetEsHotelSearch
     */
    @Override
    public GetEsHotelSearch getHotelSearch(Long hotelId, LocalDateTime saleDate) {
        return getHotelByHotelId(hotelId, saleDate.toLocalDate());
    }

    /**
     * 从ES获取酒店信息
     *
     * @param hotelId 酒店ID
     * @return GetEsHotelSearch
     */
    private GetEsHotelSearch getEsHotelInfoFromSearch(Long hotelId) {
        // 这里可以根据实际需要调用带日期的方法或者不带日期的方法
        // 如果不需要按日期查询，可以修改查询条件
        return getHotelByHotelId(hotelId, LocalDate.now());
    }

    /**
     * 根据酒店ID和销售日期从ES查询酒店信息
     *
     * @param hotelId 酒店ID
     * @param saleDate 销售日期
     * @return GetEsHotelSearch
     */
    private GetEsHotelSearch getHotelByHotelId(Long hotelId, LocalDate saleDate) {
        try {
            SearchRequest searchRequest = new SearchRequest(hotelSearchIndex);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();

            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            boolQuery.must(QueryBuilders.termQuery("hotelId", hotelId));
            boolQuery.must(QueryBuilders.termQuery("saleDate", saleDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))));

            searchSourceBuilder.query(boolQuery);
            searchSourceBuilder.from(0);
            searchSourceBuilder.size(10);

            searchRequest.source(searchSourceBuilder);

            SearchResponse searchResponse = elasticsearchClient.search(searchRequest, RequestOptions.DEFAULT);

            if (Objects.requireNonNull(searchResponse.getHits().getTotalHits()).value > 0) {
                SearchHit hit = searchResponse.getHits().getHits()[0];
                return objectMapper.readValue(hit.getSourceAsString(), GetEsHotelSearch.class);
            }

            return null;
        } catch (Exception e) {
            log.error("ES查询酒店信息失败, hotelId: {}, saleDate: {}", hotelId, saleDate, e);
            return null;
        }
    }

    /**
     * 转换ES酒店图片信息
     */
    private static void convertEsHotelPicture(GetEsHotelSearch esInfo, HotelInfoEsDto dto) {
        if (esInfo.getLogo() != null && !esInfo.getLogo().isEmpty()) {
            dto.getHotelPicture().add(HotelPictureEsDto.builder()
                    .hotelId(esInfo.getHotelId())
                    .caption("")
                    .type(ImageTypeEnum.LOGO.getCode())
                    .url(esInfo.getLogo())
                    .build());
        }
    }

    /**
     * 转换ES酒店设施信息
     */
    private static void convertEsHotelFacility(GetEsHotelSearch esInfo, HotelInfoEsDto dto) {
        if (esInfo.getFacilities() != null && !esInfo.getFacilities().isEmpty()) {
            List<String> facilityList = Arrays.stream(esInfo.getFacilities().split(","))
                    .distinct()
                    .collect(Collectors.toList());

            for (String item : facilityList) {
                dto.getHotelFacility().add(HotelFacilityEsDto.builder()
                        .categoryName("")
                        .id(item)
                        .name("")
                        .status("")
                        .build());
            }
        }
    }

    /**
     * 转换ES酒店供应商映射信息
     */
    private static void convertEsHotelMapping(GetEsHotelSearch esInfo, HotelInfoEsDto dto) {
        List<SupplierHotelMappingModel> supplierList = esInfo.getHotelMapping().stream()
                .map(x -> SupplierHotelMappingModel.builder()
                        .supplierHotelCode(x.getSupplierHotelCode())
                        .supplierType(x.getSupplierType())
                        .supplierOtherHotelId(x.getSupplierOtherHotelId())
                        .hotelId(esInfo.getHotelId())
                        .isInternational(esInfo.getIsInternational())
                        .trustEnterpriseId(x.getTrustEnterpriseId())
                        .build())
                .collect(Collectors.toList());

        dto.setSupplierModelList(supplierList);
    }

    /**
     * 字符串转整数，带默认值
     */
    private int parseToInt(String value) {
        if (value == null || value.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * 转换为Double，带默认值
     */
    private double parseToDouble(Object value) {
        if (value == null) {
            return 0.0;
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}