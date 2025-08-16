package com.ceekee.hotel.query.mq;

import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Component
public class MessageProcessor implements RocketMQListener<String> {
    
    @Override
    public void onMessage(String message) {
        // 处理RocketMQ消息
    }
}