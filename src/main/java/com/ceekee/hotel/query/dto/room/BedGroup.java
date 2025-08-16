package com.ceekee.hotel.query.dto.room;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 床型组信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BedGroup {

    /**
     * 组ID
     */
    private String groupId;

    /**
     * 床型描述
     */
    private String bedDesc;

    /**
     * 床型信息列表
     */
    private List<BedInfo> bedInfos;
}