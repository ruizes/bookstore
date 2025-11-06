package org.zdd.bookstore.model.entity;

import javax.persistence.*;
import java.util.Date;

@Table(name = "coupon_user")
public class CouponUser {
    @Id
    @Column(name = "coupon_user_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer couponUserId;

    @Column(name = "coupon_id")
    private Integer couponId;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "obtain_time")
    private Date obtainTime;

    @Column(name = "use_time")
    private Date useTime;

    @Column(name = "order_id")
    private Integer orderId;

    @Column(name = "status")
    private Integer status;

    // Getters and Setters
    public Integer getCouponUserId() {
        return couponUserId;
    }

    public void setCouponUserId(Integer couponUserId) {
        this.couponUserId = couponUserId;
    }

    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getObtainTime() {
        return obtainTime;
    }

    public void setObtainTime(Date obtainTime) {
        this.obtainTime = obtainTime;
    }

    public Date getUseTime() {
        return useTime;
    }

    public void setUseTime(Date useTime) {
        this.useTime = useTime;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}