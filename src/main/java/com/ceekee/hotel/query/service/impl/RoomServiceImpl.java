package com.ceekee.hotel.query.service.impl;


import com.ceekee.common.dl.redis.service.ICacheService;
import com.ceekee.hotel.query.common.OrderHelper;
import com.ceekee.hotel.query.common.PublicConfigHelper;
import com.ceekee.hotel.query.dto.*;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.enums.HotelProductTypeEnum;
import com.ceekee.hotel.query.enums.PlatEnum;
import com.ceekee.hotel.query.enums.ResponseCodeEnum;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.exceptions.BusinessException;
import com.ceekee.hotel.query.service.CustomerApiService;
import com.ceekee.hotel.query.service.RoomService;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class RoomServiceImpl implements RoomService {


    // 注入所需的服务
    @Autowired
    private HotelService hotelService;

    @Autowired
    private CustomerApiService customerApiService;

    @Autowired
    private PrePayRoomService prePayRoomService;

    @Autowired
    private PublicConfigHelper publicConfigHelper;

    @Autowired
    private ICacheService cacheService;

    /**
     * 获取房间价格列表
     *
     * @param req              请求参数
     * @param hotelProductType 酒店产品类型
     * @return 房间列表响应
     */
    public GetRoomListResDto getRoomPriceList(GetRoomListReqDto req, HotelProductTypeEnum hotelProductType) {
        // 初始化
        publicConfigHelper.initializeRequestData(); // 假设已存在对应Java实现


        boolean isLateNightRoom = OrderHelper.isLateNightRoom(req.getArrivalDate(), LocalDateTime.now(), req.getDepartureDate());
        // 分销不支持凌晨房
        // 入住日期必须大于等于当前日期的判断，支持凌晨住，所以判断当前时间-1
        if (req.getArrivalDate().toLocalDate().isBefore(LocalDateTime.now().toLocalDate())) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_1003, "入住日期不能小于当前日期");
        }
        if (req.getDepartureDate().toLocalDate().isBefore(LocalDateTime.now().toLocalDate())) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_1003, "离店日期不能小于当前日期");
        }

        if (req.getDepartureDate().isBefore(req.getArrivalDate()) ||
                req.getDepartureDate().isEqual(req.getArrivalDate())) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_1003, "离店日期错误");
        }

        // 查价大于60天返回空
        if (req.getDepartureDate().toLocalDate().minusDays(req.getArrivalDate().toLocalDate().getDayOfYear()).getDayOfYear() > 60) {
            throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "不支持查询超过60天房价");
        }

        // 分销逻辑处理 (IsDistribution == true)
        if (req.isDistribution()) {
            // 这里是分销逻辑的核心部分
            CompletableFuture<HotelInfoDto> hotelInfoTask = CompletableFuture.supplyAsync(
                    () -> hotelService.getHotelInfo(
                            req.getHotelId(), false, true, PlatEnum.valueOf(req.getPlatId()),
                            req.getDecryptedMemberId(), true
                    )
            );
            CompletableFuture<GetCustomerResDto> customerInfoTask = CompletableFuture.supplyAsync(() -> {
                try {
                    return customerApiService.getCustomer(req.getMemberId());
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            });

            CompletableFuture<Void> allTasks = CompletableFuture.allOf(hotelInfoTask, customerInfoTask);
            try {
                allTasks.join();
            } catch (Exception e) {
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "获取酒店或客户信息失败");
            }

            HotelInfoDto hotelInfo = hotelInfoTask.join();
            GetCustomerResDto customerInfo = customerInfoTask.join();
            if (hotelInfo == null) {
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "该酒店已下架");
            }

            GetRoomListResDto resp = new GetRoomListResDto();
            resp.setHotelId(hotelInfo.getHotelSource().getHotelId());
            resp.setHotelName(hotelInfo.getHotelSource().getHotelName());
            resp.setHotelGrade(hotelInfo.getHotelSource().getHotelGrade());

            // 分销特有的逻辑处理
            List<Long> enterpriseIds = publicConfigHelper.getOrderFailedHotelShieldDistributionEnterprise();
            if (enterpriseIds.contains(customerInfo.getEnterpriseId())) {
                String flag = cacheService.get("hotelapi:OrderFailedShieldHotel:CurrentTime:" + req.getHotelId());
                if (flag != null && flag.equals("1")) {
                    throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "该酒店当日房间已售罄！");
                }
            }

            // 处理酒店等级配置
            DistributionByHotelGradeModel distributionByHotelGradeConfig = publicConfigHelper.getDistributionByHotelGradeConfig();
            if (!distributionByHotelGradeConfig.getGrades().contains(hotelInfo.getHotelSource().getHotelGrade())
                    && (distributionByHotelGradeConfig.getAllEnterprise() == 1 || distributionByHotelGradeConfig.getEnterpriseIds().contains(customerInfo.getEnterpriseId()))) {
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_0001, "该酒店当日房间已售罄！");
            }

            // 处理本地化配置
            String allTimeOnlyLocal = publicConfigHelper.getAllTimeOnlyLocalEnterpriseConfig();
            String[] allTimeOnlyLocalArr = allTimeOnlyLocal.split("\\|");
            if (allTimeOnlyLocalArr[0].equals("1") || allTimeOnlyLocalArr[0].contains(customerInfo.getEnterpriseId().toString()) || req.getDistributionPush()) {
                hotelInfo.setAllTimeOnlyLocal(true);
            }

            // 根据产品类型处理房间列表
            if (Objects.requireNonNull(hotelProductType) == HotelProductTypeEnum.PrePay) {
                if (req.isDistribution()) {
                    List<SupplierTypeEnum> supplierTypeEnumList = req.getSpecifiedSupplierTypes()
                            .stream().map(SupplierTypeEnum::valueOf).collect(Collectors.toList());
                    List<RoomTypeInfoDto> rooms = prePayRoomService.getRoomPriceList(req, false,
                            supplierTypeEnumList, hotelInfo, customerInfo);
                    resp.setRooms(rooms);
                }
            } else {
                throw new BusinessException(ResponseCodeEnum.RESP_CODE_1003, "hotelProductType参数值错误！");
            }

            return resp;
        }

        // 非分销逻辑，这里不处理
        return new GetRoomListResDto();

    }
}