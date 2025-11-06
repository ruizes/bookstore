package org.zdd.bookstore.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.zdd.bookstore.common.pojo.BSResult;
import org.zdd.bookstore.model.service.ICouponService;

@RestController
@RequestMapping("/coupon")
public class CouponController {

    @Autowired
    private ICouponService couponService;

    /**
     * 领取优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 领取结果
     */
    @PostMapping("/receive")
    public BSResult receiveCoupon(@RequestParam Integer userId, @RequestParam Integer couponId) {
        return couponService.receiveCoupon(userId, couponId);
    }

    /**
     * 验证优惠券是否可用
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 验证结果
     */
    @GetMapping("/validate")
    public BSResult validateCoupon(@RequestParam Integer userId, @RequestParam Integer couponId) {
        return couponService.validateCoupon(userId, couponId);
    }

    /**
     * 使用优惠券
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @param orderId 订单ID
     * @return 使用结果
     */
    @PostMapping("/use")
    public BSResult useCoupon(@RequestParam Integer userId, @RequestParam Integer couponId, @RequestParam Integer orderId) {
        return couponService.useCoupon(userId, couponId, orderId);
    }
}
