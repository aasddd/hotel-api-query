package com.ceekee.hotel.query.dto.room;

import lombok.Builder;
import lombok.Data;

// 入住人信息模型
@Data
@Builder
public class ResidentInfoModel {
    private String firstName;
    private String lastName;
    private String idNumber;
    private String phone;
}