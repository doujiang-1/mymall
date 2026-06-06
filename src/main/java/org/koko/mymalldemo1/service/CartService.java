package org.koko.mymalldemo1.service;

import org.koko.mymalldemo1.dto.CartParam;
import org.koko.mymalldemo1.model.Cart;

import java.util.List;

public interface CartService {

    Cart addToCart(Long userId, String username, CartParam param);

    List<Cart> getCartList(Long userId);

    void deleteCart(Long id);

    void checkCart(Long id);

    void updateCart(Long id, Integer quantity);

    void batchDeleteCart(List<Long> ids);
}