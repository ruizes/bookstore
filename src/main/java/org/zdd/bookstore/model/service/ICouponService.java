package org.zdd.bookstore.model.service;

import org.zdd.bookstore.common.pojo.BSResult;
import org.zdd.bookstore.model.entity.Coupon;

public interface ICouponService {
    /**
     * 领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 领取结果
     */
    BSResult receiveCoupon(Integer userId, Integer couponId);

    /**
     * 验证优惠券是否可用
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 验证结果
     */
    BSResult validateCoupon(Integer userId, Integer couponId);

    /**
     * 使用优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @param orderId 订单ID
     * @return 使用结果
     */
    BSResult useCoupon(Integer userId, Integer couponId, Integer orderId);

    /**
     * 获取优惠券详情
     * @param couponId 优惠券ID
     * @return 优惠券详情
     */
    Coupon getCouponById(Integer couponId);
}
