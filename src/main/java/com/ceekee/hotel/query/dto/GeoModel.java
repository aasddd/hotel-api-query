package com.ceekee.hotel.query.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 地理位置模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GeoModel {

    private double lat = 0;

    public void setLat(double lat) {
        this.lat = lat;
        if (this.lat < 0 || this.lat > 90) this.lat = 0;
    }

    private double lon = 0;

    public void setLon(double lon) {
        this.lon = lon;
        if (this.lon < 0 || this.lon > 180) this.lon = 0;
    }

    /**
     * 名字
     */
    private String name = "";

    public GeoModel deepCopy() {
        GeoModel copy = new GeoModel();
        copy.lat = this.lat;
        copy.lon = this.lon;
        copy.name = this.name;
        return copy;
    }
}