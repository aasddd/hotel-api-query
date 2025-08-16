package com.ceekee.hotel.query.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LegalHolidayReqDto {
    private int year;
    private int month;
    private int day;
}
