package com.ceekee.hotel.query.repository;

import com.ceekee.hotel.query.entity.DistributorConfig;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Repository;

@Repository
public interface IDistributorConfigRepository {

    DistributorConfig getDistributorConfigV2(Long ckccId) throws JsonProcessingException;
}