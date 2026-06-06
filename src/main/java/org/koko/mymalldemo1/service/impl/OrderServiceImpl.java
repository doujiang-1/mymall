package org.koko.mymalldemo1.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.koko.mymalldemo1.config.RabbitMQConfig;
import org.koko.mymalldemo1.dto.OrderParam;
import org.koko.mymalldemo1.mapper.AddressMapper;
import org.koko.mymalldemo1.mapper.CartMapper;
import org.koko.mymalldemo1.mapper.OrderItemMapper;
import org.koko.mymalldemo1.mapper.OrderMapper;
import org.koko.mymalldemo1.mapper.ProductMapper;
import org.koko.mymalldemo1.model.Address;
import org.koko.mymalldemo1.model.Cart;
import org.koko.mymalldemo1.model.Order;
import org.koko.mymalldemo1.model.OrderItem;
import org.koko.mymalldemo1.service.OrderService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private AddressMapper addressMapper;

    @Override
    @Transactional
    public Order createOrder(Long userId, String username, OrderParam param) {
        log.info(">>> [订单创建] 开始创建订单, userId={}, username={}, cartIds={}", userId, username, param.getCartIds());
        // 1. 获取购物车商品并计算总价
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Long cartId : param.getCartIds()) {
            log.info(">>> [订单创建] 遍历购物车商品, cartId={}", cartId);
            Cart cart = cartMapper.selectById(cartId);
            log.info(">>> [订单创建] 购物车商品查询结果, cartId={}, cart={}", cartId, cart);
            if (cart != null && cart.getUserId().equals(userId)) {
                OrderItem item = new OrderItem();
                BeanUtils.copyProperties(cart, item);
                item.setCartId(cart.getId()); // 保存原始购物车ID
                item.setId(null);
                item.setOrderId(null);
                item.setOrderSn(null);
                item.setSubtotal(cart.getPrice().multiply(new BigDecimal(cart.getQuantity())));
                orderItems.add(item);
                totalAmount = totalAmount.add(item.getSubtotal());
                log.info(">>> [订单创建] 商品已添加到订单项, cartId={}, subtotal={}", cart.getId(), item.getSubtotal());
            }
        }

        if (orderItems.isEmpty()) {
            log.warn(">>> [订单创建] 购物车为空或商品不属于当前用户, userId={}", userId);
            throw new RuntimeException("购物车为空或商品不属于当前用户");
        }

        log.info(">>> [订单创建] 订单项数量={}, 总金额={}", orderItems.size(), totalAmount);

        // 2. 创建订单
        Order order = new Order();
        order.setOrderSn(UUID.randomUUID().toString().replace("-", ""));
        order.setUserId(userId);
        order.setUsername(username);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setFreightAmount(BigDecimal.ZERO);
        order.setStatus(0);
        order.setNote(param.getNote());
        order.setCreateTime(new Date());
        // 收货人信息
        if (param.getAddressId() != null) {
            Address address = addressMapper.selectById(param.getAddressId());
            if (address != null && address.getUserId().equals(userId)) {
                order.setReceiverName(address.getRecipientName());
                order.setReceiverPhone(address.getPhone());
                order.setReceiverAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
            }
        }
        log.info(">>> [订单创建] 开始插入订单, orderSn={}", order.getOrderSn());
        orderMapper.insert(order);
        log.info(">>> [订单创建] 订单插入成功, orderId={}, orderSn={}", order.getId(), order.getOrderSn());

        // 3. 批量保存订单商品
        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setOrderSn(order.getOrderSn());
            log.info(">>> [订单创建] 开始插入订单商品, orderId={}, orderSn={}, productId={}", item.getOrderId(), item.getOrderSn(), item.getProductId());
            orderItemMapper.insert(item);
            log.info(">>> [订单创建] 订单商品插入成功, orderItemId={}", item.getId());
            // 4. 扣减商品库存
            int rows = productMapper.decrementStock(item.getProductId(), item.getQuantity());
            if (rows == 0) {
                throw new RuntimeException("商品库存不足, productId=" + item.getProductId());
            }
            log.info(">>> [订单创建] 库存扣减成功, productId={}, quantity={}", item.getProductId(), item.getQuantity());
            // 5. 清空已结算的购物车商品
            log.info(">>> [订单创建] 删除购物车商品, cartId={}", item.getCartId());
            cartMapper.deleteById(item.getCartId());
        }

        // 6. 发送延迟消息（事务提交后再发送）
        log.info(">>> [订单创建] 注册事务同步器, orderSn={}", order.getOrderSn());
        TransactionSynchronizationManager.registerSynchronization(
            new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    log.info(">>> [订单创建] 事务已提交，发送延迟消息到MQ, orderSn={}", order.getOrderSn());
                    rabbitTemplate.convertAndSend(
                            RabbitMQConfig.ORDER_EXCHANGE,
                            RabbitMQConfig.ORDER_DELAY_KEY,
                            order.getOrderSn()
                    );
                    log.info(">>> [订单创建] 延迟消息发送完成, orderSn={}", order.getOrderSn());
                }
            }
        );
        log.info(">>> [订单创建] 订单创建完成, orderSn={}, 总金额={}", order.getOrderSn(), totalAmount);
        return order;
    }

    @Override
    public void payOrder(String orderSn) {
        Order order = orderMapper.findByOrderSn(orderSn);
        if (order != null && order.getStatus() == 0) {
            order.setStatus(1);
            order.setPayTime(new Date());
            orderMapper.updateById(order);
            System.out.println(">>> [订单] 支付成功: " + orderSn);
        } else {
            System.out.println(">>> [订单] 支付失败: " + orderSn);
        }
    }

    @Override
    public void cancelOrder(String orderSn) {
        Order order = orderMapper.findByOrderSn(orderSn);
        if (order != null && order.getStatus() == 0) {
            order.setStatus(4);
            order.setCancelTime(new Date());
            orderMapper.updateById(order);
            System.out.println(">>> [订单] 已取消: " + orderSn);
        }
    }

    @Override
    public List<Order> getUserOrders(Long userId) {
        return orderMapper.findByUserId(userId);
    }

    @Override
    public Order getOrderBySn(String orderSn) {
        return orderMapper.findByOrderSn(orderSn);
    }

    @Override
    public List<OrderItem> getOrderItems(String orderSn) {
        return orderItemMapper.findByOrderSn(orderSn);
    }
}