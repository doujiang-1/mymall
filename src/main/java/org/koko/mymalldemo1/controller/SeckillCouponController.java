package org.koko.mymalldemo1.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.koko.mymalldemo1.dto.SeckillCouponParam;
import org.koko.mymalldemo1.dto.SeckillCouponResult;
import org.koko.mymalldemo1.model.Coupon;
import org.koko.mymalldemo1.model.Result;
import org.koko.mymalldemo1.model.User;
import org.koko.mymalldemo1.service.SeckillCouponService;
import org.koko.mymalldemo1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Api(tags = "秒杀优惠券接口")
@RestController
@RequestMapping("/seckill")
public class SeckillCouponController {

    @Autowired
    private SeckillCouponService seckillCouponService;

    @Autowired
    private UserService userService;

    // ==================== 用户端接口 ====================

    @PostMapping("/coupon/{id}")
    @ApiOperation("抢券")
    public Result<SeckillCouponResult> seckill(@PathVariable Long id, Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        SeckillCouponResult result = seckillCouponService.seckill(id, user.getId(), user.getUsername());
        return Result.success(result);
    }

    @GetMapping("/coupon/list")
    @ApiOperation("秒杀优惠券列表")
    public Result<List<Coupon>> listSeckillCoupons() {
        return Result.success(seckillCouponService.listSeckillCoupons());
    }

    // ==================== 管理员端接口 ====================

    @PostMapping("/admin/coupon/create")
    @ApiOperation("创建秒杀优惠券")
    public Result<Coupon> create(@RequestBody SeckillCouponParam param) {
        return Result.success(seckillCouponService.createSeckillCoupon(param));
    }

    @PutMapping("/admin/coupon/{id}")
    @ApiOperation("更新秒杀优惠券")
    public Result<Coupon> update(@PathVariable Long id, @RequestBody SeckillCouponParam param) {
        return Result.success(seckillCouponService.updateSeckillCoupon(id, param));
    }

    @DeleteMapping("/admin/coupon/{id}")
    @ApiOperation("删除秒杀优惠券")
    public Result<String> delete(@PathVariable Long id) {
        seckillCouponService.deleteSeckillCoupon(id);
        return Result.success("删除成功");
    }

    @PostMapping("/admin/coupon/{id}/preload")
    @ApiOperation("预热库存到Redis（管理员用）")
    public Result<String> preloadStock(@PathVariable Long id) {
        seckillCouponService.preloadStockToRedis(id);
        return Result.success("预热成功");
    }

    @GetMapping("/admin/coupon/list")
    @ApiOperation("所有优惠券列表（管理员）")
    public Result<List<Coupon>> adminList() {
        return Result.success(seckillCouponService.listAllCoupons());
    }
}
