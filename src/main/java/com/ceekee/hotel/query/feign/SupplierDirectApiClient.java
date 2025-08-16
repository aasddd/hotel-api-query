package com.ceekee.hotel.query.feign;


import com.ceekee.hotel.query.dto.register.RegisterInfoReq;
import com.ceekee.hotel.query.dto.register.RegisterResDto;
import com.ceekee.hotel.query.feign.model.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * CommonBusinessAPI的Feign客户端
 * 用于替代C#中的FastClient调用
 */
@FeignClient(name = "supplier-direct-api", url = "${api.supplier-direct-api.url}")
public interface SupplierDirectApiClient {

    /**
     * 同程注册会员
     *
     * @param reqDto 请求参数
     * @return 信息响应
     */
    @PostMapping("hotel/register")
    ApiResponse<RegisterResDto> userRegister(@RequestBody RegisterInfoReq reqDto);
}