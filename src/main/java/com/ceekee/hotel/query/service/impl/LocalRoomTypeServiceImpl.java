package com.ceekee.hotel.query.service.impl;

import com.ceekee.hotel.query.common.RoomStringUtil;
import com.ceekee.hotel.query.dto.SupplierHotelMappingModel;
import com.ceekee.hotel.query.dto.room.GetInternalRoomListResDto;
import com.ceekee.hotel.query.dto.room.RoomTypeInfoDto;
import com.ceekee.hotel.query.dto.room.SupplierHotelRoomTypeIncrement;
import com.ceekee.hotel.query.dto.room.SupplierHotelRoomTypeIncrementReq;
import com.ceekee.hotel.query.enums.HasWindowEnum;
import com.ceekee.hotel.query.enums.SupplierTypeEnum;
import com.ceekee.hotel.query.service.ILocalRoomTypeService;
import com.ceekee.hotel.query.utils.LogUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LocalRoomTypeServiceImpl implements ILocalRoomTypeService {
    @Autowired
    private ExternalApiService externalApiService;


    @Override
    public void fillMissingRoomTypeData(List<RoomTypeInfoDto> roomTypes, List<GetInternalRoomListResDto> internalRoomTypes, List<SupplierHotelMappingModel> hotelMappingModels) {
        if (roomTypes == null || internalRoomTypes == null || hotelMappingModels == null) {
            return;
        }

        try {
            // 允许的供应商类型
            Set<Integer> allowedSuppliers = new HashSet<>(
                    Arrays.asList(SupplierTypeEnum.NEW_FEI_ZHU.getValue(),
                            SupplierTypeEnum.GANG_JIE_LV.getValue())
            );

            // 未匹配的房型
            Map<Integer, List<String>> unmatchedRooms = new HashMap<>();

            // 倒序遍历房型列表（便于删除元素）
            for (int i = roomTypes.size() - 1; i >= 0; i--) {
                RoomTypeInfoDto roomType = roomTypes.get(i);

                // 检查供应商类型
                if (!allowedSuppliers.contains(roomType.getFromSupplier())) {
                    continue;
                }

                // 查找匹配的内部房型
                Optional<GetInternalRoomListResDto> matchingInternalRoom = internalRoomTypes.stream()
                        .filter(internalRoom -> internalRoom.getMappingInfos().stream()
                                .anyMatch(mapping -> Objects.equals(mapping.getSupplierRoomCode(), roomType.getId())))
                        .findFirst();

                if (matchingInternalRoom.isPresent()) {
                    // 填充房型数据
                    fillRoomTypeData(roomType, matchingInternalRoom.get());
                } else {
                    // 记录未匹配的房型
                    int supplierCode = roomType.getFromSupplier().hashCode();
                    unmatchedRooms.computeIfAbsent(supplierCode, k -> new ArrayList<>()).add(roomType.getId());

                    // 没有落地房型的数据不对外输出，因为缺少窗型会影响到房型推送的数据准确性
                    roomTypes.remove(i);
                }
            }

            // 处理未匹配的房型（发送增量数据）
            if (!unmatchedRooms.isEmpty()) {
                processUnmatchedRooms(unmatchedRooms, hotelMappingModels);
            }

        } catch (Exception e) {
            // 删除错误数据
            roomTypes.removeIf(room -> room.getBedType() == null || room.getBedType().trim().isEmpty());

            // 记录错误日志
            LogUtils.logBusinessError(log, "静态房型增量数据异常", e,
                    String.format("异常原因：%s", e.getMessage()), "fillMissingRoomTypeData", "system");
        }
    }

    /**
     * 填充房型数据
     */
    private void fillRoomTypeData(RoomTypeInfoDto roomType, GetInternalRoomListResDto internalRoom) {
        roomType.setName(internalRoom.getRoomName() != null ? internalRoom.getRoomName() : "");
        roomType.setOrgName(roomType.getName() != null ? roomType.getName() : "");
        roomType.setNameEn("");
        roomType.setImageSrc(internalRoom.getImageUrl());
        roomType.setBedAndAreaDesc(RoomStringUtil.buildRoomAreaDesc(
                String.format("%s %s",
                        internalRoom.getBedType() != null ? internalRoom.getBedType() : "",
                        internalRoom.getRoomArea() != null ? internalRoom.getRoomArea() : "")));
        roomType.setFloor(internalRoom.getFloorPlace());
        roomType.setRoomArea(RoomStringUtil.buildRoomAreaDesc(
                internalRoom.getRoomArea() != null ? internalRoom.getRoomArea() : ""));
        roomType.setLiveNum(internalRoom.getMaxPerson());
        roomType.setBedType(internalRoom.getBedType());
        roomType.setBedWidth(internalRoom.getBedWidth());

        // 设置窗型枚举
        roomType.setHasWindowEnum(
                internalRoom.getHasWindow() != null && internalRoom.getHasWindow() == 0
                        ? HasWindowEnum.NON.getValue()
                        : HasWindowEnum.YES.getValue());

        // 构建窗型和楼层人数描述
        String windowDesc = HasWindowEnum.valueOf(roomType.getHasWindowEnum()).getDescription();
        roomType.setWindowAndFloorPeoplesDesc(String.format("%s %s 可住%s人", windowDesc, roomType.getFloor(), roomType.getLiveNum()));
    }

    /**
     * 处理未匹配的房型
     */
    private void processUnmatchedRooms(Map<Integer, List<String>> unmatchedRooms,
                                       List<SupplierHotelMappingModel> hotelMappingModels) {

        // 按供应商类型分组酒店映射数据
        Map<Integer, SupplierHotelMappingModel> groupedData = hotelMappingModels.stream()
                .collect(Collectors.toMap(
                        h -> h.getSupplierType().hashCode(),
                        h -> h,
                        (existing, replacement) -> existing // 如果有重复key，保留第一个
                ));

        // 构建增量请求
        SupplierHotelRoomTypeIncrementReq req = new SupplierHotelRoomTypeIncrementReq();
        List<SupplierHotelRoomTypeIncrement> incrementList = new ArrayList<>();

        for (Map.Entry<Integer, List<String>> entry : unmatchedRooms.entrySet()) {
            Integer supplierCode = entry.getKey();
            List<String> roomTypeIds = entry.getValue();

            if (groupedData.containsKey(supplierCode)) {
                SupplierHotelMappingModel mappingModel = groupedData.get(supplierCode);

                SupplierHotelRoomTypeIncrement increment = new SupplierHotelRoomTypeIncrement();
                increment.setSupplierType(supplierCode);
                increment.setSupplierHotelId(mappingModel.getSupplierHotelCode());
                increment.setHotelId(mappingModel.getHotelId());
                increment.setRoomTypeIds(roomTypeIds);

                incrementList.add(increment);
            }
        }

        req.setSupplierHotelRoomTypeIncrementList(incrementList);

        // 保存增量数据（异步由调用方控制）
        externalApiService.saveIncrementDataList(req);

        LogUtils.info(log, "处理未匹配房型数据", Map.of(
                "unmatchedCount", unmatchedRooms.size(),
                "incrementListSize", incrementList.size()
        ));
    }
}
