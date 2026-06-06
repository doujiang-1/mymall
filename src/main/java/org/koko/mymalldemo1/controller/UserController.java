package org.koko.mymalldemo1.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.koko.mymalldemo1.dto.AddressParam;
import org.koko.mymalldemo1.dto.ChangePasswordParam;
import org.koko.mymalldemo1.dto.LoginParam;
import org.koko.mymalldemo1.dto.RegisterParam;
import org.koko.mymalldemo1.model.Address;
import org.koko.mymalldemo1.model.Result;
import org.koko.mymalldemo1.model.User;
import org.koko.mymalldemo1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Api(tags = "用户接口")
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    @ApiOperation("用户注册")
    public Result<User> register(@RequestBody RegisterParam param) {
        User user = userService.register(param);
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping("/login")
    @ApiOperation("用户登录")
    public Result<Map<String, Object>> login(@RequestBody LoginParam param) {
        String token = userService.login(param.getUsername(), param.getPassword());
        User user = userService.getCurrentUser(param.getUsername());
        user.setPassword(null);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.success(data);
    }

    @GetMapping("/info")
    @ApiOperation("获取用户信息")
    public Result<User> getUserInfo(Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        user.setPassword(null);
        return Result.success(user);
    }

    @PutMapping("/update")
    @ApiOperation("更新用户信息")
    public Result<User> updateUser(@RequestBody User user, Principal principal) {
        User currentUser = userService.getCurrentUser(principal.getName());
        user.setId(currentUser.getId());
        user.setUsername(null);
        user.setPassword(null);
        user.setRole(null);
        User updated = userService.updateUser(user);
        updated.setPassword(null);
        return Result.success(updated);
    }

    @PostMapping("/changePassword")
    @ApiOperation("修改密码")
    public Result<String> changePassword(@RequestBody ChangePasswordParam param, Principal principal) {
        userService.changePassword(principal.getName(), param.getOldPassword(), param.getNewPassword());
        return Result.success("密码修改成功");
    }

    @PostMapping("/address/add")
    @ApiOperation("添加收货地址")
    public Result<Address> addAddress(@RequestBody AddressParam param, Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        Address address = userService.addAddress(user.getId(), param);
        return Result.success(address);
    }

    @GetMapping("/address/list")
    @ApiOperation("收货地址列表")
    public Result<List<Address>> addressList(Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        return Result.success(userService.getAddressList(user.getId()));
    }

    @DeleteMapping("/address/{id}")
    @ApiOperation("删除收货地址")
    public Result<String> deleteAddress(@PathVariable Long id, Principal principal) {
        User user = userService.getCurrentUser(principal.getName());
        userService.deleteAddress(user.getId(), id);
        return Result.success("删除成功");
    }
}