package org.zdd.bookstore.model.service.impl;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zdd.bookstore.config.RabbitMQConfig;
import org.zdd.bookstore.model.dao.CouponMapper;
import org.zdd.bookstore.model.dao.CouponUserMapper;
import org.zdd.bookstore.model.entity.Coupon;
import org.zdd.bookstore.model.entity.CouponUser;

import java.util.Date;

@Component
public class CouponMessageConsumer {

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponUserMapper couponUserMapper;

    /**
     * 处理优惠券领取消息
     * @param message 消息内容，格式：userId,couponId
     */
    @RabbitListener(queues = RabbitMQConfig.COUPON_QUEUE)
    public void handleCouponReceiveMessage(String message) {
        try {
            String[] parts = message.split(",");
            Integer userId = Integer.parseInt(parts[0]);
            Integer couponId = Integer.parseInt(parts[1]);

            // 1. 检查优惠券是否存在
            Coupon coupon = couponMapper.selectByPrimaryKey(couponId);
            if (coupon == null) {
                // 优惠券不存在，记录日志
                System.out.println("优惠券不存在: " + couponId);
                return;
            }

            // 2. 检查优惠券是否已过期
            Date now = new Date();
            if (now.before(coupon.getStartTime()) || now.after(coupon.getEndTime())) {
                // 优惠券已过期，记录日志
                System.out.println("优惠券已过期: " + couponId);
                return;
            }

            // 3. 检查优惠券剩余数量
            if (coupon.getRemainingQuantity() <= 0) {
                // 优惠券已领完，记录日志
                System.out.println("优惠券已领完: " + couponId);
                return;
            }

            // 4. 检查用户是否已领取过该优惠券
            CouponUser couponUserExample = new CouponUser();
            couponUserExample.setUserId(userId);
            couponUserExample.setCouponId(couponId);
            couponUserExample.setStatus(1); // 已领取未使用
            int count = couponUserMapper.selectCount(couponUserExample);
            if (count > 0) {
                // 用户已领取过该优惠券，记录日志
                System.out.println("用户已领取过该优惠券: userId=" + userId + ", couponId=" + couponId);
                return;
            }

            // 5. 扣减优惠券剩余数量
            coupon.setRemainingQuantity(coupon.getRemainingQuantity() - 1);
            couponMapper.updateByPrimaryKeySelective(coupon);

            // 6. 记录用户领取优惠券信息
            CouponUser couponUser = new CouponUser();
            couponUser.setUserId(userId);
            couponUser.setCouponId(couponId);
            couponUser.setObtainTime(new Date());
            couponUser.setStatus(1); // 已领取未使用
            couponUserMapper.insert(couponUser);

            // 7. 记录日志
            System.out.println("用户领取优惠券成功: userId=" + userId + ", couponId=" + couponId);

        } catch (Exception e) {
            // 处理异常，记录日志
            System.out.println("处理优惠券领取消息失败: " + message);
            e.printStackTrace();
        }
    }
}
