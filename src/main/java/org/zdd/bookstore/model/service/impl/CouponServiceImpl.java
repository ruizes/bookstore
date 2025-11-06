package org.zdd.bookstore.model.service.impl;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zdd.bookstore.common.pojo.BSResult;
import org.zdd.bookstore.common.utils.BSResultUtil;
import org.zdd.bookstore.model.dao.CouponMapper;
import org.zdd.bookstore.model.dao.CouponUserMapper;
import org.zdd.bookstore.model.entity.Coupon;
import org.zdd.bookstore.model.entity.CouponUser;
import org.zdd.bookstore.model.service.ICouponService;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class CouponServiceImpl implements ICouponService {

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponUserMapper couponUserMapper;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private CouponMessageProducer couponMessageProducer;

    @Override
    public BSResult receiveCoupon(Integer userId, Integer couponId) {
        // 1. 检查参数是否合法
        if (userId == null || couponId == null) {
            return BSResultUtil.build(400, "参数不合法");
        }

        // 2. 检查用户是否已领取过该优惠券
        CouponUser couponUserExample = new CouponUser();
        couponUserExample.setUserId(userId);
        couponUserExample.setCouponId(couponId);
        couponUserExample.setStatus(1); // 已领取未使用
        int count = couponUserMapper.selectCount(couponUserExample);
        if (count > 0) {
            return BSResultUtil.build(400, "您已领取过该优惠券");
        }

        // 3. 使用Redisson公平锁，防止超卖
        String lockKey = "coupon:lock:" + couponId;
        RLock lock = redissonClient.getFairLock(lockKey);

        try {
            // 尝试获取锁，等待时间3秒，自动续期
            boolean isLocked = lock.tryLock(3, TimeUnit.SECONDS);
            if (!isLocked) {
                return BSResultUtil.build(400, "领取人数过多，请稍后重试");
            }

            // 4. 检查优惠券是否存在
            Coupon coupon = couponMapper.selectByPrimaryKey(couponId);
            if (coupon == null) {
                return BSResultUtil.build(400, "优惠券不存在");
            }

            // 5. 检查优惠券是否已过期
            Date now = new Date();
            if (now.before(coupon.getStartTime()) || now.after(coupon.getEndTime())) {
                return BSResultUtil.build(400, "优惠券已过期");
            }

            // 6. 检查优惠券剩余数量
            if (coupon.getRemainingQuantity() <= 0) {
                return BSResultUtil.build(400, "优惠券已领完");
            }

            // 7. 发送优惠券领取消息到RabbitMQ
            couponMessageProducer.sendCouponReceiveMessage(userId, couponId);

            return BSResultUtil.success("领取请求已提交，请稍后查看");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return BSResultUtil.build(500, "领取失败，请稍后重试");
        } finally {
            // 释放锁
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    @Override
    public BSResult validateCoupon(Integer userId, Integer couponId) {
        // 1. 检查参数是否合法
        if (userId == null || couponId == null) {
            return BSResultUtil.build(400, "参数不合法");
        }

        // 2. 检查优惠券是否存在
        Coupon coupon = couponMapper.selectByPrimaryKey(couponId);
        if (coupon == null) {
            return BSResultUtil.build(400, "优惠券不存在");
        }

        // 3. 检查优惠券是否已过期
        Date now = new Date();
        if (now.before(coupon.getStartTime()) || now.after(coupon.getEndTime())) {
            return BSResultUtil.build(400, "优惠券已过期");
        }

        // 4. 检查用户是否已领取该优惠券
        CouponUser couponUserExample = new CouponUser();
        couponUserExample.setUserId(userId);
        couponUserExample.setCouponId(couponId);
        couponUserExample.setStatus(1); // 已领取未使用
        int count = couponUserMapper.selectCount(couponUserExample);
        if (count == 0) {
            return BSResultUtil.build(400, "您未领取该优惠券");
        }

        return BSResultUtil.success("优惠券可用");
    }

    @Override
    @Transactional
    public BSResult useCoupon(Integer userId, Integer couponId, Integer orderId) {
        // 1. 检查参数是否合法
        if (userId == null || couponId == null || orderId == null) {
            return BSResultUtil.build(400, "参数不合法");
        }

        // 2. 检查用户是否已领取该优惠券
        CouponUser couponUserExample = new CouponUser();
        couponUserExample.setUserId(userId);
        couponUserExample.setCouponId(couponId);
        couponUserExample.setStatus(1); // 已领取未使用
        CouponUser couponUser = couponUserMapper.selectOne(couponUserExample);
        if (couponUser == null) {
            return BSResultUtil.build(400, "您未领取该优惠券");
        }

        // 3. 更新优惠券使用状态
        couponUser.setUseTime(new Date());
        couponUser.setOrderId(orderId);
        couponUser.setStatus(2); // 已使用
        couponUserMapper.updateByPrimaryKeySelective(couponUser);

        return BSResultUtil.success("优惠券使用成功");
    }

    @Override
    public Coupon getCouponById(Integer couponId) {
        return couponMapper.selectByPrimaryKey(couponId);
    }
}
