package com.ceekee.hotel.query.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 入住房间信息
 */
@Data
public class CheckInRoomInfo {

    /**
     * 房间索引
     */
    @JsonProperty("RoomIndex")
    private Integer roomIndex;

    /**
     * 成人数
     */
    @JsonProperty("NumberOfAdults")
    private Integer numberOfAdults;
}