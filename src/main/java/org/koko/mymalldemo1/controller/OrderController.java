package org.koko.mymalldemo1.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.koko.mymalldemo1.dto.OrderParam;
import org.koko.mymalldemo1.model.Order;
import org.koko.mymalldemo1.model.OrderItem;
import org.koko.mymalldemo1.model.Result;
import org.koko.mymalldemo1.model.User;
import org.koko.mymalldemo1.service.OrderService;
import org.koko.mymalldemo1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@Api(tags = "订单接口")
@RequestMapping("/user/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @PostMapping("/create")
    @ApiOperation("创建订单（从购物车结算）")
    public Result<Order> createOrder(@RequestBody OrderParam param, Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        Order order = orderService.createOrder(user.getId(), user.getUsername(), param);
        return Result.success(order);
    }

    @GetMapping("/list")
    @ApiOperation("我的订单列表")
    public Result<List<Order>> list(Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        return Result.success(orderService.getUserOrders(user.getId()));
    }

    @GetMapping("/{orderSn}")
    @ApiOperation("订单详情")
    public Result<Order> detail(@PathVariable String orderSn) {
        return Result.success(orderService.getOrderBySn(orderSn));
    }

    @GetMapping("/{orderSn}/items")
    @ApiOperation("订单商品列表")
    public Result<List<OrderItem>> items(@PathVariable String orderSn) {
        return Result.success(orderService.getOrderItems(orderSn));
    }

    @PostMapping("/pay")
    @ApiOperation("支付订单")
    public Result<String> pay(@RequestParam String orderSn) {
        orderService.payOrder(orderSn);
        return Result.success("支付成功");
    }

    @PostMapping("/cancel")
    @ApiOperation("取消订单")
    public Result<String> cancel(@RequestParam String orderSn) {
        orderService.cancelOrder(orderSn);
        return Result.success("取消成功");
    }
}