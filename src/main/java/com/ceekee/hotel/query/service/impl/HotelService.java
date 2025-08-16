package com.ceekee.hotel.query.service.impl;


import com.ceekee.hotel.query.common.PublicConfigHelper;
import com.ceekee.hotel.query.dto.HotelInfoDto;
import com.ceekee.hotel.query.dto.LegalHolidayReqDto;
import com.ceekee.hotel.query.dto.LegalHolidayResDto;
import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.enums.PlatEnum;
import com.ceekee.hotel.query.feign.CommonBusinessApiClient;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import com.ceekee.hotel.query.service.IHotelService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.common.collect.Tuple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 酒店服务实现类
 */
@Slf4j
@Service
public class HotelService implements IHotelService {

    @Autowired
    private CommonBusinessApiClient commonBusinessApiClient;
    @Autowired
    private PublicConfigHelper publicConfigHelper;


    /**
     * 获取酒店信息
     *
     * @param hotelId    酒店ID
     * @param hasPicture 是否包含图片
     * @param hasMapping 是否包含映射信息
     * @param platEnum   平台枚举
     * @param memberId   会员ID
     * @param isForPrice 是否用于价格查询
     * @return 酒店信息
     */
    @Override
    public HotelInfoDto getHotelInfo(long hotelId, boolean hasPicture, boolean hasMapping,
                                     PlatEnum platEnum, long memberId, boolean isForPrice) {
        try {
            HotelInfoDto result = getHotelDetailFromEs(hotelId, memberId, isForPrice);

            if (result == null) {
                return getHotelInfoFromDb(hotelId, false, hasMapping, platEnum, memberId);
            } else {
                return result;
            }
        } catch (Exception ex) {
            // 记录错误日志
            System.err.println("获取酒店异常，酒店ID: " + hotelId + ", 异常信息: " + ex.getMessage());
            return null;
        }
    }

    /**
     * 从ES获取酒店详细信息
     *
     * @param hotelId  酒店ID
     * @param memberId 会员ID
     * @param isForPrice 是否用于价格查询
     * @return 酒店信息
     */
    private HotelInfoDto getHotelDetailFromEs(long hotelId, long memberId, boolean isForPrice) {
        HotelInfoDto dto = getHotelInfoFromEs(hotelId);

        if (dto == null || dto.getHotelSource() == null) {
            return null;
        }

        Tuple<List<SupplierHotelMappingModel>, Boolean> supplierModelList = 
                buildHotelMapping(dto.getHotelSource().getSupplierModelList(), memberId);
        if(supplierModelList == null){
            return null;
        }

        List<SupplierHotelMappingModel> supplierHotelMappings = supplierModelList.v1();
        if (supplierHotelMappings != null && !supplierHotelMappings.isEmpty()) {
            dto.getHotelSource().setSupplierModelList(new ArrayList<>(supplierHotelMappings));
        }else {
            return null;
        }
//      分销不查数据库，所以可以先返回null
//        if (dto.getHotelSource().getCity() == null ||
//                StrUtil.isEmpty(dto.getHotelSource().getCity().getName())) {
//            boolean hasFeiZhu = supplierHotelMappings.stream()
//                    .anyMatch(item -> item.getSupplierType() == SupplierTypeEnum.FEI_ZHU);
//
//            if (hasFeiZhu) {
//                // 需要从数据库获取城市信息
//                // HotelInfoModel model = await GetHotelBaseInfoFromDb(hotelId);
//                // dto.HotelSource.City = new CitysModel { Id = model.CityCode, Name = model.CityName };
//            }
//        }

        return dto;
    }

    /**
     * 从数据库获取酒店信息
     *
     * @param hotelId    酒店ID
     * @param hasPicture 是否包含图片
     * @param hasMapping 是否包含映射信息
     * @param platEnum   平台枚举
     * @param memberId   会员ID
     * @return 酒店信息
     */
    private HotelInfoDto getHotelInfoFromDb(long hotelId, boolean hasPicture, boolean hasMapping,
                                            PlatEnum platEnum, long memberId) {
        // 分销不查DB，因为可能查价量会比较大造成数据库压力
        if (platEnum == PlatEnum.DISTRIBUTION) {
            return null;
        }

        return null;
    }

