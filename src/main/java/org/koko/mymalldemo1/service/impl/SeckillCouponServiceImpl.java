package org.koko.mymalldemo1.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.koko.mymalldemo1.dto.SeckillCouponParam;
import org.koko.mymalldemo1.dto.SeckillCouponResult;
import org.koko.mymalldemo1.mapper.CouponMapper;
import org.koko.mymalldemo1.mapper.CouponUserMapper;
import org.koko.mymalldemo1.model.Coupon;
import org.koko.mymalldemo1.model.CouponUser;
import org.koko.mymalldemo1.model.Result;
import org.koko.mymalldemo1.service.RedisService;
import org.koko.mymalldemo1.service.SeckillCouponService;
import org.redisson.api.RLock;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SeckillCouponServiceImpl implements SeckillCouponService {

    @Autowired
    private CouponMapper couponMapper;

    @Autowired
    private CouponUserMapper couponUserMapper;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private RedisService redisService;

    /** Redis库存Key */
    private static final String STOCK_KEY_PREFIX = "seckill:coupon:stock:";
    /** Redis用户领取记录Key（每个优惠券一个Map，key是userId） */
    private static final String USER_KEY_PREFIX = "seckill:coupon:user:";

    @Override
    public SeckillCouponResult seckill(Long couponId, Long userId, String username) {
        log.info(">>> [秒杀] 开始抢券, couponId={}, userId={}", couponId, userId);

        // 1. 检查优惠券是否存在且在秒杀时间内
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getDeleted() == 1) {
            log.warn(">>> [秒杀] 优惠券不存在, couponId={}", couponId);
            return SeckillCouponResult.fail(-3, "优惠券不存在");
        }
        Date now = new Date();
        if (coupon.getSeckillStartTime() != null && now.before(coupon.getSeckillStartTime())) {
            log.warn(">>> [秒杀] 秒杀未开始, couponId={}, startTime={}", couponId, coupon.getSeckillStartTime());
            return SeckillCouponResult.fail(-3, "秒杀未开始");
        }
        if (coupon.getSeckillEndTime() != null && now.after(coupon.getSeckillEndTime())) {
            log.warn(">>> [秒杀] 秒杀已结束, couponId={}, endTime={}", couponId, coupon.getSeckillEndTime());
            return SeckillCouponResult.fail(-4, "秒杀已结束");
        }
        // 2. 检查用户是否已领取（一个优惠券一个Map，key是userId）
        String userKey = USER_KEY_PREFIX +username+":"+ couponId;
        Boolean alreadyGot = redisService.hasKey(userKey);
        if (alreadyGot != null && alreadyGot) {
            log.warn(">>> [秒杀] 用户已领取, couponId={}, userId={}", couponId, userId);
            return SeckillCouponResult.fail(-2, "已领取");
        }

        // 3. 获取锁，尝试获取
        String stockKey = STOCK_KEY_PREFIX + couponId;
        String lockKey = "lock:" + stockKey;
        //先检查是不是为0了
        Object stockObj = redisService.get(stockKey);
        Integer stock = stockObj == null ? 0 : Integer.parseInt(stockObj.toString());
        if (stock <= 0) {
            log.warn(">>> [秒杀] 库存不足, couponId={}", couponId);
            return SeckillCouponResult.fail(-1, "已抢完");
        }
        RLock rLock = redissonClient.getLock(lockKey);
        try {
            boolean locked =rLock.tryLock(10, 30,TimeUnit.SECONDS);
            if (!locked) {
                log.warn(">>> [秒杀] 获取锁失败, couponId={}", couponId);
                return SeckillCouponResult.fail(-99, "系统繁忙，请重试");
            }
            Object stockObj2 = redisService.get(stockKey);
            Integer stock2 = stockObj2 == null ? 0 : Integer.parseInt(stockObj2.toString());
            if (stock2 <= 0) {
                return SeckillCouponResult.fail(-1, "已抢完");
            }
            // 4. 扣减库存
            redisService.incr(stockKey, -1);
            log.info(">>> [秒杀] 获取锁成功, couponId={}", couponId);
            redisService.set(userKey, userId.toString(), 24 * 3600);
            SeckillCouponResult result =handleSeckillSuccess(couponId, userId, username, coupon);
            return result;

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            if (rLock.isHeldByCurrentThread())
            {
                rLock.unlock();
            }
        }
    }

    /**
     * 处理抢券成功 - 写入数据库
     */
    private SeckillCouponResult handleSeckillSuccess(Long couponId, Long userId, String username, Coupon coupon) {
        try {
            // 1. 插入用户优惠券记录
            CouponUser couponUser = new CouponUser();
            couponUser.setCouponId(couponId);
            couponUser.setUserId(userId);
            couponUser.setUsername(username);
            couponUser.setCouponCode(generateCouponCode());
            couponUser.setStatus(0); // 未使用
            couponUser.setReceiveTime(new Date());
            couponUser.setCreateTime(new Date());
            couponUser.setUpdateTime(new Date());
            couponUser.setDeleted(0);
            couponUserMapper.insert(couponUser);

            // 2. 乐观锁扣减数据库库存
            int updated = couponMapper.decrementStock(couponId, coupon.getVersion());
            if (updated == 0) {
                // 扣减失败，版本冲突
                log.warn(">>> [秒杀] 数据库库存扣减失败，回退信号量, couponId={}", couponId);
                String stockKey = STOCK_KEY_PREFIX + couponId;
                redisService.incr(stockKey, 1);
                return SeckillCouponResult.fail(-99, "系统繁忙，请重试");
            }
            log.info(">>> [秒杀] 抢券完成, couponId={}, userId={}", couponId, userId);
            return SeckillCouponResult.success();

        } catch (Exception e) {
            // 异常时
            log.error(">>> [秒杀] 处理异常，回退信号量, couponId={}, userId={}", couponId, userId, e);
            return SeckillCouponResult.fail(-99, "系统异常");
        }
    }

    @Override
    public List<Coupon> listSeckillCoupons() {
        return couponMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Coupon>()
                .eq("seckill_status", 1)
                .eq("deleted", 0)
                .orderByDesc("seckill_start_time")
        );
    }

    @Override
    public List<Coupon> listAllCoupons() {
        return couponMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Coupon>()
                .eq("deleted", 0)
                .orderByDesc("create_time")
        );
    }

    @Override
    public void preloadStockToRedis(Long couponId) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            log.warn(">>> [秒杀] 预热库存失败，优惠券不存在, couponId={}", couponId);
            return;
        }

        String stockKey = STOCK_KEY_PREFIX + couponId;
        redisService.set(stockKey, coupon.getRemainCount());
        log.info(">>> [秒杀] 库存预热完成, couponId={}, stock={}", couponId, coupon.getRemainCount());
    }

    /**
     * 生成优惠券码
     */
    private String generateCouponCode() {
        return "C" + System.currentTimeMillis() + "" + (int) (Math.random() * 10000);
    }

    @Override
    public Coupon createSeckillCoupon(SeckillCouponParam param) {
        Coupon coupon = new Coupon();
        BeanUtils.copyProperties(param, coupon);
        coupon.setRemainCount(param.getTotalCount()); // 剩余数量=总数量
        coupon.setStatus(1); // 已发布
        coupon.setVersion(0); // 初始版本
        coupon.setCreateTime(new Date());
        coupon.setUpdateTime(new Date());
        coupon.setDeleted(0);
        // 根据秒杀时间段自动计算状态：0-未开始 1-进行中 2-已结束
        coupon.setSeckillStatus(calculateSeckillStatus(param.getSeckillStartTime(), param.getSeckillEndTime()));
        couponMapper.insert(coupon);
        // 创建完成后自动预热库存到Redis
        preloadStockToRedis(coupon.getId());
        log.info(">>> [秒杀] 创建优惠券成功, id={}, seckillStatus={}", coupon.getId(), coupon.getSeckillStatus());
        return coupon;
    }

    /**
     * 根据秒杀开始和结束时间计算状态
     */
    private int calculateSeckillStatus(Date startTime, Date endTime) {
        Date now = new Date();
        if (startTime != null && now.before(startTime)) {
            return 0;  // 未开始
        }
        if (endTime != null && now.after(endTime)) {
            return 2;  // 已结束
        }
        return 1;  // 进行中
    }

    @Override
    public Coupon updateSeckillCoupon(Long id, SeckillCouponParam param) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new RuntimeException("优惠券不存在");
        }
        BeanUtils.copyProperties(param, coupon);
        coupon.setId(id);
        coupon.setUpdateTime(new Date());
        // 更新时也重新计算秒杀状态
        coupon.setSeckillStatus(calculateSeckillStatus(param.getSeckillStartTime(), param.getSeckillEndTime()));
        couponMapper.updateById(coupon);
        log.info(">>> [秒杀] 更新优惠券成功, id={}", id);
        return coupon;
    }

    @Override
    public void deleteSeckillCoupon(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            throw new RuntimeException("优惠券不存在");
        }
        coupon.setDeleted(1);
        coupon.setUpdateTime(new Date());
        couponMapper.updateById(coupon);

        // 清理Redis库存
        try {
            String stockKey = STOCK_KEY_PREFIX + id;
            redisService.del(stockKey);
        } catch (Exception e) {
            log.warn(">>> [秒杀] 清理Redis缓存失败, couponId={}", id, e);
        }
        log.info(">>> [秒杀] 删除优惠券成功, id={}", id);
    }
}
