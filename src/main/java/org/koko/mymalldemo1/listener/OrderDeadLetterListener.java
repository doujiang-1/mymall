package org.koko.mymalldemo1.listener;

import lombok.extern.slf4j.Slf4j;
import org.koko.mymalldemo1.config.RabbitMQConfig;
import org.koko.mymalldemo1.mapper.OrderMapper;
import org.koko.mymalldemo1.model.Order;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
public class OrderDeadLetterListener {

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 监听死信队列，处理超时未支付的订单
     * 延时队列的消息30分钟后会变成死信，进入此队列
     */
    @RabbitListener(queues = RabbitMQConfig.ORDER_DLX_QUEUE)
    public void handleDeadLetter(String orderSn) {
        // 去掉JSON序列化带来的引号
        if (orderSn != null && orderSn.startsWith("\"") && orderSn.endsWith("\"")) {
            orderSn = orderSn.substring(1, orderSn.length() - 1);
        }
        log.info(">>> [死信监听器] 收到死信消息, orderSn={}", orderSn);

        Order order = orderMapper.findByOrderSn(orderSn);
        log.info(">>> [死信监听器] 查询订单结果, orderSn={}, order={}", orderSn, order);

        if (order == null) {
            log.warn(">>> [死信监听器] 订单不存在, orderSn={}", orderSn);
            return;
        }

        log.info(">>> [死信监听器] 订单状态, orderSn={}, status={}", orderSn, order.getStatus());

        if (order.getStatus() == 0) {
            // 仍未支付，取消订单
            order.setStatus(4);  // 已取消
            order.setCancelTime(new Date());
            orderMapper.updateById(order);
            log.info(">>> [死信监听器] 订单超时未支付，已自动取消, orderSn={}", orderSn);
        } else {
            log.info(">>> [死信监听器] 订单已支付或已处理，跳过, orderSn={}, status={}", orderSn, order.getStatus());
        }
    }
}