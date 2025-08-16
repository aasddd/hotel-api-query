package com.ceekee.hotel.query.service.impl;

import com.ceekee.hotel.query.dto.register.UserQueryRegisterResponse;
import com.ceekee.hotel.query.service.ISupplierPriceQueryService;
import org.springframework.stereotype.Service;

@Service
public class SupplierPriceQueryServiceImpl implements ISupplierPriceQueryService {
    @Override
    public UserQueryRegisterResponse userQueryRegister(String phone, String clientIp) {
        //todo 对接携程注册接口

        return null;
    }
}
