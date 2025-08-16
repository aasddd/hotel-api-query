package com.ceekee.hotel.query;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients
@ComponentScan(basePackages = {"com.ceekee.common.dl", "com.ceekee.hotel.query"})
@MapperScan(basePackages = {"com.ceekee.hotel.query.mapper"})
@SpringBootApplication(exclude = {org.apache.shardingsphere.shardingjdbc.spring.boot.SpringBootConfiguration.class})
public class HotelApiQueryApplication {

    public static void main(String[] args) {
        SpringApplication.run(HotelApiQueryApplication.class, args);
    }
}