    /**
     * 从ES获取酒店信息
     *
     * @param hotelId 酒店ID
     * @return 酒店信息
     */
    private HotelInfoDto getHotelInfoFromEs(long hotelId) {
        // 实现从ES获取酒店信息的逻辑
        // HotelInfoDto dto = await GetHotelInfoFromEs(hotelId);
        // return dto;

        // 由于对象定义未提供，暂时返回null
        return null;
    }

    /**
     * 构建酒店映射信息
     *
     * @param hotelMappingList 酒店映射列表
     * @param memberId         会员ID
     * @return 映射信息和是否华住签约的元组
     */
    private Tuple<List<SupplierHotelMappingModel>, Boolean> buildHotelMapping(
            List<SupplierHotelMappingModel> hotelMappingList, long memberId) {
        return null;
    }

    /**
     * 判断是否在房间劣势时间段内
     *
     * @return true表示在劣势时间段内，false表示不在
     */
    public boolean isRoomInferiorityHour() {
        try {
            // 获取工作时间配置
            String workTimeConfig = publicConfigHelper.getHotelInferiorityConfigTime();
            String[] timeParts = workTimeConfig.split("-");

            if (timeParts.length != 2) {
                log.warn("酒店劣势时间配置格式错误: {}", workTimeConfig);
                return false;
            }

            String configBeginTime = timeParts[0].trim();
            String configEndTime = timeParts[1].trim();

            // 设置默认时间
            String beginTime = StringUtils.hasText(configBeginTime) ? configBeginTime : "09:30";
            String endTime = StringUtils.hasText(configEndTime) ? configEndTime : "18:00";

            // 判断是否在工作时间段内
            boolean isIntercept = isWorkTimeSpan(beginTime, endTime);

            // 检查是否开启azgo拦截单机器人下单
            if (publicConfigHelper.isOpenAzgoInterceptOrderRobotBooking()) {
                return isIntercept;
            } else {
                LocalDateTime nowTime = LocalDateTime.now();

                // 构建请求DTO
                LegalHolidayReqDto reqDto = new LegalHolidayReqDto(
                        nowTime.getYear(),
                        nowTime.getMonthValue(),
                        nowTime.getDayOfMonth()
                );

                // 调用外部API判断是否为工作日
                ApiResponse<LegalHolidayResDto> legalHoliday = commonBusinessApiClient.isWorkTime(reqDto);

                return isIntercept && !legalHoliday.getData().isWorkTime();
            }

        } catch (Exception e) {
            log.error("判断房间劣势时间失败", e);
            return false;
        }
    }

    /**
     * 判断当前时间是否在指定的工作时间段内
     *
     * @param beginTime 开始时间，格式如：09:30
     * @param endTime   结束时间，格式如：18:00
     * @return true表示在时间段内，false表示不在
     */
    private boolean isWorkTimeSpan(String beginTime, String endTime) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

            LocalTime begin = LocalTime.parse(beginTime, formatter);
            LocalTime end = LocalTime.parse(endTime, formatter);
            LocalTime now = LocalTime.now();

            // 处理跨天的情况（如果结束时间小于开始时间）
            if (end.isBefore(begin)) {
                // 跨天情况：当前时间大于等于开始时间 或者 当前时间小于等于结束时间
                return !now.isBefore(begin) || !now.isAfter(end);
            } else {
                // 正常情况：当前时间在开始和结束时间之间
                return !now.isBefore(begin) && !now.isAfter(end);
            }

        } catch (Exception e) {
            log.error("解析工作时间失败, beginTime: {}, endTime: {}", beginTime, endTime, e);
            return false;
        }
    }
}