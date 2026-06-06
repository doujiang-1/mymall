package org.koko.mymalldemo1.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.koko.mymalldemo1.component.JwtTokenUtil;
import org.koko.mymalldemo1.dto.AddressParam;
import org.koko.mymalldemo1.dto.RegisterParam;
import org.koko.mymalldemo1.mapper.AddressMapper;
import org.koko.mymalldemo1.mapper.UserMapper;
import org.koko.mymalldemo1.model.Address;
import org.koko.mymalldemo1.model.User;
import org.koko.mymalldemo1.service.RedisService;
import org.koko.mymalldemo1.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService, UserDetailsService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private JwtTokenUtil jwtTokenUtil;

    @Resource
    private RedisService redisService;

    @Resource
    private AddressMapper addressMapper;

    private static final String TOKEN_PREFIX = "token:";
    private static final long TOKEN_EXPIRE = 7; // 7天

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        List<SimpleGrantedAuthority> authorities = Arrays.asList(
                new SimpleGrantedAuthority("ROLE_" + user.getRole())
        );

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                authorities
        );
    }

    @Override
    public User register(RegisterParam param) {
        User exist = userMapper.findByUsername(param.getUsername());
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        // 复制 RegisterParam 的属性到 User
        BeanUtils.copyProperties(param, user);
        // 设置密码加密
        user.setPassword(passwordEncoder.encode(param.getPassword()));
        // 设置默认值
        user.setRole("USER");
        user.setStatus(1);
        user.setCreateTime(new Date());
        userMapper.insert(user);
        return user;
    }

    @Override
    public String login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("用户已被禁用");
        }

        // 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);

        // 加载用户并设置 SecurityContext
        UserDetails userDetails = loadUserByUsername(username);
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 生成 token
        String token = jwtTokenUtil.generateToken(userDetails);

        // 保存 token 到 Redis
        redisService.set(TOKEN_PREFIX + username, token, TOKEN_EXPIRE * 24 * 3600);

        return token;
    }

    @Override
    public User getCurrentUser(String username) {
        return userMapper.findByUsername(username);
    }

    @Override
    public User updateUser(User user) {
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        return user;
    }

    @Override
    public void changePassword(String username, String oldPassword, String newPassword) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
    }

    @Override
    public Address addAddress(Long userId, AddressParam param) {
        // 如果设置为默认地址，先取消其他默认地址
        if (param.getIsDefault() != null && param.getIsDefault() == 1) {
            QueryWrapper<Address> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId);
            wrapper.eq("is_default", 1);
            Address oldDefault = addressMapper.selectOne(wrapper);
            if (oldDefault != null) {
                oldDefault.setIsDefault(0);
                addressMapper.updateById(oldDefault);
            }
        }
        Address address = new Address();
        BeanUtils.copyProperties(param, address);
        address.setUserId(userId);
        address.setCreateTime(new Date());
        address.setUpdateTime(new Date());
        address.setDeleted(0);
        addressMapper.insert(address);
        return address;
    }

    @Override
    public List<Address> getAddressList(Long userId) {
        return addressMapper.findByUserId(userId);
    }

    @Override
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressMapper.selectById(addressId);
        if (address != null && address.getUserId().equals(userId)) {
            address.setDeleted(1);
            address.setUpdateTime(new Date());
            addressMapper.updateById(address);
        }
    }
}