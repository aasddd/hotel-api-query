package com.ceekee.hotel.query.controller;


import com.ceekee.hotel.query.dto.GetRoomListReqDto;
import com.ceekee.hotel.query.dto.GetRoomListResDto;
import com.ceekee.hotel.query.enums.HotelProductTypeEnum;
import com.ceekee.hotel.query.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 酒店信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/hotel/hotelInfo")
@RequiredArgsConstructor
public class HotelInfoController {

    private final RoomService roomService;

    /**
     * 获取预付房型价格列表
     *
     * @param req 请求参数
     * @return 房型价格列表
     */
    @PostMapping("/getPrePayRoomList")
    public GetRoomListResDto getPrePayRoomList(@RequestBody GetRoomListReqDto req) {
        GetRoomListResDto resDto = null;
        Exception bizError = null;
        try {
            resDto = roomService.getRoomPriceList(req, HotelProductTypeEnum.PrePay);
            log.warn("HotelStatistics, GetPrePayRoomList, {}, {}, {}",
                    req.getHotelId() != null ? req.getHotelId().hashCode() : "null",
                    req.getDecryptedMemberId(),
                    req.getHotelId());
            return resDto;
        } catch (Exception biz) {
            bizError = biz;
            throw new RuntimeException(biz);
        } finally {
            // 分销记录日志，用于俊凌统计数据给分销定价用
            log.warn("HotelInfoController - DistributionGetPrePayRoomList: req={}, bizData={}, bizError={}, isSucc={}",
                    req,
                    resDto,
                    bizError != null ? bizError.getMessage() : null,
                    bizError == null ? 1 : 0);
        }
    }
}