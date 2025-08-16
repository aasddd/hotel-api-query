package com.ceekee.hotel.query.service;

import com.ceekee.hotel.query.dto.register.UserQueryRegisterResponse;

public interface ISupplierPriceQueryService {
    UserQueryRegisterResponse userQueryRegister(String phone, String clientIp);
}
