package org.zdd.bookstore.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // 死信交换机
    public static final String DEAD_LETTER_EXCHANGE = "dead_letter_exchange";
    // 死信队列
    public static final String DEAD_LETTER_QUEUE = "dead_letter_queue";
    // 死信路由键
    public static final String DEAD_LETTER_ROUTING_KEY = "dead_letter_routing_key";

    // 优惠券领取交换机
    public static final String COUPON_EXCHANGE = "coupon_exchange";
    // 优惠券领取队列
    public static final String COUPON_QUEUE = "coupon_queue";
    // 优惠券领取路由键
    public static final String COUPON_ROUTING_KEY = "coupon_routing_key";

    // 死信交换机
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE);
    }

    // 死信队列
    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    // 绑定死信队列到死信交换机
    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DEAD_LETTER_ROUTING_KEY);
    }

    // 优惠券领取交换机
    @Bean
    public DirectExchange couponExchange() {
        return new DirectExchange(COUPON_EXCHANGE);
    }

    // 优惠券领取队列，设置死信交换机和死信路由键
    @Bean
    public Queue couponQueue() {
        return QueueBuilder.durable(COUPON_QUEUE)
                .withArgument("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    // 绑定优惠券领取队列到优惠券领取交换机
    @Bean
    public Binding couponBinding() {
        return BindingBuilder.bind(couponQueue()).to(couponExchange()).with(COUPON_ROUTING_KEY);
    }
}
