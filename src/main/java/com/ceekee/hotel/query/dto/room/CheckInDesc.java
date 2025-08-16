package com.ceekee.hotel.query.dto.room;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 入住须知
 */
@Data
@NoArgsConstructor
public class CheckInDesc {
    private String name;
    private String desc;
}