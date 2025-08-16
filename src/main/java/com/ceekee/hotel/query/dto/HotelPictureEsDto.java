package com.ceekee.hotel.query.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 酒店图片ES数据传输对象
 * 转换成可以直接使用的数据类型
 */
@Data
@Builder
public class HotelPictureEsDto {

    private long hotelId;

    private Integer type;

    private String caption;

    private String url;
}