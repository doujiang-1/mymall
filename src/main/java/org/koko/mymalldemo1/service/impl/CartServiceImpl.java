package org.koko.mymalldemo1.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.koko.mymalldemo1.dto.CartParam;
import org.koko.mymalldemo1.mapper.CartMapper;
import org.koko.mymalldemo1.mapper.ProductMapper;
import org.koko.mymalldemo1.model.Cart;
import org.koko.mymalldemo1.model.Product;
import org.koko.mymalldemo1.service.CartService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    @Resource
    private CartMapper cartMapper;

    @Resource
    private ProductMapper productMapper;

    @Override
    public Cart addToCart(Long userId, String username, CartParam param) {
        QueryWrapper<Cart> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId).eq("product_id", param.getProductId());
        Cart exist = cartMapper.selectOne(wrapper);

        if (exist != null) {
            exist.setQuantity(exist.getQuantity() + param.getQuantity());
            exist.setUpdateTime(new Date());
            cartMapper.updateById(exist);
            return exist;
        }

        // 根据productId查询商品，补全缺失字段
        Product product = productMapper.selectById(param.getProductId());

        Cart cart = new Cart();
        BeanUtils.copyProperties(param, cart);
        cart.setUserId(userId);
        cart.setUsername(username);
        cart.setChecked(1);
        cart.setCreateTime(new Date());

        // 补全商品信息
        if (product != null) {
            if (cart.getProductName() == null) {
                cart.setProductName(product.getName());
            }
            if (cart.getProductPic() == null) {
                cart.setProductPic(product.getPic());
            }
            if (cart.getPrice() == null) {
                cart.setPrice(product.getPrice());
            }
        }

        cartMapper.insert(cart);
        return cart;
    }

    @Override
    public List<Cart> getCartList(Long userId) {
        return cartMapper.findByUserId(userId);
    }

    @Override
    public void deleteCart(Long id) {
        cartMapper.deleteById(id);
    }

    @Override
    public void checkCart(Long id) {
        Cart cart = cartMapper.selectById(id);
        if (cart != null) {
            cart.setChecked(cart.getChecked() == 1 ? 0 : 1);
            cart.setUpdateTime(new Date());
            cartMapper.updateById(cart);
        }
    }

    @Override
    public void updateCart(Long id, Integer quantity) {
        Cart cart = cartMapper.selectById(id);
        if (cart != null) {
            cart.setQuantity(quantity);
            cart.setUpdateTime(new Date());
            cartMapper.updateById(cart);
        }
    }

    @Override
    public void batchDeleteCart(List<Long> ids) {
        for (Long id : ids) {
            cartMapper.deleteById(id);
        }
    }
}