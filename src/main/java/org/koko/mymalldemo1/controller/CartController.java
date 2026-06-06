package org.koko.mymalldemo1.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.koko.mymalldemo1.dto.CartBatchDeleteParam;
import org.koko.mymalldemo1.dto.CartParam;
import org.koko.mymalldemo1.model.Cart;
import org.koko.mymalldemo1.model.Result;
import org.koko.mymalldemo1.model.User;
import org.koko.mymalldemo1.service.CartService;
import org.koko.mymalldemo1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@Api(tags = "购物车接口")
@RequestMapping("/user/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserService userService;

    @PostMapping("/add")
    @ApiOperation("加入购物车")
    public Result<Cart> addToCart(@RequestBody CartParam param, Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        Cart cart = cartService.addToCart(user.getId(), user.getUsername(), param);
        return Result.success(cart);
    }

    @GetMapping("/list")
    @ApiOperation("购物车列表")
    public Result<List<Cart>> getCartList(Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        List<Cart> list = cartService.getCartList(user.getId());
        return Result.success(list);
    }

    @DeleteMapping("/delete/{id}")
    @ApiOperation("删除购物车商品")
    public Result<String> deleteCart(@PathVariable Long id) {
        cartService.deleteCart(id);
        return Result.success("删除成功");
    }

    @PutMapping("/check")
    @ApiOperation("切换购物车商品选中状态")
    public Result checkCart(@RequestParam Long id) {
        cartService.checkCart(id);
        return Result.success();
    }

    @PutMapping("/update")
    @ApiOperation("修改购物车商品数量")
    public Result updateCart(@RequestBody CartParam param) {
        cartService.updateCart(param.getId(), param.getQuantity());
        return Result.success();
    }

    @PostMapping("/batchDelete")
    @ApiOperation("批量删除购物车商品")
    public Result<String> batchDeleteCart(@RequestBody CartBatchDeleteParam param) {
        cartService.batchDeleteCart(param.getIds());
        return Result.success("删除成功");
    }
}