package org.zdd.bookstore.model.service.impl;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zdd.bookstore.config.RabbitMQConfig;

@Component
public class CouponMessageProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 发送优惠券领取消息
     * @param userId 用户ID
     * @param couponId 优惠券ID
     */
    public void sendCouponReceiveMessage(Integer userId, Integer couponId) {
        // 发送消息到优惠券领取队列
        rabbitTemplate.convertAndSend(RabbitMQConfig.COUPON_EXCHANGE, RabbitMQConfig.COUPON_ROUTING_KEY, userId + "," + couponId);
    }
}
