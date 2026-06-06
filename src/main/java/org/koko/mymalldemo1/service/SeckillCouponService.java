package org.koko.mymalldemo1.service;

import org.koko.mymalldemo1.dto.SeckillCouponParam;
import org.koko.mymalldemo1.dto.SeckillCouponResult;
import org.koko.mymalldemo1.model.Coupon;
import org.koko.mymalldemo1.model.Result;

import java.util.List;

public interface SeckillCouponService {

    /**
     * 执行秒杀抢券
     */
    SeckillCouponResult seckill(Long couponId, Long userId, String username);

    /**
     * 获取秒杀优惠券列表
     */
    List<Coupon> listSeckillCoupons();

    /**
     * 预热优惠券库存到Redis（秒杀开始前调用）
     */
    void preloadStockToRedis(Long couponId);

    /**
     * 创建秒杀优惠券
     */
    Coupon createSeckillCoupon(SeckillCouponParam param);

    /**
     * 更新秒杀优惠券
     */
    Coupon updateSeckillCoupon(Long id, SeckillCouponParam param);

    /**
     * 删除秒杀优惠券
     */
    void deleteSeckillCoupon(Long id);

    /**
     * 获取所有优惠券（管理员）
     */
    List<Coupon> listAllCoupons();
}
