package org.koko.mymalldemo1.service;

import org.koko.mymalldemo1.dto.OrderParam;
import org.koko.mymalldemo1.model.Order;
import org.koko.mymalldemo1.model.OrderItem;

import java.util.List;

public interface OrderService {

    Order createOrder(Long userId, String username, OrderParam param);

    void payOrder(String orderSn);

    void cancelOrder(String orderSn);

    List<Order> getUserOrders(Long userId);

    Order getOrderBySn(String orderSn);

    List<OrderItem> getOrderItems(String orderSn);
}